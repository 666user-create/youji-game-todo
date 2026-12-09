package com.example.system

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.GameQuestApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * 接收通知栏「全部打勾」快捷按钮事件，直接操作 Room 数据库并同步刷新常驻通知状态。
 */
class SessionActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_COMPLETE_ALL) return
        val gameId = intent.getLongExtra(EXTRA_GAME_ID, -1L)
        if (gameId <= 0L) return

        val app = context.applicationContext as? GameQuestApplication ?: return
        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                app.container.gameRepository.markAllDone(gameId)
                val updated = app.container.gameRepository.getGameOnce(gameId)
                if (updated != null) {
                    app.container.notificationManager.showOrUpdateSessionNotification(updated)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val ACTION_COMPLETE_ALL = "com.example.action.COMPLETE_ALL_GAME_TODOS"
        const val EXTRA_GAME_ID = "extra_game_id"
    }
}
