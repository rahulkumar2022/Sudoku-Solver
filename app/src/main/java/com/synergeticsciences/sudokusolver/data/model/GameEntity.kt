package com.synergeticsciences.sudokusolver.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.synergeticsciences.sudokusolver.domain.Difficulty
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Room entity for saved games
 */
@Entity(tableName = "games")
@TypeConverters(Converters::class)
data class GameEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val difficulty: Difficulty,
    val puzzleBoard: String, // Serialized as string: "530070000600195000098000060..."
    val currentBoard: String,
    val solutionBoard: String,
    val notes: String, // Serialized notes data
    val moveHistory: String, // Serialized move history
    val elapsedTimeSeconds: Long,
    val hintsUsed: Int,
    val isCompleted: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

/**
 * Statistics entity for tracking best times per difficulty
 */
@Entity(tableName = "statistics")
data class StatisticsEntity(
    @PrimaryKey
    val difficulty: Difficulty,
    val gamesPlayed: Int = 0,
    val gamesCompleted: Int = 0,
    val bestTimeSeconds: Long? = null,
    val totalTimeSeconds: Long = 0,
    val averageTimeSeconds: Long = 0
)

/**
 * Type converters for Room
 */
class Converters {
    @TypeConverter
    fun fromDifficulty(value: Difficulty): String {
        return value.name
    }
    
    @TypeConverter
    fun toDifficulty(value: String): Difficulty {
        return Difficulty.valueOf(value)
    }
}

/**
 * Data class representing a move in the game
 */
data class Move(
    val row: Int,
    val col: Int,
    val oldValue: Int,
    val newValue: Int,
    val oldNotes: Set<Int>,
    val newNotes: Set<Int>,
    val timestamp: Long = System.currentTimeMillis()
)

/**
 * Helper functions for serialization
 */
object SerializationHelper {
    fun boardToString(board: Array<IntArray>): String {
        return board.joinToString("") { row ->
            row.joinToString("")
        }
    }
    
    fun stringToBoard(str: String): Array<IntArray> {
        val board = Array(9) { IntArray(9) }
        var idx = 0
        for (r in 0..8) {
            for (c in 0..8) {
                board[r][c] = str[idx++].toString().toIntOrNull() ?: 0
            }
        }
        return board
    }
    
    fun notesToString(notes: Array<Array<MutableSet<Int>>>): String {
        // Format: "r,c:1,2,3;r,c:4,5,6;..."
        val builder = StringBuilder()
        for (r in 0..8) {
            for (c in 0..8) {
                if (notes[r][c].isNotEmpty()) {
                    if (builder.isNotEmpty()) builder.append(";")
                    builder.append("$r,$c:")
                    builder.append(notes[r][c].sorted().joinToString(","))
                }
            }
        }
        return builder.toString()
    }
    
    fun stringToNotes(str: String): Array<Array<MutableSet<Int>>> {
        val notes = Array(9) { Array(9) { mutableSetOf<Int>() } }
        if (str.isEmpty()) return notes
        
        str.split(";").forEach { cell ->
            if (cell.isEmpty()) return@forEach
            val parts = cell.split(":")
            if (parts.size != 2) return@forEach
            
            val coords = parts[0].split(",")
            if (coords.size != 2) return@forEach
            
            val r = coords[0].toIntOrNull() ?: return@forEach
            val c = coords[1].toIntOrNull() ?: return@forEach
            
            if (r in 0..8 && c in 0..8) {
                parts[1].split(",").forEach { num ->
                    num.toIntOrNull()?.let { notes[r][c].add(it) }
                }
            }
        }
        return notes
    }
    
    fun movesToString(moves: List<Move>): String {
        // Format: "r,c,old,new,oldNotes,newNotes;..."
        return moves.joinToString(";") { move ->
            "${move.row},${move.col},${move.oldValue},${move.newValue}," +
                    "${move.oldNotes.sorted().joinToString(",")}_" +
                    "${move.newNotes.sorted().joinToString(",")}"
        }
    }
    
    fun stringToMoves(str: String): List<Move> {
        if (str.isEmpty()) return emptyList()
        
        return str.split(";").mapNotNull { moveStr ->
            if (moveStr.isEmpty()) return@mapNotNull null
            val parts = moveStr.split(",")
            if (parts.size < 4) return@mapNotNull null
            
            val row = parts[0].toIntOrNull() ?: return@mapNotNull null
            val col = parts[1].toIntOrNull() ?: return@mapNotNull null
            val oldValue = parts[2].toIntOrNull() ?: return@mapNotNull null
            val newValue = parts[3].toIntOrNull() ?: return@mapNotNull null
            
            val notesParts = if (parts.size > 4) parts[4].split("_") else listOf("", "")
            val oldNotes = if (notesParts[0].isNotEmpty()) {
                notesParts[0].split(",").mapNotNull { it.toIntOrNull() }.toSet()
            } else emptySet()
            val newNotes = if (notesParts.size > 1 && notesParts[1].isNotEmpty()) {
                notesParts[1].split(",").mapNotNull { it.toIntOrNull() }.toSet()
            } else emptySet()
            
            Move(row, col, oldValue, newValue, oldNotes, newNotes)
        }
    }
}

