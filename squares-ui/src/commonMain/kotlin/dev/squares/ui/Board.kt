package dev.squares.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color as UiColor
import dev.squares.model.Color
import dev.squares.model.Position
import dev.squares.model.Square

/** Static board for now: squares + placeholder discs for pieces. Drag, annotations and real pieces come next. */
@Composable
public fun Board(
    position: Position,
    modifier: Modifier = Modifier,
    flipped: Boolean = false,
) {
    Canvas(modifier.fillMaxWidth().aspectRatio(1f)) {
        val cell = size.width / 8f
        for (rank in 0..7) for (file in 0..7) {
            val col = if (flipped) 7 - file else file
            val row = if (flipped) rank else 7 - rank
            val dark = (file + rank) % 2 == 0
            drawRect(
                color = if (dark) UiColor(0xFF769656) else UiColor(0xFFEEEED2),
                topLeft = Offset(col * cell, row * cell),
                size = Size(cell, cell),
            )
            val piece = position[Square(file, rank)] ?: continue
            drawCircle(
                color = if (piece.color == Color.White) UiColor.White else UiColor(0xFF222222),
                radius = cell * 0.36f,
                center = Offset(col * cell + cell / 2, row * cell + cell / 2),
            )
        }
    }
}
