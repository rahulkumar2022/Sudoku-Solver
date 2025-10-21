package com.synergeticsciences.sudokusolver.ui.viewmodel

import com.synergeticsciences.sudokusolver.data.model.Move
import com.synergeticsciences.sudokusolver.domain.Difficulty

/**
 * UI State for the Sudoku game
 */
data class GameState(
    val puzzleBoard: Array<IntArray> = Array(9) { IntArray(9) },
    val currentBoard: Array<IntArray> = Array(9) { IntArray(9) },
    val solutionBoard: Array<IntArray> = Array(9) { IntArray(9) },
    val notes: Array<Array<MutableSet<Int>>> = Array(9) { Array(9) { mutableSetOf() } },
    val selectedCell: Pair<Int, Int>? = null,
    val conflicts: Set<Pair<Int, Int>> = emptySet(),
    val difficulty: Difficulty = Difficulty.EASY,
    val isPencilMode: Boolean = false,
    val isGameStarted: Boolean = false,
    val isGameCompleted: Boolean = false,
    val isPaused: Boolean = false,
    val elapsedTimeSeconds: Long = 0,
    val hintsRemaining: Int = 3,
    val moveHistory: List<Move> = emptyList(),
    val currentMoveIndex: Int = -1,
    val savedGameId: Long? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val numberCounts: Map<Int, Int> = emptyMap() // Count of each number (1-9) on the board
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as GameState

        if (!puzzleBoard.contentDeepEquals(other.puzzleBoard)) return false
        if (!currentBoard.contentDeepEquals(other.currentBoard)) return false
        if (!solutionBoard.contentDeepEquals(other.solutionBoard)) return false
        if (selectedCell != other.selectedCell) return false
        if (conflicts != other.conflicts) return false
        if (difficulty != other.difficulty) return false
        if (isPencilMode != other.isPencilMode) return false
        if (isGameStarted != other.isGameStarted) return false
        if (isGameCompleted != other.isGameCompleted) return false
        if (isPaused != other.isPaused) return false
        if (elapsedTimeSeconds != other.elapsedTimeSeconds) return false
        if (hintsRemaining != other.hintsRemaining) return false
        if (moveHistory != other.moveHistory) return false
        if (currentMoveIndex != other.currentMoveIndex) return false
        if (savedGameId != other.savedGameId) return false
        if (isLoading != other.isLoading) return false
        if (errorMessage != other.errorMessage) return false

        return true
    }

    override fun hashCode(): Int {
        var result = puzzleBoard.contentDeepHashCode()
        result = 31 * result + currentBoard.contentDeepHashCode()
        result = 31 * result + solutionBoard.contentDeepHashCode()
        result = 31 * result + (selectedCell?.hashCode() ?: 0)
        result = 31 * result + conflicts.hashCode()
        result = 31 * result + difficulty.hashCode()
        result = 31 * result + isPencilMode.hashCode()
        result = 31 * result + isGameStarted.hashCode()
        result = 31 * result + isGameCompleted.hashCode()
        result = 31 * result + isPaused.hashCode()
        result = 31 * result + elapsedTimeSeconds.hashCode()
        result = 31 * result + hintsRemaining
        result = 31 * result + moveHistory.hashCode()
        result = 31 * result + currentMoveIndex
        result = 31 * result + (savedGameId?.hashCode() ?: 0)
        result = 31 * result + isLoading.hashCode()
        result = 31 * result + (errorMessage?.hashCode() ?: 0)
        result = 31 * result + numberCounts.hashCode()
        return result
    }
    
    fun canUndo(): Boolean = currentMoveIndex >= 0
    fun canRedo(): Boolean = currentMoveIndex < moveHistory.size - 1
    fun isNumberComplete(number: Int): Boolean = numberCounts[number] == 9
}

/**
 * Statistics state
 */
data class StatisticsState(
    val easyStats: DifficultyStats? = null,
    val mediumStats: DifficultyStats? = null,
    val hardStats: DifficultyStats? = null,
    val expertStats: DifficultyStats? = null,
    val isLoading: Boolean = false
)

data class DifficultyStats(
    val gamesPlayed: Int,
    val gamesCompleted: Int,
    val bestTimeSeconds: Long?,
    val averageTimeSeconds: Long
)

