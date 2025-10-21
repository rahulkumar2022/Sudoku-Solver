package com.synergeticsciences.sudokusolver

import com.synergeticsciences.sudokusolver.domain.SudokuSolver
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for SudokuSolver
 */
class SudokuSolverTest {
    
    private lateinit var solver: SudokuSolver
    
    @Before
    fun setup() {
        solver = SudokuSolver()
    }
    
    @Test
    fun testSolveValidPuzzle() {
        val board = arrayOf(
            intArrayOf(5, 3, 0, 0, 7, 0, 0, 0, 0),
            intArrayOf(6, 0, 0, 1, 9, 5, 0, 0, 0),
            intArrayOf(0, 9, 8, 0, 0, 0, 0, 6, 0),
            intArrayOf(8, 0, 0, 0, 6, 0, 0, 0, 3),
            intArrayOf(4, 0, 0, 8, 0, 3, 0, 0, 1),
            intArrayOf(7, 0, 0, 0, 2, 0, 0, 0, 6),
            intArrayOf(0, 6, 0, 0, 0, 0, 2, 8, 0),
            intArrayOf(0, 0, 0, 4, 1, 9, 0, 0, 5),
            intArrayOf(0, 0, 0, 0, 8, 0, 0, 7, 9)
        )
        
        val solved = solver.solve(board)
        
        assertTrue("Puzzle should be solvable", solved)
        assertTrue("Solution should have no empty cells", hasNoEmptyCells(board))
        assertTrue("Solution should be valid", isValidSolution(board))
    }
    
    @Test
    fun testSolveEmptyBoard() {
        val board = Array(9) { IntArray(9) }
        
        val solved = solver.solve(board)
        
        assertTrue("Empty board should be solvable", solved)
        assertTrue("Solution should have no empty cells", hasNoEmptyCells(board))
        assertTrue("Solution should be valid", isValidSolution(board))
    }
    
    @Test
    fun testIsValid() {
        val board = Array(9) { IntArray(9) }
        
        // Valid placement
        assertTrue(solver.isValid(board, 0, 0, 5))
        
        // Place the number
        board[0][0] = 5
        
        // Invalid placement in same row
        assertFalse(solver.isValid(board, 0, 1, 5))
        
        // Invalid placement in same column
        assertFalse(solver.isValid(board, 1, 0, 5))
        
        // Invalid placement in same 3x3 box
        assertFalse(solver.isValid(board, 1, 1, 5))
        
        // Valid placement elsewhere
        assertTrue(solver.isValid(board, 3, 3, 5))
    }
    
    @Test
    fun testCountSolutionsUnique() {
        // This puzzle has a unique solution
        val board = arrayOf(
            intArrayOf(5, 3, 0, 0, 7, 0, 0, 0, 0),
            intArrayOf(6, 0, 0, 1, 9, 5, 0, 0, 0),
            intArrayOf(0, 9, 8, 0, 0, 0, 0, 6, 0),
            intArrayOf(8, 0, 0, 0, 6, 0, 0, 0, 3),
            intArrayOf(4, 0, 0, 8, 0, 3, 0, 0, 1),
            intArrayOf(7, 0, 0, 0, 2, 0, 0, 0, 6),
            intArrayOf(0, 6, 0, 0, 0, 0, 2, 8, 0),
            intArrayOf(0, 0, 0, 4, 1, 9, 0, 0, 5),
            intArrayOf(0, 0, 0, 0, 8, 0, 0, 7, 9)
        )
        
        val count = solver.countSolutions(board, 2)
        
        assertEquals("Puzzle should have exactly one solution", 1, count)
    }
    
    @Test
    fun testCountSolutionsMultiple() {
        // Puzzle with very few clues - designed to have multiple solutions
        val board = arrayOf(
            intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0),
            intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0),
            intArrayOf(0, 0, 1, 0, 0, 0, 0, 0, 0),
            intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0),
            intArrayOf(0, 0, 0, 0, 5, 0, 0, 0, 0),
            intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0),
            intArrayOf(0, 0, 0, 0, 0, 0, 9, 0, 0),
            intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0),
            intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0)
        )
        
        // This should find at least 2 solutions (early exit)
        val count = solver.countSolutions(board, 2)
        
        assertTrue("Puzzle with few clues should have multiple solutions", count >= 2)
    }
    
    @Test
    fun testHasConflicts() {
        val board = arrayOf(
            intArrayOf(5, 3, 0, 0, 7, 0, 0, 0, 0),
            intArrayOf(6, 0, 0, 1, 9, 5, 0, 0, 0),
            intArrayOf(0, 9, 8, 0, 0, 0, 0, 6, 0),
            intArrayOf(8, 0, 0, 0, 6, 0, 0, 0, 3),
            intArrayOf(4, 0, 0, 8, 0, 3, 0, 0, 1),
            intArrayOf(7, 0, 0, 0, 2, 0, 0, 0, 6),
            intArrayOf(0, 6, 0, 0, 0, 0, 2, 8, 0),
            intArrayOf(0, 0, 0, 4, 1, 9, 0, 0, 5),
            intArrayOf(0, 0, 0, 0, 8, 0, 0, 7, 9)
        )
        
        assertFalse("Valid board should have no conflicts", solver.hasConflicts(board))
        
        // Create a conflict
        board[0][2] = 5 // Same as board[0][0]
        
        assertTrue("Board with duplicate in row should have conflicts", solver.hasConflicts(board))
    }
    
    @Test
    fun testGetCandidates() {
        val board = arrayOf(
            intArrayOf(5, 3, 0, 0, 7, 0, 0, 0, 0),
            intArrayOf(6, 0, 0, 1, 9, 5, 0, 0, 0),
            intArrayOf(0, 9, 8, 0, 0, 0, 0, 6, 0),
            intArrayOf(8, 0, 0, 0, 6, 0, 0, 0, 3),
            intArrayOf(4, 0, 0, 8, 0, 3, 0, 0, 1),
            intArrayOf(7, 0, 0, 0, 2, 0, 0, 0, 6),
            intArrayOf(0, 6, 0, 0, 0, 0, 2, 8, 0),
            intArrayOf(0, 0, 0, 4, 1, 9, 0, 0, 5),
            intArrayOf(0, 0, 0, 0, 8, 0, 0, 7, 9)
        )
        
        val candidates = solver.getCandidates(board, 0, 2)
        
        assertTrue("Should have at least one candidate", candidates.isNotEmpty())
        assertFalse("Should not contain 5 (row conflict)", candidates.contains(5))
        assertFalse("Should not contain 3 (row conflict)", candidates.contains(3))
        assertFalse("Should not contain 7 (row conflict)", candidates.contains(7))
        assertFalse("Should not contain 8 (column conflict)", candidates.contains(8))
        assertFalse("Should not contain 6 (box conflict)", candidates.contains(6))
        assertFalse("Should not contain 9 (box conflict)", candidates.contains(9))
    }
    
    @Test
    fun testGetCandidatesForFilledCell() {
        val board = Array(9) { IntArray(9) }
        board[0][0] = 5
        
        val candidates = solver.getCandidates(board, 0, 0)
        
        assertTrue("Filled cell should have no candidates", candidates.isEmpty())
    }
    
    // Helper methods
    
    private fun hasNoEmptyCells(board: Array<IntArray>): Boolean {
        for (row in board) {
            for (cell in row) {
                if (cell == 0) return false
            }
        }
        return true
    }
    
    private fun isValidSolution(board: Array<IntArray>): Boolean {
        // Check rows
        for (row in 0..8) {
            val seen = mutableSetOf<Int>()
            for (col in 0..8) {
                val num = board[row][col]
                if (num < 1 || num > 9 || seen.contains(num)) return false
                seen.add(num)
            }
        }
        
        // Check columns
        for (col in 0..8) {
            val seen = mutableSetOf<Int>()
            for (row in 0..8) {
                val num = board[row][col]
                if (seen.contains(num)) return false
                seen.add(num)
            }
        }
        
        // Check 3x3 boxes
        for (boxRow in 0..2) {
            for (boxCol in 0..2) {
                val seen = mutableSetOf<Int>()
                for (r in 0..2) {
                    for (c in 0..2) {
                        val num = board[boxRow * 3 + r][boxCol * 3 + c]
                        if (seen.contains(num)) return false
                        seen.add(num)
                    }
                }
            }
        }
        
        return true
    }
}

