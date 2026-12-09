package com.example.ui.screens.overview

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.GameEntity
import com.example.data.local.GameTodoEntity
import com.example.data.local.TodoCadence
import com.example.ui.components.ProgressRingCanvas
import com.example.ui.screens.SessionViewModel

private enum class OverviewFilter(val label: String) {
    PENDING("未完成"),
    ALL("全部"),
    DAILY("每日日常"),
    WEEKLY("每周周常")
}

private data class CrossGameTodoItem(
    val game: GameEntity,
    val todo: GameTodoEntity
)

@Composable
fun DailyOverviewScreen(
    sessionViewModel: SessionViewModel,
    onOpenGameDetail: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by sessionViewModel.uiState.collectAsStateWithLifecycle()
    var filter by remember { mutableStateOf(OverviewFilter.PENDING) }

    val allItems = remember(uiState.games) {
        uiState.games.flatMap { gameWithTodos ->
            gameWithTodos.todos.map { todo -> CrossGameTodoItem(gameWithTodos.game, todo) }
        }
    }

    val doneCount = remember(allItems) { allItems.count { it.todo.isDone } }
    val totalCount = allItems.size
    val progressRatio = if (totalCount == 0) 0f else doneCount.toFloat() / totalCount.toFloat()

    val visibleItems = remember(allItems, filter) {
        when (filter) {
            OverviewFilter.PENDING -> allItems.filter { !it.todo.isDone }
            OverviewFilter.ALL -> allItems
            OverviewFilter.DAILY -> allItems.filter { it.todo.cadence == TodoCadence.DAILY }
            OverviewFilter.WEEKLY -> allItems.filter { it.todo.cadence == TodoCadence.WEEKLY }
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item(key = "overview_summary") {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 3.dp,
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.padding(16.dp)
                ) {
                    ProgressRingCanvas(
                        progress = progressRatio,
                        doneCount = doneCount,
                        totalCount = totalCount
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "跨游戏待办总览",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(
                            text = if (totalCount == 0) {
                                "先去游戏库导入游戏并添加待办吧"
                            } else {
                                "全部 ${uiState.games.size} 款游戏共 $totalCount 项任务，已完成 $doneCount 项"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item(key = "overview_filters") {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            ) {
                OverviewFilter.entries.forEach { item ->
                    FilterChip(
                        selected = filter == item,
                        onClick = { filter = item },
                        label = { Text(item.label) },
                        modifier = Modifier.testTag("overview_filter_${item.name.lowercase()}")
                    )
                }
            }
        }

        if (visibleItems.isEmpty()) {
            item(key = "overview_empty") {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (totalCount == 0) "暂无游戏待办。" else "太棒了，当前筛选条件下的待办已全部清完！",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            }
        } else {
            items(visibleItems, key = { it.todo.id }) { item ->
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.medium)
                        .clickable { onOpenGameDetail(item.game.id) }
                        .testTag("overview_todo_${item.todo.id}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
                    ) {
                        Checkbox(
                            checked = item.todo.isDone,
                            onCheckedChange = {
                                sessionViewModel.toggleTodoAndSyncNotification(item.todo)
                            }
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.todo.title,
                                style = MaterialTheme.typography.bodyLarge,
                                textDecoration = if (item.todo.isDone) TextDecoration.LineThrough else TextDecoration.None
                            )
                            Text(
                                text = "${item.game.title} · ${item.todo.cadence.label}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}
