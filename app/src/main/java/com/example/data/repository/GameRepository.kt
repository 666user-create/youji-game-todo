package com.example.data.repository

import android.content.Context
import android.net.Uri
import com.example.data.local.GameDao
import com.example.data.local.GameEntity
import com.example.data.local.GameTodoEntity
import com.example.data.local.GameWithTodos
import com.example.data.local.ReminderCycle
import com.example.data.local.TodoCadence
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

data class PresetTodo(val title: String, val cadence: TodoCadence)

data class PresetGame(
    val id: String,
    val title: String,
    val genre: String,
    val iconKey: String,
    val accentColorLong: Long,
    val defaultTodos: List<PresetTodo>
)

object PresetGameCatalog {
    val presets: List<PresetGame> = listOf(
        PresetGame(
            id = "genshin",
            title = "原神",
            genre = "开放世界 RPG",
            iconKey = "genshin",
            accentColorLong = 0xFF0F766E,
            defaultTodos = listOf(
                PresetTodo("清理每日委托 (4/4)", TodoCadence.DAILY),
                PresetTodo("消耗原粹树脂（防溢出）", TodoCadence.DAILY),
                PresetTodo("周本 Boss 三次减半奖励", TodoCadence.WEEKLY)
            )
        ),
        PresetGame(
            id = "hsr",
            title = "崩坏：星穹铁道",
            genre = "回合制策略",
            iconKey = "hsr",
            accentColorLong = 0xFF1D4ED8,
            defaultTodos = listOf(
                PresetTodo("每日实训拿满 500 活跃", TodoCadence.DAILY),
                PresetTodo("清开拓力（刷遗器/行迹）", TodoCadence.DAILY),
                PresetTodo("差分宇宙 / 模拟宇宙积分", TodoCadence.WEEKLY)
            )
        ),
        PresetGame(
            id = "zzz",
            title = "绝区零",
            genre = "都市动作",
            iconKey = "zzz",
            accentColorLong = 0xFFEA580C,
            defaultTodos = listOf(
                PresetTodo("录像店营业 + 喝咖啡回体力", TodoCadence.DAILY),
                PresetTodo("买刮刮卡领菲林", TodoCadence.DAILY),
                PresetTodo("零号空洞每周悬赏", TodoCadence.WEEKLY)
            )
        ),
        PresetGame(
            id = "wuwa",
            title = "鸣潮",
            genre = "开放世界动作",
            iconKey = "wuwa",
            accentColorLong = 0xFF0D9488,
            defaultTodos = listOf(
                PresetTodo("每日活跃度领星声", TodoCadence.DAILY),
                PresetTodo("消耗结晶波片", TodoCadence.DAILY),
                PresetTodo("周常战歌重奏三次", TodoCadence.WEEKLY)
            )
        ),
        PresetGame(
            id = "hok",
            title = "王者荣耀",
            genre = "MOBA 竞技",
            iconKey = "hok",
            accentColorLong = 0xFFD97706,
            defaultTodos = listOf(
                PresetTodo("每日登录领战令经验", TodoCadence.DAILY),
                PresetTodo("打一把拿每日首胜宝箱", TodoCadence.DAILY),
                PresetTodo("完成本周战令任务", TodoCadence.WEEKLY)
            )
        ),
        PresetGame(
            id = "lolm",
            title = "英雄联盟手游",
            genre = "MOBA 竞技",
            iconKey = "lolm",
            accentColorLong = 0xFF0369A1,
            defaultTodos = listOf(
                PresetTodo("完成每日首胜任务", TodoCadence.DAILY),
                PresetTodo("领取活跃度宝箱", TodoCadence.DAILY),
                PresetTodo("打满本周峡谷宝典经验", TodoCadence.WEEKLY)
            )
        ),
        PresetGame(
            id = "pubgm",
            title = "和平精英",
            genre = "战术竞技 FPS",
            iconKey = "pubgm",
            accentColorLong = 0xFF3F6212,
            defaultTodos = listOf(
                PresetTodo("每日组队一局领活跃", TodoCadence.DAILY),
                PresetTodo("签到领服饰币与物资币", TodoCadence.DAILY),
                PresetTodo("完成本周手册挑战", TodoCadence.WEEKLY)
            )
        ),
        PresetGame(
            id = "codm",
            title = "使命召唤手游",
            genre = "FPS 射击",
            iconKey = "codm",
            accentColorLong = 0xFF374151,
            defaultTodos = listOf(
                PresetTodo("每日多人对战拿首胜", TodoCadence.DAILY),
                PresetTodo("领取每日签到与活动积分", TodoCadence.DAILY),
                PresetTodo("推进排位赛每周任务", TodoCadence.WEEKLY)
            )
        ),
        PresetGame(
            id = "tft",
            title = "金铲铲之战",
            genre = "自走棋策略",
            iconKey = "tft",
            accentColorLong = 0xFF7C3AED,
            defaultTodos = listOf(
                PresetTodo("打一局拿每日宝典经验", TodoCadence.DAILY),
                PresetTodo("领取活动日常奖励", TodoCadence.DAILY),
                PresetTodo("完成本周狂暴/双人周任务", TodoCadence.WEEKLY)
            )
        ),
        PresetGame(
            id = "arknights",
            title = "明日方舟",
            genre = "塔防策略",
            iconKey = "arknights",
            accentColorLong = 0xFF334155,
            defaultTodos = listOf(
                PresetTodo("基建换班收制造站/贸易站", TodoCadence.DAILY),
                PresetTodo("清日常理智（刷材料）", TodoCadence.DAILY),
                PresetTodo("打满本周剿灭合成玉", TodoCadence.WEEKLY)
            )
        ),
        PresetGame(
            id = "onmyoji",
            title = "阴阳师",
            genre = "回合制卡牌",
            iconKey = "onmyoji",
            accentColorLong = 0xFFB91C1C,
            defaultTodos = listOf(
                PresetTodo("每日花合战 100 经验 + 悬赏", TodoCadence.DAILY),
                PresetTodo("逢魔之时 + 结界突破收菜", TodoCadence.DAILY),
                PresetTodo("周常斗技/秘闻/协同对弈", TodoCadence.WEEKLY)
            )
        ),
        PresetGame(
            id = "reverse1999",
            title = "重返未来：1999",
            genre = "复古策略卡牌",
            iconKey = "reverse1999",
            accentColorLong = 0xFF92400E,
            defaultTodos = listOf(
                PresetTodo("荒原收尘埃与微尘", TodoCadence.DAILY),
                PresetTodo("清活性（刷共鸣/洞悉材料）", TodoCadence.DAILY),
                PresetTodo("人工梦游 / 醒梦域周常", TodoCadence.WEEKLY)
            )
        ),
        PresetGame(
            id = "sky",
            title = "光·遇",
            genre = "社交冒险",
            iconKey = "sky",
            accentColorLong = 0xFF0284C7,
            defaultTodos = listOf(
                PresetTodo("完成今日 4 个日常季节蜡烛任务", TodoCadence.DAILY),
                PresetTodo("老奶奶做饭 / 挂机收烛火", TodoCadence.DAILY),
                PresetTodo("周末伊甸园献祭拿红蜡烛", TodoCadence.WEEKLY)
            )
        ),
        PresetGame(
            id = "eggyparty",
            title = "蛋仔派对",
            genre = "休闲派对",
            iconKey = "eggyparty",
            accentColorLong = 0xFFE11D48,
            defaultTodos = listOf(
                PresetTodo("领取每日盲盒签到币", TodoCadence.DAILY),
                PresetTodo("跑两局经典/乐园拿活跃", TodoCadence.DAILY),
                PresetTodo("周末领巅峰派对保护卡", TodoCadence.WEEKLY)
            )
        ),
        PresetGame(
            id = "idv",
            title = "第五人格",
            genre = "非对称竞技",
            iconKey = "idv",
            accentColorLong = 0xFF4B5563,
            defaultTodos = listOf(
                PresetTodo("打满今日三场排位领珍宝", TodoCadence.DAILY),
                PresetTodo("刷每日推理之径骰子", TodoCadence.DAILY),
                PresetTodo("清每周推理积分上限", TodoCadence.WEEKLY)
            )
        ),
        PresetGame(
            id = "lads",
            title = "恋与深空",
            genre = "3D 恋爱动作",
            iconKey = "lads",
            accentColorLong = 0xFFBE185D,
            defaultTodos = listOf(
                PresetTodo("清体力刷芯核与突破材料", TodoCadence.DAILY),
                PresetTodo("完成每日约会与日常任务", TodoCadence.DAILY),
                PresetTodo("每周猎人锦标赛 / 抓娃娃", TodoCadence.WEEKLY)
            )
        ),
        PresetGame(
            id = "nikki",
            title = "无限暖暖",
            genre = "开放世界换装",
            iconKey = "nikki",
            accentColorLong = 0xFFDB2777,
            defaultTodos = listOf(
                PresetTodo("完成朝夕心愿拿 90 钻石", TodoCadence.DAILY),
                PresetTodo("消耗活跃能量换噗灵/丝线", TodoCadence.DAILY),
                PresetTodo("打本周奇迹之冠搭配赛", TodoCadence.WEEKLY)
            )
        ),
        PresetGame(
            id = "hearthstone",
            title = "炉石传说",
            genre = "集换式卡牌",
            iconKey = "hearthstone",
            accentColorLong = 0xFFB45309,
            defaultTodos = listOf(
                PresetTodo("刷新并清掉每日奖励路线任务", TodoCadence.DAILY),
                PresetTodo("酒馆战棋来一局", TodoCadence.DAILY),
                PresetTodo("打本周乱斗领免费卡包", TodoCadence.WEEKLY)
            )
        )
    )
}

class GameRepository(
    private val gameDao: GameDao,
    private val appContext: Context
) {
    val gamesWithTodosFlow: Flow<List<GameWithTodos>> = gameDao.observeAllGamesWithTodos()

    fun observeGame(gameId: Long): Flow<GameWithTodos?> = gameDao.observeGameWithTodos(gameId)

    suspend fun getGameOnce(gameId: Long): GameWithTodos? = gameDao.getGameWithTodosOnce(gameId)

    suspend fun importPresetGame(preset: PresetGame, reminderCycle: ReminderCycle): Long {
        val gameId = gameDao.insertGame(
            GameEntity(
                title = preset.title,
                genre = preset.genre,
                iconKey = preset.iconKey,
                accentColorLong = preset.accentColorLong,
                reminderCycle = reminderCycle
            )
        )
        val todos = preset.defaultTodos.map { todo ->
            GameTodoEntity(
                gameId = gameId,
                title = todo.title,
                cadence = todo.cadence
            )
        }
        gameDao.insertTodos(todos)
        return gameId
    }

    suspend fun addCustomGame(
        title: String,
        genre: String,
        iconKey: String,
        accentColorLong: Long,
        coverPath: String?,
        reminderCycle: ReminderCycle,
        initialTodoTitle: String? = null
    ): Long {
        val gameId = gameDao.insertGame(
            GameEntity(
                title = title.trim(),
                genre = genre.trim().ifEmpty { "安卓手游" },
                iconKey = iconKey,
                accentColorLong = accentColorLong,
                coverPath = coverPath,
                reminderCycle = reminderCycle
            )
        )
        if (!initialTodoTitle.isNullOrBlank()) {
            gameDao.insertTodo(
                GameTodoEntity(
                    gameId = gameId,
                    title = initialTodoTitle.trim(),
                    cadence = TodoCadence.DAILY
                )
            )
        }
        return gameId
    }

    suspend fun importInstalledApp(
        label: String,
        packageName: String,
        isGame: Boolean,
        coverPath: String?,
        reminderCycle: ReminderCycle
    ): Long {
        val matchedPreset = PresetGameCatalog.presets.firstOrNull { preset ->
            label.contains(preset.title, ignoreCase = true) ||
                preset.title.contains(label, ignoreCase = true)
        }
        val gameId = gameDao.insertGame(
            GameEntity(
                title = label.trim(),
                genre = matchedPreset?.genre ?: if (isGame) "本机游戏" else "本机应用",
                iconKey = matchedPreset?.iconKey ?: "default",
                accentColorLong = matchedPreset?.accentColorLong ?: 0xFF0F766E,
                coverPath = coverPath,
                packageName = packageName,
                reminderCycle = reminderCycle
            )
        )
        if (matchedPreset != null) {
            val todos = matchedPreset.defaultTodos.map { todo ->
                GameTodoEntity(
                    gameId = gameId,
                    title = todo.title,
                    cadence = todo.cadence
                )
            }
            gameDao.insertTodos(todos)
        }
        return gameId
    }

    suspend fun updateReminderCycle(game: GameEntity, cycle: ReminderCycle) {
        gameDao.updateGame(game.copy(reminderCycle = cycle))
    }

    suspend fun markLastPlayedNow(game: GameEntity) {
        gameDao.updateGame(game.copy(lastPlayedAtMillis = System.currentTimeMillis()))
    }

    suspend fun deleteGame(game: GameEntity) {
        gameDao.deleteGame(game)
    }

    suspend fun addTodo(gameId: Long, title: String, cadence: TodoCadence) {
        if (title.isBlank()) return
        gameDao.insertTodo(
            GameTodoEntity(
                gameId = gameId,
                title = title.trim(),
                cadence = cadence
            )
        )
    }

    suspend fun toggleTodo(todo: GameTodoEntity) {
        gameDao.updateTodo(todo.copy(isDone = !todo.isDone))
    }

    suspend fun setTodoDone(todo: GameTodoEntity, done: Boolean) {
        if (todo.isDone != done) {
            gameDao.updateTodo(todo.copy(isDone = done))
        }
    }

    suspend fun markAllDone(gameId: Long) {
        gameDao.markAllTodosDone(gameId)
    }

    suspend fun resetDailyTodos(gameId: Long) {
        gameDao.resetTodosByCadence(gameId, TodoCadence.DAILY)
    }

    suspend fun deleteTodo(todo: GameTodoEntity) {
        gameDao.deleteTodo(todo)
    }

    suspend fun persistCoverImage(uri: Uri): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(appContext.filesDir, "game_covers").apply {
                if (!exists()) mkdirs()
            }
            val target = File(dir, "cover_${UUID.randomUUID()}.jpg")
            appContext.contentResolver.openInputStream(uri)?.use { input ->
                target.outputStream().use { output -> input.copyTo(output) }
            } ?: error("无法读取所选封面图片")
            target.absolutePath
        }
    }
}
