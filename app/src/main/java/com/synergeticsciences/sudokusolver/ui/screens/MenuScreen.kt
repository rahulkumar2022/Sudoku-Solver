package com.synergeticsciences.sudokusolver.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.synergeticsciences.sudokusolver.domain.Difficulty
import com.synergeticsciences.sudokusolver.ui.viewmodel.StatisticsState

/**
 * Main menu screen
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuScreen(
    hasUnfinishedGame: Boolean,
    statisticsState: StatisticsState,
    onNewGameClick: (Difficulty) -> Unit,
    onResumeClick: () -> Unit,
    onStatisticsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showDifficultyDialog by remember { mutableStateOf(false) }
    var showStatisticsDialog by remember { mutableStateOf(false) }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Sudoku") }
            )
        }
    ) { padding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
        ) {
            // App Title
            Text(
                text = "Sudoku",
                style = MaterialTheme.typography.displayLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Resume Game button (if available)
            if (hasUnfinishedGame) {
                Button(
                    onClick = onResumeClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text("Resume Game", style = MaterialTheme.typography.titleMedium)
                }
            }
            
            // New Game button
            Button(
                onClick = { showDifficultyDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Text("New Game", style = MaterialTheme.typography.titleMedium)
            }
            
            // Statistics button
            OutlinedButton(
                onClick = { showStatisticsDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.BarChart,
                    contentDescription = null,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Text("Statistics", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
    
    // Difficulty selection dialog
    if (showDifficultyDialog) {
        DifficultyDialog(
            onDismiss = { showDifficultyDialog = false },
            onDifficultySelected = { difficulty ->
                showDifficultyDialog = false
                onNewGameClick(difficulty)
            }
        )
    }
    
    // Statistics dialog
    if (showStatisticsDialog) {
        StatisticsDialog(
            statisticsState = statisticsState,
            onDismiss = { showStatisticsDialog = false }
        )
    }
}

/**
 * Dialog for selecting difficulty
 */
@Composable
fun DifficultyDialog(
    onDismiss: () -> Unit,
    onDifficultySelected: (Difficulty) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Select Difficulty") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DifficultyButton(
                    difficulty = Difficulty.EASY,
                    description = "Perfect for beginners",
                    onClick = { onDifficultySelected(Difficulty.EASY) }
                )
                DifficultyButton(
                    difficulty = Difficulty.MEDIUM,
                    description = "A moderate challenge",
                    onClick = { onDifficultySelected(Difficulty.MEDIUM) }
                )
                DifficultyButton(
                    difficulty = Difficulty.HARD,
                    description = "For experienced players",
                    onClick = { onDifficultySelected(Difficulty.HARD) }
                )
                DifficultyButton(
                    difficulty = Difficulty.EXPERT,
                    description = "Ultimate challenge",
                    onClick = { onDifficultySelected(Difficulty.EXPERT) }
                )
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun DifficultyButton(
    difficulty: Difficulty,
    description: String,
    onClick: () -> Unit
) {
    OutlinedCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Text(
                text = difficulty.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Statistics dialog
 */
@Composable
fun StatisticsDialog(
    statisticsState: StatisticsState,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Statistics") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (statisticsState.isLoading) {
                    CircularProgressIndicator()
                } else {
                    StatisticsCard("Easy", statisticsState.easyStats)
                    StatisticsCard("Medium", statisticsState.mediumStats)
                    StatisticsCard("Hard", statisticsState.hardStats)
                    StatisticsCard("Expert", statisticsState.expertStats)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
private fun StatisticsCard(
    difficulty: String,
    stats: com.synergeticsciences.sudokusolver.ui.viewmodel.DifficultyStats?
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Text(
                text = difficulty,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            
            if (stats != null && stats.gamesPlayed > 0) {
                Text(
                    text = "Games played: ${stats.gamesPlayed}",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "Completed: ${stats.gamesCompleted}",
                    style = MaterialTheme.typography.bodySmall
                )
                stats.bestTimeSeconds?.let { bestTime ->
                    val minutes = bestTime / 60
                    val seconds = bestTime % 60
                    Text(
                        text = "Best time: ${minutes}:${String.format("%02d", seconds)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                if (stats.averageTimeSeconds > 0) {
                    val avgMinutes = stats.averageTimeSeconds / 60
                    val avgSeconds = stats.averageTimeSeconds % 60
                    Text(
                        text = "Avg time: ${avgMinutes}:${String.format("%02d", avgSeconds)}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            } else {
                Text(
                    text = "No games played yet",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

