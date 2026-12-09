package com.example.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import androidx.room.TypeConverter

enum class ReminderCycle(val label: String, val intervalHours: Long) {
    NONE("不提醒", 0L),
    EVERY_12H("每 12 小时", 12L),
    DAILY("每天一次", 24L),
    WEEKLY("每周一次", 168L);

    companion object {
        fun fromName(raw: String): ReminderCycle =
            entries.firstOrNull { it.name == raw } ?: NONE
    }
}

enum class TodoCadence(val label: String) {
    DAILY("日常"),
    WEEKLY("周常"),
    EVENT("活动");

    companion object {
        fun fromName(raw: String): TodoCadence =
            entries.firstOrNull { it.name == raw } ?: DAILY
    }
}

@Entity(tableName = "games")
data class GameEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val genre: String = "手游",
    val iconKey: String = "default",
    val accentColorLong: Long = 0xFF0F766E,
    val coverPath: String? = null,
    val packageName: String? = null,
    val reminderCycle: ReminderCycle = ReminderCycle.DAILY,
    val lastPlayedAtMillis: Long = 0L,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "game_todos",
    foreignKeys = [
        ForeignKey(
            entity = GameEntity::class,
            parentColumns = ["id"],
            childColumns = ["gameId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("gameId")]
)
data class GameTodoEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val gameId: Long,
    val title: String,
    val cadence: TodoCadence = TodoCadence.DAILY,
    val isDone: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis()
)

/**
 * Room 1对N 关联投影模型（类比 JPA @OneToMany 查询结果）
 */
data class GameWithTodos(
    @Embedded val game: GameEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "gameId"
    )
    val todos: List<GameTodoEntity>
) {
    val totalCount: Int get() = todos.size
    val doneCount: Int get() = todos.count { it.isDone }
    val pendingTodos: List<GameTodoEntity> get() = todos.filter { !it.isDone }
}

class GameConverters {
    @TypeConverter
    fun fromReminderCycle(value: ReminderCycle): String = value.name

    @TypeConverter
    fun toReminderCycle(raw: String): ReminderCycle = ReminderCycle.fromName(raw)

    @TypeConverter
    fun fromTodoCadence(value: TodoCadence): String = value.name

    @TypeConverter
    fun toTodoCadence(raw: String): TodoCadence = TodoCadence.fromName(raw)
}
