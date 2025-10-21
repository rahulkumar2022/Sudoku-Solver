package com.synergeticsciences.sudokusolver.data.repository

import com.synergeticsciences.sudokusolver.data.dao.GameDao
import com.synergeticsciences.sudokusolver.data.dao.StatisticsDao
import com.synergeticsciences.sudokusolver.data.model.GameEntity
import com.synergeticsciences.sudokusolver.data.model.StatisticsEntity
import com.synergeticsciences.sudokusolver.domain.Difficulty
import kotlinx.coroutines.flow.Flow

/**
 * Repository for managing game data
 */
class GameRepository(
    private val gameDao: GameDao,
    private val statisticsDao: StatisticsDao
) {
    
    // Game operations
    suspend fun saveGame(game: GameEntity): Long {
        return gameDao.insertGame(game)
    }
    
    suspend fun updateGame(game: GameEntity) {
        gameDao.updateGame(game)
    }
    
    suspend fun deleteGame(game: GameEntity) {
        gameDao.deleteGame(game)
    }
    
    suspend fun getGameById(gameId: Long): GameEntity? {
        return gameDao.getGameById(gameId)
    }
    
    suspend fun getLastUnfinishedGame(): GameEntity? {
        return gameDao.getLastUnfinishedGame()
    }
    
    fun getAllGames(): Flow<List<GameEntity>> {
        return gameDao.getAllGames()
    }
    
    fun getGamesByDifficulty(difficulty: Difficulty): Flow<List<GameEntity>> {
        return gameDao.getGamesByDifficulty(difficulty)
    }
    
    suspend fun deleteAllGames() {
        gameDao.deleteAllGames()
    }
    
    // Statistics operations
    suspend fun getStatistics(difficulty: Difficulty): StatisticsEntity? {
        return statisticsDao.getStatistics(difficulty)
    }
    
    fun getAllStatistics(): Flow<List<StatisticsEntity>> {
        return statisticsDao.getAllStatistics()
    }
    
    suspend fun updateStatisticsForCompletedGame(difficulty: Difficulty, timeSeconds: Long) {
        statisticsDao.updateStatisticsForCompletedGame(difficulty, timeSeconds)
    }
    
    suspend fun incrementGamesPlayed(difficulty: Difficulty) {
        statisticsDao.incrementGamesPlayed(difficulty)
    }
    
    suspend fun deleteAllStatistics() {
        statisticsDao.deleteAllStatistics()
    }
}

