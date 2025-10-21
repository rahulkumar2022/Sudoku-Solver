package com.synergeticsciences.sudokusolver.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.synergeticsciences.sudokusolver.ui.components.*
import com.synergeticsciences.sudokusolver.ui.viewmodel.GameState

/**
 * Main game screen
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(
    gameState: GameState,
    onCellClick: (Int, Int) -> Unit,
    onNumberClick: (Int) -> Unit,
    onClearClick: () -> Unit,
    onUndoClick: () -> Unit,
    onRedoClick: () -> Unit,
    onHintClick: () -> Unit,
    onPencilClick: () -> Unit,
    onPauseClick: () -> Unit,
    onMenuClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (gameState.isPaused) {
        PausedScreen(
            onResumeClick = onPauseClick,
            onMenuClick = onMenuClick
        )
    } else if (gameState.isGameCompleted) {
        CompletionScreen(
            timeSeconds = gameState.elapsedTimeSeconds,
            difficulty = gameState.difficulty.name,
            onNewGameClick = onMenuClick
        )
    } else {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DifficultyBadge(difficulty = gameState.difficulty.name)
                            Spacer(modifier = Modifier.weight(1f))
                            TimerDisplay(timeSeconds = gameState.elapsedTimeSeconds)
                        }
                    },
                    actions = {
                        IconButton(onClick = onPauseClick) {
                            Icon(
                                imageVector = Icons.Default.Pause,
                                contentDescription = "Pause"
                            )
                        }
                        IconButton(onClick = onMenuClick) {
                            Icon(
                                imageVector = Icons.Default.Home,
                                contentDescription = "Menu"
                            )
                        }
                    }
                )
            }
        ) { padding ->
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Sudoku Grid
                SudokuGrid(
                    puzzleBoard = gameState.puzzleBoard,
                    currentBoard = gameState.currentBoard,
                    notes = gameState.notes.map { it.map { set -> set as Set<Int> }.toTypedArray() }.toTypedArray(),
                    selectedCell = gameState.selectedCell,
                    conflicts = gameState.conflicts,
                    onCellClick = onCellClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
                
                // Game Controls
                GameControls(
                    isPencilMode = gameState.isPencilMode,
                    canUndo = gameState.canUndo(),
                    canRedo = gameState.canRedo(),
                    hintsRemaining = gameState.hintsRemaining,
                    onUndoClick = onUndoClick,
                    onRedoClick = onRedoClick,
                    onHintClick = onHintClick,
                    onPencilClick = onPencilClick
                )
                
                // Number Pad
                NumberPad(
                    onNumberClick = onNumberClick,
                    onClearClick = onClearClick,
                    enabled = !gameState.isGameCompleted,
                    completedNumbers = (1..9).filter { gameState.isNumberComplete(it) }.toSet()
                )
            }
        }
    }
}

/**
 * Paused screen overlay
 */
@Composable
fun PausedScreen(
    onResumeClick: () -> Unit,
    onMenuClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Game Paused",
                    style = MaterialTheme.typography.headlineMedium
                )
                
                Button(
                    onClick = onResumeClick,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text("Resume")
                }
                
                OutlinedButton(
                    onClick = onMenuClick,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.Home,
                        contentDescription = null,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text("Main Menu")
                }
            }
        }
    }
}

/**
 * Game completion screen
 */
@Composable
fun CompletionScreen(
    timeSeconds: Long,
    difficulty: String,
    onNewGameClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(64.dp)
                )
                
                Text(
                    text = "Puzzle Solved!",
                    style = MaterialTheme.typography.headlineMedium
                )
                
                Text(
                    text = "Difficulty: $difficulty",
                    style = MaterialTheme.typography.bodyLarge
                )
                
                val hours = timeSeconds / 3600
                val minutes = (timeSeconds % 3600) / 60
                val seconds = timeSeconds % 60
                val timeText = if (hours > 0) {
                    String.format("Time: %d:%02d:%02d", hours, minutes, seconds)
                } else {
                    String.format("Time: %02d:%02d", minutes, seconds)
                }
                
                Text(
                    text = timeText,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                
                Button(
                    onClick = onNewGameClick,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.Home,
                        contentDescription = null,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text("Main Menu")
                }
            }
        }
    }
}

