package com.synergeticsciences.sudokusolver.domain

import kotlin.random.Random

/**
 * Generates valid Sudoku puzzles with varying difficulty levels
 */
class SudokuGenerator(private val solver: SudokuSolver = SudokuSolver()) {
    
    /**
     * Generates a new Sudoku puzzle
     * @param difficulty The difficulty level
     * @return A valid 9x9 Sudoku puzzle with a unique solution
     */
    fun generate(difficulty: Difficulty): Array<IntArray> {
        // Start with a complete valid board
        val board = generateCompleteBoard()
        
        // Remove cells based on difficulty
        val cellsToRemove = when (difficulty) {
            Difficulty.EASY -> 35      // ~35-40 cells removed
            Difficulty.MEDIUM -> 45    // ~45-50 cells removed
            Difficulty.HARD -> 52      // ~52-56 cells removed
            Difficulty.EXPERT -> 58    // ~58-62 cells removed
        }
        
        return removeCells(board, cellsToRemove, cellsToRemove + 5)
    }
    
    /**
     * Generates a complete valid Sudoku board
     */
    private fun generateCompleteBoard(): Array<IntArray> {
        val board = Array(9) { IntArray(9) }
        
        // Fill diagonal 3x3 boxes first (they don't affect each other)
        fillDiagonalBoxes(board)
        
        // Fill remaining cells
        solver.solve(board)
        
        return board
    }
    
    /**
     * Fills the three diagonal 3x3 boxes (top-left, center, bottom-right)
     */
    private fun fillDiagonalBoxes(board: Array<IntArray>) {
        for (box in 0..2) {
            fillBox(board, box * 3, box * 3)
        }
    }
    
    /**
     * Fills a 3x3 box with random numbers 1-9
     */
    private fun fillBox(board: Array<IntArray>, row: Int, col: Int) {
        val numbers = (1..9).shuffled(Random)
        var idx = 0
        
        for (r in row until row + 3) {
            for (c in col until col + 3) {
                board[r][c] = numbers[idx++]
            }
        }
    }
    
    /**
     * Removes cells from a complete board while ensuring unique solution
     * @param board Complete solved board
     * @param minToRemove Minimum number of cells to remove
     * @param maxToRemove Maximum number of cells to remove
     */
    private fun removeCells(
        board: Array<IntArray>,
        minToRemove: Int,
        maxToRemove: Int
    ): Array<IntArray> {
        val result = board.map { it.clone() }.toTypedArray()
        val cells = mutableListOf<Pair<Int, Int>>()
        
        // Create list of all cells
        for (row in 0..8) {
            for (col in 0..8) {
                cells.add(Pair(row, col))
            }
        }
        
        // Shuffle to remove in random order
        cells.shuffle(Random)
        
        var removed = 0
        val maxAttempts = 81
        var attempts = 0
        
        for ((row, col) in cells) {
            if (removed >= maxToRemove) break
            if (attempts >= maxAttempts) break
            
            attempts++
            val backup = result[row][col]
            result[row][col] = 0
            
            // Check if puzzle still has unique solution
            val copyBoard = result.map { it.clone() }.toTypedArray()
            val solutions = solver.countSolutions(copyBoard, 2)
            
            if (solutions == 1) {
                removed++
            } else {
                // Restore the cell if multiple solutions exist
                result[row][col] = backup
            }
            
            // Early exit if we've removed minimum required
            if (removed >= minToRemove && Random.nextFloat() < 0.3f) {
                break
            }
        }
        
        return result
    }
    
    /**
     * Creates a deep copy of a board
     */
    fun copyBoard(board: Array<IntArray>): Array<IntArray> {
        return board.map { it.clone() }.toTypedArray()
    }
}

/**
 * Difficulty levels for Sudoku puzzles
 */
enum class Difficulty {
    EASY,
    MEDIUM,
    HARD,
    EXPERT
}

