package com.synergeticsciences.sudokusolver.domain

/**
 * Core Sudoku solver using backtracking algorithm
 */
class SudokuSolver {
    
    /**
     * Solves a Sudoku puzzle using backtracking
     * @param board 9x9 grid where 0 represents empty cells
     * @return true if solved, false if no solution exists
     */
    fun solve(board: Array<IntArray>): Boolean {
        val emptyCell = findEmptyCell(board) ?: return true
        val (row, col) = emptyCell
        
        for (num in 1..9) {
            if (isValid(board, row, col, num)) {
                board[row][col] = num
                
                if (solve(board)) {
                    return true
                }
                
                // Backtrack
                board[row][col] = 0
            }
        }
        
        return false
    }
    
    /**
     * Counts the number of solutions for a given puzzle
     * @param board 9x9 grid
     * @param maxSolutions early exit when this count is reached (e.g., 2 to check uniqueness)
     * @return number of solutions found (up to maxSolutions)
     */
    fun countSolutions(board: Array<IntArray>, maxSolutions: Int = Int.MAX_VALUE): Int {
        var count = 0
        
        fun backtrack() {
            if (count >= maxSolutions) return
            
            val emptyCell = findEmptyCell(board)
            if (emptyCell == null) {
                count++
                return
            }
            
            val (row, col) = emptyCell
            
            for (num in 1..9) {
                if (isValid(board, row, col, num)) {
                    board[row][col] = num
                    backtrack()
                    board[row][col] = 0
                    
                    if (count >= maxSolutions) return
                }
            }
        }
        
        backtrack()
        return count
    }
    
    /**
     * Checks if placing a number at given position is valid
     */
    fun isValid(board: Array<IntArray>, row: Int, col: Int, num: Int): Boolean {
        // Check row
        for (c in 0..8) {
            if (board[row][c] == num) return false
        }
        
        // Check column
        for (r in 0..8) {
            if (board[r][col] == num) return false
        }
        
        // Check 3x3 box
        val boxRow = (row / 3) * 3
        val boxCol = (col / 3) * 3
        for (r in boxRow until boxRow + 3) {
            for (c in boxCol until boxCol + 3) {
                if (board[r][c] == num) return false
            }
        }
        
        return true
    }
    
    /**
     * Finds the next empty cell (with value 0)
     * @return Pair of (row, col) or null if no empty cells
     */
    private fun findEmptyCell(board: Array<IntArray>): Pair<Int, Int>? {
        for (row in 0..8) {
            for (col in 0..8) {
                if (board[row][col] == 0) {
                    return Pair(row, col)
                }
            }
        }
        return null
    }
    
    /**
     * Checks if the current board state has any conflicts
     */
    fun hasConflicts(board: Array<IntArray>): Boolean {
        for (row in 0..8) {
            for (col in 0..8) {
                val num = board[row][col]
                if (num != 0) {
                    // Temporarily remove the number to check if it's valid in this position
                    board[row][col] = 0
                    val valid = isValid(board, row, col, num)
                    board[row][col] = num
                    if (!valid) return true
                }
            }
        }
        return false
    }
    
    /**
     * Gets all valid candidates for a cell
     */
    fun getCandidates(board: Array<IntArray>, row: Int, col: Int): Set<Int> {
        if (board[row][col] != 0) return emptySet()
        
        val candidates = mutableSetOf<Int>()
        for (num in 1..9) {
            if (isValid(board, row, col, num)) {
                candidates.add(num)
            }
        }
        return candidates
    }
}

