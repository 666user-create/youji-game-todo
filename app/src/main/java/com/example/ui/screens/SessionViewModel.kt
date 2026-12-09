package com.example.ui.screens

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.GameEntity
import com.example.data.local.GameTodoEntity
import com.example.data.local.GameWithTodos
import com.example.data.local.ReminderCycle
import com.example.data.preferences.AppSettings
import com.example.data.preferences.SessionPreferences
import com.example.data.preferences.ThemeMode
import com.example.data.repository.GameRepository
import com.example.data.repository.PresetGame
import com.example.data.system.InstalledAppInfo
import com.example.data.system.InstalledAppsProvider
import com.example.system.GameNotificationManager
import com.example.system.ReminderScheduler
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MainQuestUiState(
    val games: List<GameWithTodos> = emptyList(),
    val activeSessionGame: GameWithTodos? = null,
    val settings: AppSettings = AppSettings()
)

class SessionViewModel(
    private val gameRepository: GameRepository,
    private val sessionPreferences: SessionPreferences,
    private val notificationManager: GameNotificationManager,
    private val reminderScheduler: ReminderScheduler,
    private val installedAppsProvider: InstalledAppsProvider
) : ViewModel() {

    private val _checkoutDialogGame = MutableStateFlow<GameWithTodos?>(null)
    val checkoutDialogGame: StateFlow<GameWithTodos?> = _checkoutDialogGame.asStateFlow()

    private val _installedApps = MutableStateFlow<List<InstalledAppInfo>>(emptyList())
    val installedApps: StateFlow<List<InstalledAppInfo>> = _installedApps.asStateFlow()

    private val _isLoadingApps = MutableStateFlow(false)
    val isLoadingApps: StateFlow<Boolean> = _isLoadingApps.asStateFlow()

    private val _messages = MutableSharedFlow<String>()
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    val uiState: StateFlow<MainQuestUiState> = combine(
        gameRepository.gamesWithTodosFlow,
        sessionPreferences.settingsFlow
    ) { games, settings ->
        val activeId = settings.activeSession?.gameId
        val activeGame = activeId?.let { id -> games.firstOrNull { it.game.id == id } }
        MainQuestUiState(
            games = games,
            activeSessionGame = activeGame,
            settings = settings
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MainQuestUiState()
    )

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            sessionPreferences.setThemeMode(mode)
        }
    }

    fun loadInstalledApps() {
        if (_isLoadingApps.value) return
        viewModelScope.launch {
            _isLoadingApps.value = true
            _installedApps.value = installedAppsProvider.loadInstalledApps()
            _isLoadingApps.value = false
        }
    }

    suspend fun persistCoverImage(uri: Uri): Result<String> =
        gameRepository.persistCoverImage(uri)

    fun importPresetGame(preset: PresetGame, cycle: ReminderCycle) {
        viewModelScope.launch {
            val gameId = gameRepository.importPresetGame(preset, cycle)
            reminderScheduler.syncPeriodicReminder(gameId, preset.title, cycle)
            _messages.emit("已导入《${preset.title}》及 ${preset.defaultTodos.size} 条待办")
        }
    }

    fun importInstalledApp(app: InstalledAppInfo, cycle: ReminderCycle) {
        viewModelScope.launch {
            val coverPath = installedAppsProvider.extractIconToLocalFile(app.packageName).getOrNull()
            val gameId = gameRepository.importInstalledApp(
                label = app.label,
                packageName = app.packageName,
                isGame = app.isGame,
                coverPath = coverPath,
                reminderCycle = cycle
            )
            reminderScheduler.syncPeriodicReminder(gameId, app.label, cycle)
            _messages.emit("已读取并导入《${app.label}》的原生图标")
        }
    }

    fun addCustomGame(
        title: String,
        genre: String,
        iconKey: String,
        accentColorLong: Long,
        coverPath: String?,
        cycle: ReminderCycle,
        firstTodo: String?
    ) {
        viewModelScope.launch {
            val gameId = gameRepository.addCustomGame(
                title = title,
                genre = genre,
                iconKey = iconKey,
                accentColorLong = accentColorLong,
                coverPath = coverPath,
                reminderCycle = cycle,
                initialTodoTitle = firstTodo
            )
            reminderScheduler.syncPeriodicReminder(gameId, title.trim(), cycle)
            _messages.emit("已添加《${title.trim()}》到你的游戏库")
        }
    }

    fun startPlayingSession(gameWithTodos: GameWithTodos) {
        viewModelScope.launch {
            val game = gameWithTodos.game
            gameRepository.markLastPlayedNow(game)
            sessionPreferences.startSession(game.id)
            notificationManager.showOrUpdateSessionNotification(gameWithTodos)

            val launched = game.packageName?.let { pkg ->
                installedAppsProvider.launchGamePackage(pkg)
            } ?: false

            if (launched) {
                _messages.emit("已启动《${game.title}》，待办已常驻通知栏")
            } else {
                _messages.emit("已开启《${game.title}》游玩模式，待办已挂入通知栏")
            }
        }
    }

    fun openCheckoutForGameId(gameId: Long) {
        viewModelScope.launch {
            val target = gameRepository.getGameOnce(gameId)
            if (target != null) {
                _checkoutDialogGame.value = target
            }
        }
    }

    fun openCheckout(gameWithTodos: GameWithTodos) {
        _checkoutDialogGame.value = gameWithTodos
    }

    fun dismissCheckout() {
        _checkoutDialogGame.value = null
    }

    fun confirmCheckout(gameWithTodos: GameWithTodos, checkedStates: Map<Long, Boolean>) {
        viewModelScope.launch {
            gameWithTodos.todos.forEach { todo ->
                val targetState = checkedStates[todo.id] ?: todo.isDone
                gameRepository.setTodoDone(todo, targetState)
            }
            sessionPreferences.clearSession()
            notificationManager.dismissSessionNotification()
            _checkoutDialogGame.value = null

            val doneCount = checkedStates.values.count { it }
            val totalCount = gameWithTodos.todos.size
            _messages.emit("《${gameWithTodos.game.title}》已下线结算：完成 $doneCount/$totalCount 项待办")
        }
    }

    fun toggleTodoAndSyncNotification(todo: GameTodoEntity) {
        viewModelScope.launch {
            gameRepository.toggleTodo(todo)
            syncActiveNotificationIfMatch(todo.gameId)
        }
    }

    fun deleteGame(game: GameEntity) {
        viewModelScope.launch {
            if (uiState.value.activeSessionGame?.game?.id == game.id) {
                sessionPreferences.clearSession()
                notificationManager.dismissSessionNotification()
            }
            reminderScheduler.cancelReminder(game.id)
            gameRepository.deleteGame(game)
            _messages.emit("已移出游戏库：${game.title}")
        }
    }

    fun triggerQuickTestNotification() {
        viewModelScope.launch {
            val firstGame = uiState.value.games.firstOrNull()?.game
            if (firstGame != null) {
                reminderScheduler.scheduleQuickTestReminder(firstGame.id, firstGame.title, 5L)
                _messages.emit("已安排 5 秒后测试提醒：《${firstGame.title}》")
            } else {
                notificationManager.showPeriodicReminderNotification(0L, "游迹待办 测试", 2)
                _messages.emit("已发送一条即时通知测试")
            }
        }
    }

    private suspend fun syncActiveNotificationIfMatch(gameId: Long) {
        val activeId = uiState.value.activeSessionGame?.game?.id
        if (activeId == gameId) {
            val latest = gameRepository.getGameOnce(gameId)
            if (latest != null) {
                notificationManager.showOrUpdateSessionNotification(latest)
            }
        }
    }
}
