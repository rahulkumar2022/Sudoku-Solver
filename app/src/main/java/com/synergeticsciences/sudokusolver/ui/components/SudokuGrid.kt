package com.synergeticsciences.sudokusolver.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.synergeticsciences.sudokusolver.ui.theme.*

/**
 * Main Sudoku grid component
 */
@Composable
fun SudokuGrid(
    puzzleBoard: Array<IntArray>,
    currentBoard: Array<IntArray>,
    notes: Array<Array<out Set<Int>>>,
    selectedCell: Pair<Int, Int>?,
    conflicts: Set<Pair<Int, Int>>,
    onCellClick: (Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDarkTheme = isSystemInDarkTheme()
    
    BoxWithConstraints(
        modifier = modifier
            .aspectRatio(1f)
            .background(MaterialTheme.colorScheme.surface)
    ) {
        val gridSize = minOf(maxWidth, maxHeight)
        val cellSize = gridSize / 9
        
        Column(modifier = Modifier.size(gridSize)) {
            for (row in 0..8) {
                Row(modifier = Modifier.weight(1f)) {
                    for (col in 0..8) {
                        val isSelected = selectedCell == Pair(row, col)
                        val isInSameRow = selectedCell?.first == row
                        val isInSameCol = selectedCell?.second == col
                        val isInSameBox = selectedCell?.let {
                            (it.first / 3 == row / 3) && (it.second / 3 == col / 3)
                        } ?: false
                        val hasConflict = conflicts.contains(Pair(row, col))
                        val isFixed = puzzleBoard[row][col] != 0
                        val cellValue = currentBoard[row][col]
                        val cellNotes = notes[row][col]
                        
                        SudokuCell(
                            value = cellValue,
                            notes = cellNotes,
                            isSelected = isSelected,
                            isHighlighted = isInSameRow || isInSameCol || isInSameBox,
                            hasConflict = hasConflict,
                            isFixed = isFixed,
                            isDarkTheme = isDarkTheme,
                            onClick = { onCellClick(row, col) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
        
        // Draw grid lines
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cellSizePx = size.width / 9
            
            // Thin lines
            val thinLineColor = if (isDarkTheme) SudokuGridLine else SudokuGridLine
            for (i in 1..8) {
                if (i % 3 != 0) {
                    // Vertical lines
                    drawLine(
                        color = thinLineColor,
                        start = Offset(i * cellSizePx, 0f),
                        end = Offset(i * cellSizePx, size.height),
                        strokeWidth = 1.dp.toPx()
                    )
                    // Horizontal lines
                    drawLine(
                        color = thinLineColor,
                        start = Offset(0f, i * cellSizePx),
                        end = Offset(size.width, i * cellSizePx),
                        strokeWidth = 1.dp.toPx()
                    )
                }
            }
            
            // Thick lines (3x3 boxes)
            val thickLineColor = if (isDarkTheme) Color.White else SudokuGridLineThick
            for (i in 0..3) {
                // Vertical lines
                drawLine(
                    color = thickLineColor,
                    start = Offset(i * 3 * cellSizePx, 0f),
                    end = Offset(i * 3 * cellSizePx, size.height),
                    strokeWidth = 3.dp.toPx()
                )
                // Horizontal lines
                drawLine(
                    color = thickLineColor,
                    start = Offset(0f, i * 3 * cellSizePx),
                    end = Offset(size.width, i * 3 * cellSizePx),
                    strokeWidth = 3.dp.toPx()
                )
            }
        }
    }
}

/**
 * Individual Sudoku cell
 */
@Composable
fun SudokuCell(
    value: Int,
    notes: Set<Int>,
    isSelected: Boolean,
    isHighlighted: Boolean,
    hasConflict: Boolean,
    isFixed: Boolean,
    isDarkTheme: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = when {
        hasConflict -> if (isDarkTheme) SudokuCellConflictDark else SudokuCellConflict
        isSelected -> if (isDarkTheme) SudokuCellSelectedDark else SudokuCellSelected
        isHighlighted -> if (isDarkTheme) SudokuCellHighlightDark else SudokuCellHighlight
        else -> MaterialTheme.colorScheme.surface
    }
    
    val textColor = when {
        isFixed -> if (isDarkTheme) SudokuCellFixedDark else SudokuCellFixed
        else -> MaterialTheme.colorScheme.onSurface
    }
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (value != 0) {
            Text(
                text = value.toString(),
                fontSize = 24.sp,
                fontWeight = if (isFixed) FontWeight.Bold else FontWeight.Normal,
                color = textColor,
                textAlign = TextAlign.Center
            )
        } else if (notes.isNotEmpty()) {
            // Display notes in 3x3 grid
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(2.dp),
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                for (row in 0..2) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        for (col in 0..2) {
                            val num = row * 3 + col + 1
                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.Center
                            ) {
                                if (notes.contains(num)) {
                                    Text(
                                        text = num.toString(),
                                        fontSize = 10.sp,
                                        color = SudokuNotesText,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

