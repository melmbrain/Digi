package digi.wear

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import digi.core.DotFont

/** Draws text in the pixel font. [dot] = size of one cell */
@Composable
fun DotText(text: String, color: Color, dot: Dp = 2.dp, modifier: Modifier = Modifier) {
    val cols = DotFont.widthOf(text)
    Canvas(modifier.size(width = dot * cols, height = dot * DotFont.H)) {
        val cell = size.height / DotFont.H
        text.forEachIndexed { i, ch ->
            val g = DotFont.glyph(ch)
            val x0 = i * (DotFont.W + 1)
            for (r in 0 until DotFont.H) for (c in 0 until DotFont.W) {
                if (g[r][c] == '#') {
                    drawRect(color, Offset((x0 + c) * cell, r * cell), Size(cell, cell))
                }
            }
        }
    }
}
