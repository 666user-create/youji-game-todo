package com.example.ui.navigation

import kotlinx.serialization.Serializable

sealed interface GameQuestRoute

@Serializable
data object LibraryRoute : GameQuestRoute

@Serializable
data object DailyOverviewRoute : GameQuestRoute

@Serializable
data object SettingsRoute : GameQuestRoute

@Serializable
data class GameDetailRoute(val gameId: Long) : GameQuestRoute
