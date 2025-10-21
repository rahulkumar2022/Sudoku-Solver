package com.synergeticsciences.sudokusolver.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.synergeticsciences.sudokusolver.data.dao.GameDao
import com.synergeticsciences.sudokusolver.data.dao.StatisticsDao
import com.synergeticsciences.sudokusolver.data.model.GameEntity
import com.synergeticsciences.sudokusolver.data.model.StatisticsEntity

/**
 * Room database for Sudoku app
 */
@Database(
    entities = [GameEntity::class, StatisticsEntity::class],
    version = 1,
    exportSchema = false
)
abstract class SudokuDatabase : RoomDatabase() {
    
    abstract fun gameDao(): GameDao
    abstract fun statisticsDao(): StatisticsDao
    
    companion object {
        @Volatile
        private var INSTANCE: SudokuDatabase? = null
        
        fun getDatabase(context: Context): SudokuDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SudokuDatabase::class.java,
                    "sudoku_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

