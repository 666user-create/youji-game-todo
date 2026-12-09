package com.example.ui.screens.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.GameEntity
import com.example.data.local.GameTodoEntity
import com.example.data.local.GameWithTodos
import com.example.data.local.ReminderCycle
import com.example.data.local.TodoCadence
import com.example.data.preferences.SessionPreferences
import com.example.data.repository.GameRepository
import com.example.system.GameNotificationManager
import com.example.system.ReminderScheduler
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class GameDetailUiState(
    val gameWithTodos: GameWithTodos? = null,
    val isInActiveSession: Boolean = false
)

class GameDetailViewModel(
    private val gameId: Long,
    private val gameRepository: GameRepository,
    private val sessionPreferences: SessionPreferences,
    private val notificationManager: GameNotificationManager,
    private val reminderScheduler: ReminderScheduler
) : ViewModel() {

    private val _events = MutableSharedFlow<String>()
    val events: SharedFlow<String> = _events.asSharedFlow()

    val uiState: StateFlow<GameDetailUiState> = combine(
        gameRepository.observeGame(gameId),
        sessionPreferences.settingsFlow
    ) { gameWithTodos, settings ->
        GameDetailUiState(
            gameWithTodos = gameWithTodos,
            isInActiveSession = settings.activeSession?.gameId == gameId
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = GameDetailUiState()
    )

    fun addTodo(title: String, cadence: TodoCadence) {
        if (title.isBlank()) return
        viewModelScope.launch {
            gameRepository.addTodo(gameId, title, cadence)
            syncIfPlaying()
        }
    }

    fun toggleTodo(todo: GameTodoEntity) {
        viewModelScope.launch {
            gameRepository.toggleTodo(todo)
            syncIfPlaying()
        }
    }

    fun deleteTodo(todo: GameTodoEntity) {
        viewModelScope.launch {
            gameRepository.deleteTodo(todo)
            syncIfPlaying()
        }
    }

    fun resetDailyTodos() {
        viewModelScope.launch {
            gameRepository.resetDailyTodos(gameId)
            syncIfPlaying()
            _events.emit("已重置所有「每日日常」待办为未完成")
        }
    }

    fun updateReminderCycle(game: GameEntity, cycle: ReminderCycle) {
        viewModelScope.launch {
            gameRepository.updateReminderCycle(game, cycle)
            reminderScheduler.syncPeriodicReminder(game.id, game.title, cycle)
            _events.emit("提醒周期已更新为：${cycle.label}")
        }
    }

    fun triggerFiveSecondReminder(game: GameEntity) {
        reminderScheduler.scheduleQuickTestReminder(game.id, game.title, delaySeconds = 5L)
        viewModelScope.launch {
            _events.emit("已调度 WorkManager 任务，5 秒后弹出《${game.title}》周期提醒")
        }
    }

    private suspend fun syncIfPlaying() {
        if (uiState.value.isInActiveSession) {
            val latest = gameRepository.getGameOnce(gameId)
            if (latest != null) {
                notificationManager.showOrUpdateSessionNotification(latest)
            }
        }
    }
}
