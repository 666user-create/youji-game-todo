package com.example.system

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.local.GameWithTodos

class GameNotificationManager(private val context: Context) {

    private val appContext = context.applicationContext

    fun ensureChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return

            val sessionChannel = NotificationChannel(
                CHANNEL_SESSION,
                appContext.getString(R.string.channel_session_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = appContext.getString(R.string.channel_session_desc)
            }

            val reminderChannel = NotificationChannel(
                CHANNEL_REMINDER,
                appContext.getString(R.string.channel_reminder_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = appContext.getString(R.string.channel_reminder_desc)
            }

            manager.createNotificationChannel(sessionChannel)
            manager.createNotificationChannel(reminderChannel)
        }
    }

    fun hasPostNotificationPermission(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                appContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }

    /**
     * 当玩家点击「开始游玩」后，在通知栏挂出常驻待办进度条，并附带「下线结算」与「全部打勾」快捷操作。
     */
    fun showOrUpdateSessionNotification(gameWithTodos: GameWithTodos) {
        ensureChannels()
        if (!hasPostNotificationPermission()) return

        val game = gameWithTodos.game
        val pending = gameWithTodos.pendingTodos

        val openDetailIntent = Intent(appContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_GAME_ID, game.id)
        }
        val contentPendingIntent = PendingIntent.getActivity(
            appContext,
            REQ_OPEN_GAME,
            openDetailIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val checkoutIntent = Intent(appContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_CHECKOUT_GAME_ID, game.id)
        }
        val checkoutPendingIntent = PendingIntent.getActivity(
            appContext,
            REQ_CHECKOUT,
            checkoutIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val summaryLine = if (pending.isEmpty()) {
            "全部 ${gameWithTodos.totalCount} 项待办已完成！点「下线结算」结束会话"
        } else {
            "还剩 ${pending.size}/${gameWithTodos.totalCount} 项待办：" +
                pending.take(2).joinToString(" · ") { it.title }
        }

        val expandedBody = if (pending.isEmpty()) {
            "本次游戏目标已全部达成，点击「下线结算」确认并结束本次游玩。"
        } else {
            pending.take(6).joinToString("\n") { todo ->
                "• [${todo.cadence.label}] ${todo.title}"
            }
        }

        val builder = NotificationCompat.Builder(appContext, CHANNEL_SESSION)
            .setSmallIcon(R.drawable.ic_notification_quest)
            .setContentTitle("正在游玩：${game.title}")
            .setContentText(summaryLine)
            .setStyle(NotificationCompat.BigTextStyle().bigText(expandedBody))
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(contentPendingIntent)
            .addAction(
                R.drawable.ic_notification_quest,
                "下线结算",
                checkoutPendingIntent
            )

        if (pending.isNotEmpty()) {
            val completeAllIntent = Intent(appContext, SessionActionReceiver::class.java).apply {
                action = SessionActionReceiver.ACTION_COMPLETE_ALL
                putExtra(SessionActionReceiver.EXTRA_GAME_ID, game.id)
            }
            val completeAllPendingIntent = PendingIntent.getBroadcast(
                appContext,
                REQ_COMPLETE_ALL,
                completeAllIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            builder.addAction(
                R.drawable.ic_notification_quest,
                "全部打勾",
                completeAllPendingIntent
            )
        }

        runCatching {
            NotificationManagerCompat.from(appContext).notify(NOTIFICATION_SESSION_ID, builder.build())
        }
    }

    fun dismissSessionNotification() {
        NotificationManagerCompat.from(appContext).cancel(NOTIFICATION_SESSION_ID)
    }

    fun showPeriodicReminderNotification(gameId: Long, gameTitle: String, pendingCount: Int) {
        ensureChannels()
        if (!hasPostNotificationPermission()) return

        val openIntent = Intent(appContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_GAME_ID, gameId)
        }
        val pendingIntent = PendingIntent.getActivity(
            appContext,
            gameId.toInt(),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val message = if (pendingCount > 0) {
            "《$gameTitle》还有 $pendingCount 项待办未完成，上线前记得点「开始游玩」挂出清单！"
        } else {
            "《$gameTitle》到了设定的周期提醒时间，点击查看或重置今日日常。"
        }

        val notification = NotificationCompat.Builder(appContext, CHANNEL_REMINDER)
            .setSmallIcon(R.drawable.ic_notification_quest)
            .setContentTitle("游戏待办提醒 · $gameTitle")
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(appContext)
                .notify(NOTIFICATION_REMINDER_BASE + gameId.toInt(), notification)
        }
    }

    companion object {
        const val CHANNEL_SESSION = "game_session_ongoing"
        const val CHANNEL_REMINDER = "game_periodic_reminders"
        const val EXTRA_OPEN_GAME_ID = "extra_open_game_id"
        const val EXTRA_CHECKOUT_GAME_ID = "extra_checkout_game_id"

        private const val NOTIFICATION_SESSION_ID = 2001
        private const val NOTIFICATION_REMINDER_BASE = 3000
        private const val REQ_OPEN_GAME = 101
        private const val REQ_CHECKOUT = 102
        private const val REQ_COMPLETE_ALL = 103
    }
}
