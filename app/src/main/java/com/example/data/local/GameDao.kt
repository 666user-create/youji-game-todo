package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {
    @Transaction
    @Query("SELECT * FROM games ORDER BY lastPlayedAtMillis DESC, createdAtMillis DESC")
    fun observeAllGamesWithTodos(): Flow<List<GameWithTodos>>

    @Transaction
    @Query("SELECT * FROM games WHERE id = :gameId LIMIT 1")
    fun observeGameWithTodos(gameId: Long): Flow<GameWithTodos?>

    @Transaction
    @Query("SELECT * FROM games WHERE id = :gameId LIMIT 1")
    suspend fun getGameWithTodosOnce(gameId: Long): GameWithTodos?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGame(game: GameEntity): Long

    @Update
    suspend fun updateGame(game: GameEntity)

    @Delete
    suspend fun deleteGame(game: GameEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTodo(todo: GameTodoEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTodos(todos: List<GameTodoEntity>)

    @Update
    suspend fun updateTodo(todo: GameTodoEntity)

    @Delete
    suspend fun deleteTodo(todo: GameTodoEntity)

    @Query("UPDATE game_todos SET isDone = 1 WHERE gameId = :gameId")
    suspend fun markAllTodosDone(gameId: Long)

    @Query("UPDATE game_todos SET isDone = 0 WHERE gameId = :gameId AND cadence = :cadence")
    suspend fun resetTodosByCadence(gameId: Long, cadence: TodoCadence)
}
