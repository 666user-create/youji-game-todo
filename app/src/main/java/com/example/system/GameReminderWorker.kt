package com.example.system

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.GameQuestApplication
import com.example.data.local.ReminderCycle
import java.util.concurrent.TimeUnit

class GameReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val gameId = inputData.getLong(KEY_GAME_ID, -1L)
        val fallbackTitle = inputData.getString(KEY_GAME_TITLE) ?: "游戏待办"
        if (gameId <= 0L) return Result.failure()

        val app = applicationContext as? GameQuestApplication ?: return Result.failure()
        val gameWithTodos = app.container.gameRepository.getGameOnce(gameId)
        val title = gameWithTodos?.game?.title ?: fallbackTitle
        val pendingCount = gameWithTodos?.pendingTodos?.size ?: 0

        app.container.notificationManager.showPeriodicReminderNotification(
            gameId = gameId,
            gameTitle = title,
            pendingCount = pendingCount
        )
        return Result.success()
    }

    companion object {
        const val KEY_GAME_ID = "key_game_id"
        const val KEY_GAME_TITLE = "key_game_title"
    }
}

class ReminderScheduler(private val context: Context) {

    private val workManager: WorkManager by lazy { WorkManager.getInstance(context.applicationContext) }

    fun syncPeriodicReminder(gameId: Long, gameTitle: String, cycle: ReminderCycle) {
        val uniqueName = "game_reminder_$gameId"
        if (cycle == ReminderCycle.NONE || cycle.intervalHours <= 0L) {
            workManager.cancelUniqueWork(uniqueName)
            return
        }

        val data = Data.Builder()
            .putLong(GameReminderWorker.KEY_GAME_ID, gameId)
            .putString(GameReminderWorker.KEY_GAME_TITLE, gameTitle)
            .build()

        val request = PeriodicWorkRequestBuilder<GameReminderWorker>(
            cycle.intervalHours,
            TimeUnit.HOURS
        )
            .setInitialDelay(cycle.intervalHours, TimeUnit.HOURS)
            .setInputData(data)
            .build()

        workManager.enqueueUniquePeriodicWork(
            uniqueName,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    fun cancelReminder(gameId: Long) {
        workManager.cancelUniqueWork("game_reminder_$gameId")
    }

    fun scheduleQuickTestReminder(gameId: Long, gameTitle: String, delaySeconds: Long = 5L) {
        val data = Data.Builder()
            .putLong(GameReminderWorker.KEY_GAME_ID, gameId)
            .putString(GameReminderWorker.KEY_GAME_TITLE, gameTitle)
            .build()

        val request = OneTimeWorkRequestBuilder<GameReminderWorker>()
            .setInitialDelay(delaySeconds, TimeUnit.SECONDS)
            .setInputData(data)
            .build()

        workManager.enqueue(request)
    }
}
