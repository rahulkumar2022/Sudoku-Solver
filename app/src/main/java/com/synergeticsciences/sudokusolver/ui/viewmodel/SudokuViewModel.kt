package com.synergeticsciences.sudokusolver.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.synergeticsciences.sudokusolver.data.model.GameEntity
import com.synergeticsciences.sudokusolver.data.model.Move
import com.synergeticsciences.sudokusolver.data.model.SerializationHelper
import com.synergeticsciences.sudokusolver.data.repository.GameRepository
import com.synergeticsciences.sudokusolver.domain.Difficulty
import com.synergeticsciences.sudokusolver.domain.SudokuGenerator
import com.synergeticsciences.sudokusolver.domain.SudokuSolver
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel for Sudoku game logic
 */
class SudokuViewModel(
    private val repository: GameRepository,
    private val generator: SudokuGenerator = SudokuGenerator(),
    private val solver: SudokuSolver = SudokuSolver()
) : ViewModel() {
    
    private val _gameState = MutableStateFlow(GameState())
    val gameState: StateFlow<GameState> = _gameState.asStateFlow()
    
    private val _statisticsState = MutableStateFlow(StatisticsState())
    val statisticsState: StateFlow<StatisticsState> = _statisticsState.asStateFlow()
    
    private var timerJob: Job? = null
    private var autoSaveJob: Job? = null
    
    init {
        loadStatistics()
    }
    
    // ========== Game Creation and Loading ==========
    
    fun startNewGame(difficulty: Difficulty) {
        viewModelScope.launch {
            _gameState.update { it.copy(isLoading = true) }
            
            // Generate new puzzle
            val puzzleBoard = generator.generate(difficulty)
            val solutionBoard = generator.copyBoard(puzzleBoard)
            solver.solve(solutionBoard)
            
            val currentBoard = generator.copyBoard(puzzleBoard)
            
            _gameState.update {
                GameState(
                    puzzleBoard = puzzleBoard,
                    currentBoard = currentBoard,
                    solutionBoard = solutionBoard,
                    difficulty = difficulty,
                    isGameStarted = true,
                    hintsRemaining = when (difficulty) {
                        Difficulty.EASY -> 5
                        Difficulty.MEDIUM -> 4
                        Difficulty.HARD -> 3
                        Difficulty.EXPERT -> 2
                    },
                    notes = Array(9) { Array(9) { mutableSetOf() } },
                    numberCounts = countNumbers(currentBoard)
                )
            }
            
            repository.incrementGamesPlayed(difficulty)
            startTimer()
            startAutoSave()
        }
    }
    
    fun loadLastGame() {
        viewModelScope.launch {
            val game = repository.getLastUnfinishedGame()
            if (game != null) {
                loadGameFromEntity(game)
                startTimer()
                startAutoSave()
            }
        }
    }
    
    private fun loadGameFromEntity(game: GameEntity) {
        val puzzleBoard = SerializationHelper.stringToBoard(game.puzzleBoard)
        val currentBoard = SerializationHelper.stringToBoard(game.currentBoard)
        val solutionBoard = SerializationHelper.stringToBoard(game.solutionBoard)
        val notes = SerializationHelper.stringToNotes(game.notes)
        val moveHistory = SerializationHelper.stringToMoves(game.moveHistory)
        
        _gameState.update {
            it.copy(
                puzzleBoard = puzzleBoard,
                currentBoard = currentBoard,
                solutionBoard = solutionBoard,
                notes = notes,
                difficulty = game.difficulty,
                elapsedTimeSeconds = game.elapsedTimeSeconds,
                hintsRemaining = 5 - game.hintsUsed,
                moveHistory = moveHistory,
                currentMoveIndex = moveHistory.size - 1,
                isGameStarted = true,
                isGameCompleted = game.isCompleted,
                savedGameId = game.id,
                numberCounts = countNumbers(currentBoard)
            )
        }
        
        updateConflicts()
    }
    
    // ========== Cell Operations ==========
    
    fun selectCell(row: Int, col: Int) {
        _gameState.update { 
            it.copy(selectedCell = if (it.selectedCell == Pair(row, col)) null else Pair(row, col))
        }
    }
    
    fun enterNumber(number: Int) {
        val state = _gameState.value
        val selected = state.selectedCell ?: return
        
        if (state.isGameCompleted || state.isPaused) return
        
        val (row, col) = selected
        
        // Can't modify puzzle cells
        if (state.puzzleBoard[row][col] != 0) return
        
        if (state.isPencilMode) {
            // Toggle note
            val newNotes = state.notes.map { it.map { set -> set.toMutableSet() }.toTypedArray() }.toTypedArray()
            val cellNotes = newNotes[row][col]
            val oldNotes = cellNotes.toSet()
            
            if (cellNotes.contains(number)) {
                cellNotes.remove(number)
            } else {
                cellNotes.add(number)
            }
            
            val move = Move(row, col, state.currentBoard[row][col], state.currentBoard[row][col], oldNotes, cellNotes.toSet())
            addMove(move)
            
            _gameState.update { it.copy(notes = newNotes) }
        } else {
            // Place number
            val oldValue = state.currentBoard[row][col]
            val newValue = if (oldValue == number) 0 else number
            
            val newBoard = state.currentBoard.map { it.clone() }.toTypedArray()
            newBoard[row][col] = newValue
            
            // Clear notes for this cell when placing a number
            val newNotes = state.notes.map { it.map { set -> set.toMutableSet() }.toTypedArray() }.toTypedArray()
            val oldNotesSet = newNotes[row][col].toSet()
            if (newValue != 0) {
                newNotes[row][col].clear()
            }
            
            val move = Move(row, col, oldValue, newValue, oldNotesSet, newNotes[row][col].toSet())
            addMove(move)
            
            _gameState.update { 
                it.copy(
                    currentBoard = newBoard,
                    notes = newNotes,
                    numberCounts = countNumbers(newBoard)
                )
            }
            
            updateConflicts()
            checkCompletion()
        }
    }
    
    fun clearCell() {
        val state = _gameState.value
        val selected = state.selectedCell ?: return
        
        if (state.isGameCompleted || state.isPaused) return
        
        val (row, col) = selected
        
        // Can't modify puzzle cells
        if (state.puzzleBoard[row][col] != 0) return
        
        val oldValue = state.currentBoard[row][col]
        if (oldValue == 0 && state.notes[row][col].isEmpty()) return
        
        val newBoard = state.currentBoard.map { it.clone() }.toTypedArray()
        newBoard[row][col] = 0
        
        val newNotes = state.notes.map { it.map { set -> set.toMutableSet() }.toTypedArray() }.toTypedArray()
        val oldNotesSet = newNotes[row][col].toSet()
        newNotes[row][col].clear()
        
        val move = Move(row, col, oldValue, 0, oldNotesSet, emptySet())
        addMove(move)
        
        _gameState.update { 
            it.copy(
                currentBoard = newBoard,
                notes = newNotes,
                numberCounts = countNumbers(newBoard)
            )
        }
        
        updateConflicts()
    }
    
    // ========== Hint System ==========
    
    fun useHint() {
        val state = _gameState.value
        if (state.hintsRemaining <= 0 || state.isGameCompleted || state.isPaused) return
        
        val selected = state.selectedCell
        if (selected != null) {
            val (row, col) = selected
            if (state.puzzleBoard[row][col] == 0 && state.currentBoard[row][col] == 0) {
                val correctValue = state.solutionBoard[row][col]
                
                val newBoard = state.currentBoard.map { it.clone() }.toTypedArray()
                newBoard[row][col] = correctValue
                
                val newNotes = state.notes.map { it.map { set -> set.toMutableSet() }.toTypedArray() }.toTypedArray()
                val oldNotesSet = newNotes[row][col].toSet()
                newNotes[row][col].clear()
                
                val move = Move(row, col, 0, correctValue, oldNotesSet, emptySet())
                addMove(move)
                
                _gameState.update { 
                    it.copy(
                        currentBoard = newBoard,
                        notes = newNotes,
                        hintsRemaining = it.hintsRemaining - 1,
                        numberCounts = countNumbers(newBoard)
                    )
                }
                
                updateConflicts()
                checkCompletion()
            }
        }
    }
    
    // ========== Undo/Redo ==========
    
    fun undo() {
        val state = _gameState.value
        if (!state.canUndo() || state.isGameCompleted || state.isPaused) return
        
        val move = state.moveHistory[state.currentMoveIndex]
        val newBoard = state.currentBoard.map { it.clone() }.toTypedArray()
        newBoard[move.row][move.col] = move.oldValue
        
        val newNotes = state.notes.map { it.map { set -> set.toMutableSet() }.toTypedArray() }.toTypedArray()
        newNotes[move.row][move.col] = move.oldNotes.toMutableSet()
        
        _gameState.update { 
            it.copy(
                currentBoard = newBoard,
                notes = newNotes,
                currentMoveIndex = it.currentMoveIndex - 1,
                numberCounts = countNumbers(newBoard)
            )
        }
        
        updateConflicts()
    }
    
    fun redo() {
        val state = _gameState.value
        if (!state.canRedo() || state.isGameCompleted || state.isPaused) return
        
        val move = state.moveHistory[state.currentMoveIndex + 1]
        val newBoard = state.currentBoard.map { it.clone() }.toTypedArray()
        newBoard[move.row][move.col] = move.newValue
        
        val newNotes = state.notes.map { it.map { set -> set.toMutableSet() }.toTypedArray() }.toTypedArray()
        newNotes[move.row][move.col] = move.newNotes.toMutableSet()
        
        _gameState.update { 
            it.copy(
                currentBoard = newBoard,
                notes = newNotes,
                currentMoveIndex = it.currentMoveIndex + 1,
                numberCounts = countNumbers(newBoard)
            )
        }
        
        updateConflicts()
        checkCompletion()
    }
    
    private fun addMove(move: Move) {
        val state = _gameState.value
        val newHistory = state.moveHistory.take(state.currentMoveIndex + 1) + move
        
        _gameState.update { 
            it.copy(
                moveHistory = newHistory,
                currentMoveIndex = newHistory.size - 1
            )
        }
    }
    
    // ========== Game Control ==========
    
    fun togglePencilMode() {
        _gameState.update { it.copy(isPencilMode = !it.isPencilMode) }
    }
    
    fun pauseGame() {
        _gameState.update { it.copy(isPaused = true) }
        timerJob?.cancel()
        saveGame()
    }
    
    fun resumeGame() {
        _gameState.update { it.copy(isPaused = false) }
        startTimer()
    }
    
    fun resetGame() {
        val state = _gameState.value
        val newBoard = generator.copyBoard(state.puzzleBoard)
        
        _gameState.update { 
            it.copy(
                currentBoard = newBoard,
                notes = Array(9) { Array(9) { mutableSetOf() } },
                selectedCell = null,
                conflicts = emptySet(),
                elapsedTimeSeconds = 0,
                moveHistory = emptyList(),
                currentMoveIndex = -1,
                isGameCompleted = false,
                hintsRemaining = when (it.difficulty) {
                    Difficulty.EASY -> 5
                    Difficulty.MEDIUM -> 4
                    Difficulty.HARD -> 3
                    Difficulty.EXPERT -> 2
                },
                numberCounts = countNumbers(newBoard)
            )
        }
        
        startTimer()
    }
    
    // ========== Timer ==========
    
    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                if (!_gameState.value.isPaused && !_gameState.value.isGameCompleted) {
                    _gameState.update { it.copy(elapsedTimeSeconds = it.elapsedTimeSeconds + 1) }
                }
            }
        }
    }
    
    // ========== Auto-save ==========
    
    private fun startAutoSave() {
        autoSaveJob?.cancel()
        autoSaveJob = viewModelScope.launch {
            while (true) {
                delay(30000) // Auto-save every 30 seconds
                saveGame()
            }
        }
    }
    
    fun saveGame() {
        viewModelScope.launch {
            val state = _gameState.value
            if (!state.isGameStarted) return@launch
            
            val gameEntity = GameEntity(
                id = state.savedGameId ?: 0,
                difficulty = state.difficulty,
                puzzleBoard = SerializationHelper.boardToString(state.puzzleBoard),
                currentBoard = SerializationHelper.boardToString(state.currentBoard),
                solutionBoard = SerializationHelper.boardToString(state.solutionBoard),
                notes = SerializationHelper.notesToString(state.notes),
                moveHistory = SerializationHelper.movesToString(state.moveHistory),
                elapsedTimeSeconds = state.elapsedTimeSeconds,
                hintsUsed = when (state.difficulty) {
                    Difficulty.EASY -> 5 - state.hintsRemaining
                    Difficulty.MEDIUM -> 4 - state.hintsRemaining
                    Difficulty.HARD -> 3 - state.hintsRemaining
                    Difficulty.EXPERT -> 2 - state.hintsRemaining
                },
                isCompleted = state.isGameCompleted
            )
            
            val gameId = repository.saveGame(gameEntity)
            if (state.savedGameId == null) {
                _gameState.update { it.copy(savedGameId = gameId) }
            }
        }
    }
    
    // ========== Validation and Completion ==========
    
    private fun updateConflicts() {
        val state = _gameState.value
        val conflicts = mutableSetOf<Pair<Int, Int>>()
        
        for (row in 0..8) {
            for (col in 0..8) {
                val value = state.currentBoard[row][col]
                if (value != 0) {
                    // Check if this value conflicts with the solution
                    if (value != state.solutionBoard[row][col]) {
                        conflicts.add(Pair(row, col))
                    }
                }
            }
        }
        
        _gameState.update { it.copy(conflicts = conflicts) }
    }
    
    private fun checkCompletion() {
        val state = _gameState.value
        var isComplete = true
        
        for (row in 0..8) {
            for (col in 0..8) {
                if (state.currentBoard[row][col] == 0 || 
                    state.currentBoard[row][col] != state.solutionBoard[row][col]) {
                    isComplete = false
                    break
                }
            }
            if (!isComplete) break
        }
        
        if (isComplete) {
            _gameState.update { it.copy(isGameCompleted = true) }
            timerJob?.cancel()
            autoSaveJob?.cancel()
            
            viewModelScope.launch {
                repository.updateStatisticsForCompletedGame(
                    state.difficulty,
                    state.elapsedTimeSeconds
                )
                saveGame()
                loadStatistics()
            }
        }
    }
    
    // ========== Statistics ==========
    
    private fun loadStatistics() {
        viewModelScope.launch {
            _statisticsState.update { it.copy(isLoading = true) }
            
            val easy = repository.getStatistics(Difficulty.EASY)
            val medium = repository.getStatistics(Difficulty.MEDIUM)
            val hard = repository.getStatistics(Difficulty.HARD)
            val expert = repository.getStatistics(Difficulty.EXPERT)
            
            _statisticsState.update {
                StatisticsState(
                    easyStats = easy?.let {
                        DifficultyStats(it.gamesPlayed, it.gamesCompleted, it.bestTimeSeconds, it.averageTimeSeconds)
                    },
                    mediumStats = medium?.let {
                        DifficultyStats(it.gamesPlayed, it.gamesCompleted, it.bestTimeSeconds, it.averageTimeSeconds)
                    },
                    hardStats = hard?.let {
                        DifficultyStats(it.gamesPlayed, it.gamesCompleted, it.bestTimeSeconds, it.averageTimeSeconds)
                    },
                    expertStats = expert?.let {
                        DifficultyStats(it.gamesPlayed, it.gamesCompleted, it.bestTimeSeconds, it.averageTimeSeconds)
                    },
                    isLoading = false
                )
            }
        }
    }
    
    // ========== Helper Functions ==========
    
    /**
     * Counts how many of each number (1-9) are currently on the board
     */
    private fun countNumbers(board: Array<IntArray>): Map<Int, Int> {
        val counts = mutableMapOf<Int, Int>()
        for (num in 1..9) {
            counts[num] = 0
        }
        
        for (row in 0..8) {
            for (col in 0..8) {
                val num = board[row][col]
                if (num in 1..9) {
                    counts[num] = counts[num]!! + 1
                }
            }
        }
        
        return counts
    }
    
    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        autoSaveJob?.cancel()
        saveGame()
    }
}

/**
 * Factory for creating SudokuViewModel with dependencies
 */
class SudokuViewModelFactory(
    private val repository: GameRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SudokuViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SudokuViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

