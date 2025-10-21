package com.synergeticsciences.sudokusolver.data.dao

import androidx.room.*
import com.synergeticsciences.sudokusolver.data.model.GameEntity
import com.synergeticsciences.sudokusolver.data.model.StatisticsEntity
import com.synergeticsciences.sudokusolver.domain.Difficulty
import kotlinx.coroutines.flow.Flow

/**
 * DAO for game-related database operations
 */
@Dao
interface GameDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGame(game: GameEntity): Long
    
    @Update
    suspend fun updateGame(game: GameEntity)
    
    @Delete
    suspend fun deleteGame(game: GameEntity)
    
    @Query("SELECT * FROM games WHERE id = :gameId")
    suspend fun getGameById(gameId: Long): GameEntity?
    
    @Query("SELECT * FROM games WHERE isCompleted = 0 ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLastUnfinishedGame(): GameEntity?
    
    @Query("SELECT * FROM games ORDER BY timestamp DESC")
    fun getAllGames(): Flow<List<GameEntity>>
    
    @Query("SELECT * FROM games WHERE difficulty = :difficulty ORDER BY timestamp DESC")
    fun getGamesByDifficulty(difficulty: Difficulty): Flow<List<GameEntity>>
    
    @Query("DELETE FROM games WHERE isCompleted = 1 AND timestamp < :timestamp")
    suspend fun deleteOldCompletedGames(timestamp: Long)
    
    @Query("DELETE FROM games")
    suspend fun deleteAllGames()
}

/**
 * DAO for statistics-related database operations
 */
@Dao
interface StatisticsDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStatistics(statistics: StatisticsEntity)
    
    @Update
    suspend fun updateStatistics(statistics: StatisticsEntity)
    
    @Query("SELECT * FROM statistics WHERE difficulty = :difficulty")
    suspend fun getStatistics(difficulty: Difficulty): StatisticsEntity?
    
    @Query("SELECT * FROM statistics ORDER BY difficulty")
    fun getAllStatistics(): Flow<List<StatisticsEntity>>
    
    @Query("DELETE FROM statistics")
    suspend fun deleteAllStatistics()
    
    @Transaction
    suspend fun updateStatisticsForCompletedGame(difficulty: Difficulty, timeSeconds: Long) {
        val stats = getStatistics(difficulty) ?: StatisticsEntity(difficulty)
        
        val newGamesCompleted = stats.gamesCompleted + 1
        val newTotalTime = stats.totalTimeSeconds + timeSeconds
        val newBestTime = if (stats.bestTimeSeconds == null || timeSeconds < stats.bestTimeSeconds) {
            timeSeconds
        } else {
            stats.bestTimeSeconds
        }
        val newAverageTime = newTotalTime / newGamesCompleted
        
        insertStatistics(
            stats.copy(
                gamesCompleted = newGamesCompleted,
                totalTimeSeconds = newTotalTime,
                bestTimeSeconds = newBestTime,
                averageTimeSeconds = newAverageTime
            )
        )
    }
    
    @Transaction
    suspend fun incrementGamesPlayed(difficulty: Difficulty) {
        val stats = getStatistics(difficulty) ?: StatisticsEntity(difficulty)
        insertStatistics(stats.copy(gamesPlayed = stats.gamesPlayed + 1))
    }
}

