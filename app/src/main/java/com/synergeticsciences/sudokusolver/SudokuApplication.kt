package com.synergeticsciences.sudokusolver

import android.app.Application
import com.synergeticsciences.sudokusolver.data.database.SudokuDatabase
import com.synergeticsciences.sudokusolver.data.repository.GameRepository

/**
 * Application class for dependency initialization
 */
class SudokuApplication : Application() {
    
    val database by lazy { SudokuDatabase.getDatabase(this) }
    val repository by lazy {
        GameRepository(
            database.gameDao(),
            database.statisticsDao()
        )
    }
}

