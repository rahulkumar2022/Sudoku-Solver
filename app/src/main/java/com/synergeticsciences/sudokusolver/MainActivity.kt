package com.synergeticsciences.sudokusolver

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.synergeticsciences.sudokusolver.domain.Difficulty
import com.synergeticsciences.sudokusolver.ui.screens.GameScreen
import com.synergeticsciences.sudokusolver.ui.screens.MenuScreen
import com.synergeticsciences.sudokusolver.ui.theme.SudokuSolverTheme
import com.synergeticsciences.sudokusolver.ui.viewmodel.SudokuViewModel
import com.synergeticsciences.sudokusolver.ui.viewmodel.SudokuViewModelFactory

class MainActivity : ComponentActivity() {
    
    private val viewModel: SudokuViewModel by viewModels {
        SudokuViewModelFactory((application as SudokuApplication).repository)
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SudokuSolverTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    SudokuApp(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun SudokuApp(viewModel: SudokuViewModel) {
    val gameState by viewModel.gameState.collectAsStateWithLifecycle()
    val statisticsState by viewModel.statisticsState.collectAsStateWithLifecycle()
    
    var currentScreen by remember { mutableStateOf(Screen.MENU) }
    
    // Load last game on first composition
    LaunchedEffect(Unit) {
        viewModel.loadLastGame()
    }
    
    when (currentScreen) {
        Screen.MENU -> {
            MenuScreen(
                hasUnfinishedGame = gameState.isGameStarted && !gameState.isGameCompleted,
                statisticsState = statisticsState,
                onNewGameClick = { difficulty ->
                    viewModel.startNewGame(difficulty)
                    currentScreen = Screen.GAME
                },
                onResumeClick = {
                    viewModel.loadLastGame()
                    currentScreen = Screen.GAME
                },
                onStatisticsClick = { /* Already shown in dialog */ }
            )
        }
        
        Screen.GAME -> {
            if (gameState.isGameStarted) {
                GameScreen(
                    gameState = gameState,
                    onCellClick = { row, col -> viewModel.selectCell(row, col) },
                    onNumberClick = { number -> viewModel.enterNumber(number) },
                    onClearClick = { viewModel.clearCell() },
                    onUndoClick = { viewModel.undo() },
                    onRedoClick = { viewModel.redo() },
                    onHintClick = { viewModel.useHint() },
                    onPencilClick = { viewModel.togglePencilMode() },
                    onPauseClick = {
                        if (gameState.isPaused) {
                            viewModel.resumeGame()
                        } else {
                            viewModel.pauseGame()
                        }
                    },
                    onMenuClick = {
                        if (gameState.isGameCompleted) {
                            currentScreen = Screen.MENU
                        } else {
                            viewModel.pauseGame()
                            currentScreen = Screen.MENU
                        }
                    }
                )
            } else {
                // If no game is started, go back to menu
                LaunchedEffect(Unit) {
                    currentScreen = Screen.MENU
                }
            }
        }
    }
}

enum class Screen {
    MENU,
    GAME
}
