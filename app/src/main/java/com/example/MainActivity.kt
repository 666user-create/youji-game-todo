package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.data.preferences.ThemeMode
import com.example.di.questViewModel
import com.example.system.GameNotificationManager
import com.example.ui.components.ActiveSessionBanner
import com.example.ui.components.SessionCheckoutDialog
import com.example.ui.navigation.DailyOverviewRoute
import com.example.ui.navigation.GameDetailRoute
import com.example.ui.navigation.GameQuestRoute
import com.example.ui.navigation.LibraryRoute
import com.example.ui.navigation.SettingsRoute
import com.example.ui.screens.SessionViewModel
import com.example.ui.screens.detail.GameDetailScreen
import com.example.ui.screens.detail.GameDetailViewModel
import com.example.ui.screens.library.LibraryScreen
import com.example.ui.screens.overview.DailyOverviewScreen
import com.example.ui.screens.settings.SettingsScreen
import com.example.ui.theme.DevDeskTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private var pendingCheckoutGameId by mutableStateOf<Long?>(null)
    private var pendingOpenGameId by mutableStateOf<Long?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleDeepLinkIntent(intent)

        setContent {
            val sessionViewModel = questViewModel { container ->
                SessionViewModel(
                    gameRepository = container.gameRepository,
                    sessionPreferences = container.sessionPreferences,
                    notificationManager = container.notificationManager,
                    reminderScheduler = container.reminderScheduler,
                    installedAppsProvider = container.installedAppsProvider
                )
            }

            val mainState by sessionViewModel.uiState.collectAsStateWithLifecycle()
            val darkTheme = when (mainState.settings.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            DevDeskTheme(darkTheme = darkTheme, dynamicColor = true) {
                GameQuestApp(
                    sessionViewModel = sessionViewModel,
                    pendingCheckoutGameId = pendingCheckoutGameId,
                    pendingOpenGameId = pendingOpenGameId,
                    onConsumeIntentTargets = {
                        pendingCheckoutGameId = null
                        pendingOpenGameId = null
                    }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleDeepLinkIntent(intent)
    }

    private fun handleDeepLinkIntent(intent: Intent?) {
        intent ?: return
        val checkoutId = intent.getLongExtra(GameNotificationManager.EXTRA_CHECKOUT_GAME_ID, -1L)
        if (checkoutId > 0L) {
            pendingCheckoutGameId = checkoutId
            intent.removeExtra(GameNotificationManager.EXTRA_CHECKOUT_GAME_ID)
        }
        val openId = intent.getLongExtra(GameNotificationManager.EXTRA_OPEN_GAME_ID, -1L)
        if (openId > 0L) {
            pendingOpenGameId = openId
            intent.removeExtra(GameNotificationManager.EXTRA_OPEN_GAME_ID)
        }
    }
}

private data class TopTab(
    val route: GameQuestRoute,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val topTabs = listOf(
    TopTab(
        route = LibraryRoute,
        labelRes = R.string.nav_library,
        selectedIcon = Icons.Filled.SportsEsports,
        unselectedIcon = Icons.Outlined.SportsEsports,
        testTag = "nav_library_tab"
    ),
    TopTab(
        route = DailyOverviewRoute,
        labelRes = R.string.nav_daily,
        selectedIcon = Icons.Filled.Checklist,
        unselectedIcon = Icons.Outlined.Checklist,
        testTag = "nav_daily_tab"
    ),
    TopTab(
        route = SettingsRoute,
        labelRes = R.string.nav_settings,
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings,
        testTag = "nav_settings_tab"
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameQuestApp(
    sessionViewModel: SessionViewModel,
    pendingCheckoutGameId: Long?,
    pendingOpenGameId: Long?,
    onConsumeIntentTargets: () -> Unit
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val isTopLevel = currentDestination == null || topTabs.any { currentDestination.hasRoute(it.route::class) }

    val mainState by sessionViewModel.uiState.collectAsStateWithLifecycle()
    val checkoutGame by sessionViewModel.checkoutDialogGame.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val showSnackbar: (String) -> Unit = { msg ->
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    LaunchedEffect(sessionViewModel) {
        sessionViewModel.messages.collect { msg -> showSnackbar(msg) }
    }

    LaunchedEffect(pendingCheckoutGameId, pendingOpenGameId) {
        pendingCheckoutGameId?.let { gameId ->
            sessionViewModel.openCheckoutForGameId(gameId)
        }
        pendingOpenGameId?.let { gameId ->
            navController.navigate(GameDetailRoute(gameId))
        }
        if (pendingCheckoutGameId != null || pendingOpenGameId != null) {
            onConsumeIntentTargets()
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            if (isTopLevel) {
                TopAppBar(
                    title = {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleLarge
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            }
        },
        bottomBar = {
            if (isTopLevel) {
                NavigationBar {
                    topTabs.forEach { tab ->
                        val selected = currentDestination?.hasRoute(tab.route::class) == true
                        val label = stringResource(tab.labelRes)
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = label
                                )
                            },
                            label = { Text(label) },
                            modifier = Modifier.testTag(tab.testTag)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            ActiveSessionBanner(
                activeGame = mainState.activeSessionGame,
                onOpenGame = { gameId -> navController.navigate(GameDetailRoute(gameId)) },
                onRequestCheckout = sessionViewModel::openCheckout
            )

            NavHost(
                navController = navController,
                startDestination = LibraryRoute,
                modifier = Modifier.weight(1f)
            ) {
                composable<LibraryRoute> {
                    LibraryScreen(
                        sessionViewModel = sessionViewModel,
                        onOpenGameDetail = { gameId ->
                            navController.navigate(GameDetailRoute(gameId))
                        },
                        onShowSnackbar = showSnackbar
                    )
                }

                composable<DailyOverviewRoute> {
                    DailyOverviewScreen(
                        sessionViewModel = sessionViewModel,
                        onOpenGameDetail = { gameId ->
                            navController.navigate(GameDetailRoute(gameId))
                        }
                    )
                }

                composable<SettingsRoute> {
                    SettingsScreen(
                        sessionViewModel = sessionViewModel,
                        onShowSnackbar = showSnackbar
                    )
                }

                composable<GameDetailRoute> { entry ->
                    val route = entry.toRoute<GameDetailRoute>()
                    val detailViewModel = questViewModel(key = "game_detail_${route.gameId}") { container ->
                        GameDetailViewModel(
                            gameId = route.gameId,
                            gameRepository = container.gameRepository,
                            sessionPreferences = container.sessionPreferences,
                            notificationManager = container.notificationManager,
                            reminderScheduler = container.reminderScheduler
                        )
                    }
                    GameDetailScreen(
                        detailViewModel = detailViewModel,
                        sessionViewModel = sessionViewModel,
                        onNavigateBack = { navController.popBackStack() },
                        onShowSnackbar = showSnackbar
                    )
                }
            }
        }
    }

    checkoutGame?.let { targetGame ->
        SessionCheckoutDialog(
            gameWithTodos = targetGame,
            onDismiss = sessionViewModel::dismissCheckout,
            onConfirmCheckout = { checkedMap ->
                sessionViewModel.confirmCheckout(targetGame, checkedMap)
            }
        )
    }
}
