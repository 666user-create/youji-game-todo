package com.example.di

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.GameQuestApplication
import com.example.data.local.GameDatabase
import com.example.data.preferences.SessionPreferences
import com.example.data.repository.GameRepository
import com.example.data.system.InstalledAppsProvider
import com.example.system.GameNotificationManager
import com.example.system.ReminderScheduler

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    private val database: GameDatabase by lazy {
        GameDatabase.getInstance(appContext)
    }

    val gameRepository: GameRepository by lazy {
        GameRepository(database.gameDao(), appContext)
    }

    val sessionPreferences: SessionPreferences by lazy {
        SessionPreferences(appContext)
    }

    val notificationManager: GameNotificationManager by lazy {
        GameNotificationManager(appContext)
    }

    val reminderScheduler: ReminderScheduler by lazy {
        ReminderScheduler(appContext)
    }

    val installedAppsProvider: InstalledAppsProvider by lazy {
        InstalledAppsProvider(appContext)
    }
}

@Composable
inline fun <reified VM : ViewModel> questViewModel(
    key: String? = null,
    crossinline creator: (AppContainer) -> VM
): VM {
    val app = LocalContext.current.applicationContext as GameQuestApplication
    val factory = object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return creator(app.container) as T
        }
    }
    return viewModel(key = key, factory = factory)
}
