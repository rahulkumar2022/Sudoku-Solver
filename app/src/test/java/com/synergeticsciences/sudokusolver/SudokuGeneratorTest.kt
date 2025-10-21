package com.synergeticsciences.sudokusolver

import com.synergeticsciences.sudokusolver.domain.Difficulty
import com.synergeticsciences.sudokusolver.domain.SudokuGenerator
import com.synergeticsciences.sudokusolver.domain.SudokuSolver
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for SudokuGenerator
 */
class SudokuGeneratorTest {
    
    private lateinit var generator: SudokuGenerator
    private lateinit var solver: SudokuSolver
    
    @Before
    fun setup() {
        solver = SudokuSolver()
        generator = SudokuGenerator(solver)
    }
    
    @Test
    fun testGenerateEasyPuzzle() {
        val puzzle = generator.generate(Difficulty.EASY)
        
        assertNotNull("Puzzle should not be null", puzzle)
        assertTrue("Puzzle should have some empty cells", hasEmptyCells(puzzle))
        assertTrue("Generated puzzle should be valid", isValidPuzzle(puzzle))
        assertTrue("Easy puzzle should have 30-45 clues", countClues(puzzle) in 36..46)
    }
    
    @Test
    fun testGenerateMediumPuzzle() {
        val puzzle = generator.generate(Difficulty.MEDIUM)
        
        assertNotNull("Puzzle should not be null", puzzle)
        assertTrue("Puzzle should have some empty cells", hasEmptyCells(puzzle))
        assertTrue("Generated puzzle should be valid", isValidPuzzle(puzzle))
        assertTrue("Medium puzzle should have 27-36 clues", countClues(puzzle) in 31..36)
    }
    
    @Test
    fun testGenerateHardPuzzle() {
        val puzzle = generator.generate(Difficulty.HARD)
        
        assertNotNull("Puzzle should not be null", puzzle)
        assertTrue("Puzzle should have some empty cells", hasEmptyCells(puzzle))
        assertTrue("Generated puzzle should be valid", isValidPuzzle(puzzle))
        assertTrue("Hard puzzle should have 23-29 clues", countClues(puzzle) in 25..29)
    }
    
    @Test
    fun testGenerateExpertPuzzle() {
        val puzzle = generator.generate(Difficulty.EXPERT)
        
        assertNotNull("Puzzle should not be null", puzzle)
        assertTrue("Puzzle should have some empty cells", hasEmptyCells(puzzle))
        assertTrue("Generated puzzle should be valid", isValidPuzzle(puzzle))
        assertTrue("Expert puzzle should have 17-27 clues", countClues(puzzle) in 17..27)
    }
    
    @Test
    fun testPuzzleHasUniqueSolution() {
        val puzzle = generator.generate(Difficulty.MEDIUM)
        
        val puzzleCopy = generator.copyBoard(puzzle)
        val solutionCount = solver.countSolutions(puzzleCopy, 2)
        
        assertEquals("Generated puzzle should have exactly one solution", 1, solutionCount)
    }
    
    @Test
    fun testPuzzleIsSolvable() {
        val puzzle = generator.generate(Difficulty.HARD)
        
        val puzzleCopy = generator.copyBoard(puzzle)
        val solved = solver.solve(puzzleCopy)
        
        assertTrue("Generated puzzle should be solvable", solved)
        assertTrue("Solution should have no empty cells", !hasEmptyCells(puzzleCopy))
    }
    
    @Test
    fun testCopyBoard() {
        val original = arrayOf(
            intArrayOf(1, 2, 3, 4, 5, 6, 7, 8, 9),
            intArrayOf(4, 5, 6, 7, 8, 9, 1, 2, 3),
            intArrayOf(7, 8, 9, 1, 2, 3, 4, 5, 6),
            intArrayOf(2, 3, 4, 5, 6, 7, 8, 9, 1),
            intArrayOf(5, 6, 7, 8, 9, 1, 2, 3, 4),
            intArrayOf(8, 9, 1, 2, 3, 4, 5, 6, 7),
            intArrayOf(3, 4, 5, 6, 7, 8, 9, 1, 2),
            intArrayOf(6, 7, 8, 9, 1, 2, 3, 4, 5),
            intArrayOf(9, 1, 2, 3, 4, 5, 6, 7, 8)
        )
        
        val copy = generator.copyBoard(original)
        
        // Verify it's a proper copy
        assertNotSame("Copy should be a different instance", original, copy)
        
        for (row in 0..8) {
            assertNotSame("Each row should be a different instance", original[row], copy[row])
            assertArrayEquals("Content should match", original[row], copy[row])
        }
        
        // Modify copy and verify original is unchanged
        copy[0][0] = 999
        assertNotEquals("Original should not change when copy is modified", original[0][0], copy[0][0])
    }
    
    @Test
    fun testMultipleGenerationsProduceDifferentPuzzles() {
        val puzzle1 = generator.generate(Difficulty.MEDIUM)
        val puzzle2 = generator.generate(Difficulty.MEDIUM)
        
        var differences = 0
        for (row in 0..8) {
            for (col in 0..8) {
                if (puzzle1[row][col] != puzzle2[row][col]) {
                    differences++
                }
            }
        }
        
        assertTrue("Two consecutive generations should produce different puzzles", differences > 10)
    }
    
    @Test
    fun testGeneratedPuzzleStructure() {
        val puzzle = generator.generate(Difficulty.MEDIUM)
        
        // Verify board is 9x9
        assertEquals("Board should have 9 rows", 9, puzzle.size)
        for (row in puzzle) {
            assertEquals("Each row should have 9 columns", 9, row.size)
        }
        
        // Verify all cells contain valid values (0-9)
        for (row in 0..8) {
            for (col in 0..8) {
                assertTrue("Cell value should be 0-9", puzzle[row][col] in 0..9)
            }
        }
    }
    
    // Helper methods
    
    private fun hasEmptyCells(board: Array<IntArray>): Boolean {
        for (row in board) {
            for (cell in row) {
                if (cell == 0) return true
            }
        }
        return false
    }
    
    private fun countClues(board: Array<IntArray>): Int {
        var count = 0
        for (row in board) {
            for (cell in row) {
                if (cell != 0) count++
            }
        }
        return count
    }
    
    private fun isValidPuzzle(board: Array<IntArray>): Boolean {
        // Check for conflicts in current state
        for (row in 0..8) {
            for (col in 0..8) {
                val num = board[row][col]
                if (num != 0) {
                    // Temporarily remove to check validity
                    board[row][col] = 0
                    val valid = solver.isValid(board, row, col, num)
                    board[row][col] = num
                    if (!valid) return false
                }
            }
        }
        return true
    }
}

