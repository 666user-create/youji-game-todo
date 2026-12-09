package com.example.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.DownloadDone
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.outlined.StopCircle
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Brightness3
import androidx.compose.material.icons.rounded.Castle
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.TheaterComedy
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import coil.compose.AsyncImage
import com.example.data.local.GameEntity
import com.example.data.local.GameWithTodos
import com.example.data.local.ReminderCycle
import com.example.data.repository.PresetGame
import com.example.data.repository.PresetGameCatalog
import com.example.data.system.InstalledAppInfo
import kotlinx.coroutines.launch
import java.io.File
import kotlin.math.roundToInt

private data class CustomIconChoice(
    val key: String,
    val label: String,
    val colorLong: Long
)

private val customIconChoices = listOf(
    CustomIconChoice("default", "手柄", 0xFF0F766E),
    CustomIconChoice("genshin", "星辉", 0xFF0D9488),
    CustomIconChoice("hok", "护盾", 0xFFD97706),
    CustomIconChoice("pubgm", "准星", 0xFF3F6212),
    CustomIconChoice("fire", "烈焰", 0xFFEA580C),
    CustomIconChoice("diamond", "钻石", 0xFF7C3AED),
    CustomIconChoice("music", "音符", 0xFFDB2777),
    CustomIconChoice("hsr", "火箭", 0xFF1D4ED8)
)

fun resolveGameIcon(iconKey: String): ImageVector = when (iconKey) {
    "genshin" -> Icons.Rounded.AutoAwesome
    "hsr" -> Icons.Rounded.RocketLaunch
    "zzz" -> Icons.Rounded.Bolt
    "wuwa" -> Icons.Rounded.Waves
    "hok" -> Icons.Rounded.Shield
    "lolm" -> Icons.Rounded.FlashOn
    "pubgm" -> Icons.Rounded.GpsFixed
    "codm" -> Icons.Rounded.MilitaryTech
    "tft" -> Icons.Rounded.GridView
    "arknights" -> Icons.Rounded.Castle
    "onmyoji" -> Icons.Rounded.Brightness3
    "reverse1999" -> Icons.Rounded.AccessTime
    "sky" -> Icons.Rounded.WbSunny
    "eggyparty" -> Icons.Rounded.Celebration
    "idv" -> Icons.Rounded.TheaterComedy
    "lads" -> Icons.Rounded.Favorite
    "nikki" -> Icons.Rounded.Checkroom
    "hearthstone" -> Icons.Rounded.Style
    "fire" -> Icons.Rounded.LocalFireDepartment
    "diamond" -> Icons.Rounded.Diamond
    "music" -> Icons.Rounded.MusicNote
    else -> Icons.Rounded.SportsEsports
}

@Composable
fun GameEmblemAvatar(
    iconKey: String,
    accentColorLong: Long,
    size: Dp = 56.dp,
    modifier: Modifier = Modifier
) {
    val accent = Color(accentColorLong)
    val icon = remember(iconKey) { resolveGameIcon(iconKey) }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(MaterialTheme.shapes.medium)
            .background(
                Brush.linearGradient(
                    colors = listOf(accent, accent.copy(alpha = 0.68f))
                )
            )
    ) {
        Box(
            modifier = Modifier
                .size(size * 0.78f)
                .clip(MaterialTheme.shapes.small)
                .background(Color.White.copy(alpha = 0.14f))
        )
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(size * 0.52f)
        )
    }
}

@Composable
fun GameCoverBox(
    game: GameEntity,
    size: Dp = 56.dp,
    modifier: Modifier = Modifier
) {
    val file = game.coverPath?.let(::File)?.takeIf { it.exists() }
    if (file != null) {
        AsyncImage(
            model = file,
            contentDescription = "${game.title} 封面",
            contentScale = ContentScale.Crop,
            modifier = modifier
                .size(size)
                .clip(MaterialTheme.shapes.medium)
        )
    } else {
        GameEmblemAvatar(
            iconKey = game.iconKey,
            accentColorLong = game.accentColorLong,
            size = size,
            modifier = modifier
        )
    }
}

@Composable
fun ProgressRingCanvas(
    progress: Float,
    doneCount: Int,
    totalCount: Int,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "quest_progress_ring"
    )
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val activeColor = MaterialTheme.colorScheme.primary

    Box(contentAlignment = Alignment.Center, modifier = modifier.size(72.dp)) {
        Canvas(modifier = Modifier.size(64.dp)) {
            val stroke = 7.dp.toPx()
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            drawArc(
                color = activeColor,
                startAngle = -90f,
                sweepAngle = 360f * animatedProgress,
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${(animatedProgress * 100).roundToInt()}%",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "$doneCount/$totalCount",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun ActiveSessionBanner(
    activeGame: GameWithTodos?,
    onOpenGame: (Long) -> Unit,
    onRequestCheckout: (GameWithTodos) -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = activeGame != null,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
        modifier = modifier
    ) {
        activeGame?.let { sessionGame ->
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .clickable { onOpenGame(sessionGame.game.id) }
                    .testTag("active_session_banner")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.SportsEsports,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "游玩中：${sessionGame.game.title}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "通知栏已挂起 · 剩余 ${sessionGame.pendingTodos.size} 项待办",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onRequestCheckout(sessionGame) },
                        modifier = Modifier.testTag("banner_checkout_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.StopCircle,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("下线结算")
                    }
                }
            }
        }
    }
}

@Composable
fun SessionCheckoutDialog(
    gameWithTodos: GameWithTodos,
    onDismiss: () -> Unit,
    onConfirmCheckout: (Map<Long, Boolean>) -> Unit
) {
    val checkedStates = remember(gameWithTodos.game.id) {
        mutableStateMapOf<Long, Boolean>().apply {
            gameWithTodos.todos.forEach { put(it.id, it.isDone) }
        }
    }
    val completedCount = checkedStates.values.count { it }
    val totalCount = gameWithTodos.todos.size

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = "下线结算 · ${gameWithTodos.game.title}")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (totalCount == 0) {
                        "该游戏暂未设置待办，确认结束本次游玩会话并收起通知栏吗？"
                    } else {
                        "请核对本次游玩后的待办完成情况（已完成 $completedCount / $totalCount 项）："
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (totalCount > 0) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.height((totalCount * 48).coerceAtMost(240).dp)
                    ) {
                        items(gameWithTodos.todos, key = { it.id }) { todo ->
                            val isChecked = checkedStates[todo.id] ?: false
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(MaterialTheme.shapes.small)
                                    .clickable { checkedStates[todo.id] = !isChecked }
                                    .padding(vertical = 2.dp)
                            ) {
                                Checkbox(
                                    checked = isChecked,
                                    onCheckedChange = { checkedStates[todo.id] = it }
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = todo.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        textDecoration = if (isChecked) TextDecoration.LineThrough else TextDecoration.None
                                    )
                                    Text(
                                        text = todo.cadence.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirmCheckout(checkedStates.toMap()) },
                modifier = Modifier.testTag("confirm_checkout_button")
            ) {
                Icon(Icons.Outlined.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("确认下线")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("继续游玩")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImportGameBottomSheet(
    existingTitles: Set<String>,
    existingPackages: Set<String>,
    installedApps: List<InstalledAppInfo>,
    isLoadingInstalledApps: Boolean,
    onLoadInstalledApps: () -> Unit,
    onImportInstalledApp: (InstalledAppInfo, ReminderCycle) -> Unit,
    onPersistCoverUri: suspend (android.net.Uri) -> Result<String>,
    onImportPreset: (PresetGame, ReminderCycle) -> Unit,
    onAddCustomGame: (
        title: String,
        genre: String,
        iconKey: String,
        accentColorLong: Long,
        coverPath: String?,
        cycle: ReminderCycle,
        firstTodo: String?
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedCycle by remember { mutableStateOf(ReminderCycle.DAILY) }
    var presetSearchQuery by remember { mutableStateOf("") }
    var installedSearchQuery by remember { mutableStateOf("") }
    var onlySystemGames by remember { mutableStateOf(false) }
    var initializedFilter by remember { mutableStateOf(false) }

    var customTitle by remember { mutableStateOf("") }
    var customGenre by remember { mutableStateOf("") }
    var customFirstTodo by remember { mutableStateOf("") }
    var customIconKey by remember { mutableStateOf("default") }
    var customAccentColor by remember { mutableLongStateOf(0xFF0F766E) }
    var customCoverPath by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        onLoadInstalledApps()
    }

    LaunchedEffect(installedApps) {
        if (installedApps.isNotEmpty() && !initializedFilter) {
            onlySystemGames = installedApps.any { it.isGame }
            initializedFilter = true
        }
    }

    val filteredInstalled = remember(installedApps, installedSearchQuery, onlySystemGames) {
        installedApps.filter { app ->
            val matchType = !onlySystemGames || app.isGame
            val q = installedSearchQuery.trim()
            val matchQuery = q.isEmpty() ||
                app.label.contains(q, ignoreCase = true) ||
                app.packageName.contains(q, ignoreCase = true)
            matchType && matchQuery
        }
    }

    val filteredPresets = remember(presetSearchQuery) {
        if (presetSearchQuery.isBlank()) {
            PresetGameCatalog.presets
        } else {
            val q = presetSearchQuery.trim()
            PresetGameCatalog.presets.filter {
                it.title.contains(q, ignoreCase = true) || it.genre.contains(q, ignoreCase = true)
            }
        }
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let { picked ->
            scope.launch {
                onPersistCoverUri(picked).onSuccess { customCoverPath = it }
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp)
        ) {
            Text(
                text = "导入游戏到个人库",
                style = MaterialTheme.typography.headlineSmall
            )

            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("本机已装", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    modifier = Modifier.testTag("import_installed_tab")
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = {
                        Text(
                            "热门手游 (${PresetGameCatalog.presets.size})",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    modifier = Modifier.testTag("import_preset_tab")
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("自定义", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    modifier = Modifier.testTag("import_custom_tab")
                )
            }

            Text("默认提醒周期", style = MaterialTheme.typography.labelMedium)
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            ) {
                ReminderCycle.entries.forEach { cycle ->
                    FilterChip(
                        selected = selectedCycle == cycle,
                        onClick = { selectedCycle = cycle },
                        label = { Text(cycle.label) }
                    )
                }
            }

            when (selectedTab) {
                0 -> {
                    val gameCount = remember(installedApps) { installedApps.count { it.isGame } }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        FilterChip(
                            selected = onlySystemGames,
                            onClick = { onlySystemGames = true },
                            label = { Text("仅看游戏 ($gameCount)") },
                            modifier = Modifier.testTag("filter_only_games_chip")
                        )
                        FilterChip(
                            selected = !onlySystemGames,
                            onClick = { onlySystemGames = false },
                            label = { Text("全部已装 (${installedApps.size})") },
                            modifier = Modifier.testTag("filter_all_apps_chip")
                        )
                    }

                    OutlinedTextField(
                        value = installedSearchQuery,
                        onValueChange = { installedSearchQuery = it },
                        placeholder = { Text("搜索本机游戏或应用名...") },
                        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                        trailingIcon = {
                            if (installedSearchQuery.isNotEmpty()) {
                                IconButton(onClick = { installedSearchQuery = "" }) {
                                    Icon(Icons.Outlined.Clear, contentDescription = "清空搜索")
                                }
                            }
                        },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("installed_search_input")
                    )

                    when {
                        isLoadingInstalledApps && installedApps.isEmpty() -> {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(260.dp)
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    CircularProgressIndicator()
                                    Text(
                                        text = "正在读取本机已安装应用与原生图标...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        filteredInstalled.isEmpty() -> {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(240.dp)
                                    .padding(horizontal = 16.dp)
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = if (onlySystemGames && installedApps.isNotEmpty()) {
                                            "未检测到系统标注为游戏的应用，可点击上方「全部已装」浏览所有桌面应用"
                                        } else {
                                            "没有找到匹配的本机应用"
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (onlySystemGames && installedApps.isNotEmpty()) {
                                        OutlinedButton(onClick = { onlySystemGames = false }) {
                                            Text("查看全部已装应用")
                                        }
                                    }
                                }
                            }
                        }
                        else -> {
                            LazyColumn(
                                contentPadding = PaddingValues(vertical = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.height(270.dp)
                            ) {
                                items(filteredInstalled, key = { it.packageName }) { app ->
                                    val alreadyImported = app.packageName in existingPackages
                                    val appBitmap = remember(app.packageName) {
                                        app.icon.toBitmap(width = 96, height = 96).asImageBitmap()
                                    }
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                        shape = MaterialTheme.shapes.medium,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(12.dp)
                                        ) {
                                            Image(
                                                bitmap = appBitmap,
                                                contentDescription = "${app.label} 图标",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .size(46.dp)
                                                    .clip(MaterialTheme.shapes.medium)
                                            )
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Text(
                                                        text = app.label,
                                                        style = MaterialTheme.typography.titleMedium,
                                                        fontWeight = FontWeight.SemiBold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.weight(1f, fill = false)
                                                    )
                                                    if (app.isGame) {
                                                        Surface(
                                                            color = MaterialTheme.colorScheme.primaryContainer,
                                                            shape = MaterialTheme.shapes.small
                                                        ) {
                                                            Text(
                                                                text = "游戏",
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                                Text(
                                                    text = "提取原生图标 · 支持「开始游玩」直接启动",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                            OutlinedButton(
                                                onClick = {
                                                    onImportInstalledApp(app, selectedCycle)
                                                    onDismiss()
                                                },
                                                modifier = Modifier.testTag("import_installed_${app.packageName}")
                                            ) {
                                                Icon(
                                                    imageVector = if (alreadyImported) Icons.Outlined.DownloadDone else Icons.Outlined.PlayCircle,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(if (alreadyImported) "更新" else "导入")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                1 -> {
                    OutlinedTextField(
                        value = presetSearchQuery,
                        onValueChange = { presetSearchQuery = it },
                        placeholder = { Text("搜索游戏名或类型（如：原神 / MOBA / 卡牌）") },
                        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                        trailingIcon = {
                            if (presetSearchQuery.isNotEmpty()) {
                                IconButton(onClick = { presetSearchQuery = "" }) {
                                    Icon(Icons.Outlined.Clear, contentDescription = "清空搜索")
                                }
                            }
                        },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("preset_search_input")
                    )

                    LazyColumn(
                        contentPadding = PaddingValues(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.height(310.dp)
                    ) {
                        items(filteredPresets, key = { it.id }) { preset ->
                            val alreadyImported = preset.title in existingTitles
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(12.dp)
                                ) {
                                    GameEmblemAvatar(
                                        iconKey = preset.iconKey,
                                        accentColorLong = preset.accentColorLong,
                                        size = 46.dp
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = preset.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${preset.genre} · 自带 ${preset.defaultTodos.size} 条待办",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    OutlinedButton(
                                        onClick = {
                                            onImportPreset(preset, selectedCycle)
                                            onDismiss()
                                        },
                                        modifier = Modifier.testTag("import_preset_${preset.id}")
                                    ) {
                                        Icon(
                                            imageVector = if (alreadyImported) Icons.Outlined.DownloadDone else Icons.Outlined.PlayCircle,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(if (alreadyImported) "再导入" else "导入")
                                    }
                                }
                            }
                        }
                    }
                }
                else -> {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.verticalScroll(rememberScrollState())
                    ) {
                    OutlinedTextField(
                        value = customTitle,
                        onValueChange = { customTitle = it },
                        label = { Text("游戏名称 *") },
                        placeholder = { Text("例如：穿越火线手游 / 部落冲突") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("custom_game_title_input")
                    )
                    OutlinedTextField(
                        value = customGenre,
                        onValueChange = { customGenre = it },
                        label = { Text("分类 / 平台标签") },
                        placeholder = { Text("例如：策略塔防 / RPG") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = customFirstTodo,
                        onValueChange = { customFirstTodo = it },
                        label = { Text("首条日常待办（可选）") },
                        placeholder = { Text("例如：领每日免费签到宝箱") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("选择默认图标徽章", style = MaterialTheme.typography.labelMedium)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                    ) {
                        customIconChoices.forEach { choice ->
                            val selected = customIconKey == choice.key
                            Box(
                                modifier = Modifier
                                    .clip(MaterialTheme.shapes.medium)
                                    .then(
                                        if (selected) {
                                            Modifier.border(
                                                width = 2.5.dp,
                                                color = MaterialTheme.colorScheme.primary,
                                                shape = MaterialTheme.shapes.medium
                                            )
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .clickable {
                                        customIconKey = choice.key
                                        customAccentColor = choice.colorLong
                                    }
                                    .padding(2.dp)
                            ) {
                                GameEmblemAvatar(
                                    iconKey = choice.key,
                                    accentColorLong = choice.colorLong,
                                    size = 44.dp
                                )
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedButton(
                            onClick = {
                                photoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier.testTag("pick_game_cover_button")
                        ) {
                            Icon(Icons.Outlined.AddPhotoAlternate, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (customCoverPath == null) "相册换封面" else "已选相册封面")
                        }

                        Spacer(modifier = Modifier.weight(1f))

                        Button(
                            enabled = customTitle.isNotBlank(),
                            onClick = {
                                onAddCustomGame(
                                    customTitle,
                                    customGenre,
                                    customIconKey,
                                    customAccentColor,
                                    customCoverPath,
                                    selectedCycle,
                                    customFirstTodo
                                )
                                onDismiss()
                            },
                            modifier = Modifier.testTag("save_custom_game_button")
                        ) {
                            Text("添加到游戏库")
                        }
                    }
                }
            }
        }
    }
}
}
