package com.example.ui.screens.library

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.StopCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.GameQuestApplication
import com.example.R
import com.example.data.local.GameWithTodos
import com.example.data.local.ReminderCycle
import com.example.ui.components.GameCoverBox
import com.example.ui.components.ImportGameBottomSheet
import com.example.ui.screens.SessionViewModel

@Composable
fun LibraryScreen(
    sessionViewModel: SessionViewModel,
    onOpenGameDetail: (Long) -> Unit,
    onShowSnackbar: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by sessionViewModel.uiState.collectAsStateWithLifecycle()
    val installedApps by sessionViewModel.installedApps.collectAsStateWithLifecycle()
    val isLoadingApps by sessionViewModel.isLoadingApps.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val notificationManager = remember {
        (context.applicationContext as GameQuestApplication).container.notificationManager
    }

    var showImportSheet by remember { mutableStateOf(false) }
    var pendingStartGame by remember { mutableStateOf<GameWithTodos?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val game = pendingStartGame
        pendingStartGame = null
        if (game != null) {
            sessionViewModel.startPlayingSession(game)
            if (!granted) {
                onShowSnackbar("未授通知权限，仅应用内显示游玩状态，通知栏无法挂起")
            }
        }
    }

    val requestStartPlaying: (GameWithTodos) -> Unit = { gameWithTodos ->
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !notificationManager.hasPostNotificationPermission()
        ) {
            pendingStartGame = gameWithTodos
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            sessionViewModel.startPlayingSession(gameWithTodos)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item(key = "library_header") {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "我的安卓游戏库",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "点击「开始游玩」即可将待办挂在通知栏",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    FilledTonalButton(
                        onClick = { showImportSheet = true },
                        modifier = Modifier.testTag("header_import_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("导入")
                    }
                }
            }

            if (uiState.games.isEmpty()) {
                item(key = "empty_library") {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp,
                        shape = MaterialTheme.shapes.large,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(20.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_game_hero),
                                contentDescription = stringResource(R.string.cd_game_hero),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(164.dp)
                                    .clip(MaterialTheme.shapes.medium)
                            )
                            Text(
                                text = stringResource(R.string.empty_library_title),
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = stringResource(R.string.empty_library_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = { showImportSheet = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("empty_import_game_button")
                            ) {
                                Text("立即导入我的游戏")
                            }
                        }
                    }
                }
            } else {
                items(uiState.games, key = { it.game.id }) { item ->
                    val isPlaying = uiState.activeSessionGame?.game?.id == item.game.id
                    GameLibraryCard(
                        item = item,
                        isPlaying = isPlaying,
                        onOpenDetail = { onOpenGameDetail(item.game.id) },
                        onStartOrCheckout = {
                            if (isPlaying) {
                                sessionViewModel.openCheckout(item)
                            } else {
                                requestStartPlaying(item)
                            }
                        },
                        onDelete = { sessionViewModel.deleteGame(item.game) }
                    )
                }
            }
        }

        FloatingActionButton(
            onClick = { showImportSheet = true },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("add_game_fab")
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = stringResource(R.string.cd_add_game)
            )
        }
    }

    if (showImportSheet) {
        val existingTitles = remember(uiState.games) {
            uiState.games.map { it.game.title }.toSet()
        }
        val existingPackages = remember(uiState.games) {
            uiState.games.mapNotNull { it.game.packageName }.toSet()
        }
        ImportGameBottomSheet(
            existingTitles = existingTitles,
            existingPackages = existingPackages,
            installedApps = installedApps,
            isLoadingInstalledApps = isLoadingApps,
            onLoadInstalledApps = sessionViewModel::loadInstalledApps,
            onImportInstalledApp = sessionViewModel::importInstalledApp,
            onPersistCoverUri = sessionViewModel::persistCoverImage,
            onImportPreset = sessionViewModel::importPresetGame,
            onAddCustomGame = sessionViewModel::addCustomGame,
            onDismiss = { showImportSheet = false }
        )
    }
}

@Composable
private fun GameLibraryCard(
    item: GameWithTodos,
    isPlaying: Boolean,
    onOpenDetail: () -> Unit,
    onStartOrCheckout: () -> Unit,
    onDelete: () -> Unit
) {
    val game = item.game
    val pending = item.pendingTodos

    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = if (isPlaying) 4.dp else 2.dp,
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onOpenDetail)
            .testTag("game_card_${game.id}")
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                GameCoverBox(game = game, size = 56.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = game.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = MaterialTheme.shapes.small
                        ) {
                            Text(
                                text = game.genre,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        if (game.packageName != null) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = MaterialTheme.shapes.small
                            ) {
                                Text(
                                    text = "可直启",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        if (game.reminderCycle != ReminderCycle.NONE) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.NotificationsActive,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(2.dp))
                                Text(
                                    text = game.reminderCycle.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_game_${game.id}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = "移除游戏",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (item.totalCount == 0) {
                Text(
                    text = "暂无待办，点此卡片进入配置每日/周常任务",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                val preview = if (pending.isEmpty()) {
                    "今日 ${item.totalCount} 项待办已全部达成 ✓"
                } else {
                    "待办 (${pending.size}/${item.totalCount})：" +
                        pending.take(2).joinToString(" · ") { it.title }
                }
                Text(
                    text = preview,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (pending.isEmpty()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                FilledTonalButton(
                    onClick = onOpenDetail,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("管理待办 (${item.doneCount}/${item.totalCount})")
                }

                Button(
                    onClick = onStartOrCheckout,
                    colors = if (isPlaying) {
                        ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.tertiary,
                            contentColor = MaterialTheme.colorScheme.onTertiary
                        )
                    } else {
                        ButtonDefaults.buttonColors()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("play_game_button_${game.id}")
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Outlined.StopCircle else Icons.Outlined.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (isPlaying) "下线结算" else "开始游玩")
                }
            }
        }
    }
}
