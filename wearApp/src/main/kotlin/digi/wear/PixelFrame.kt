package digi.wear

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.sqrt

/**
 * Pixel-art pill/circle background drawn on a grid of [cell]-sized squares, so buttons match the dot font.
 * The ends are stepped half-circles (a square box becomes a pixel circle). [outline] draws a one-cell edge.
 */
fun Modifier.pixelPill(fill: Color, outline: Color? = null, cell: Dp = 2.dp): Modifier = drawBehind {
    val c = cell.toPx()
    val cols = floor(size.width / c).toInt()
    val rows = floor(size.height / c).toInt()
    if (cols <= 0 || rows <= 0) return@drawBehind
    val ox = (size.width - cols * c) / 2
    val oy = (size.height - rows * c) / 2
    // Ends: half-circles of radius rows/2 (cells). For each row, how many cells are cut from each side
    val r = rows / 2f
    val inset = IntArray(rows) { y ->
        val dy = y + 0.5f - r
        val half = sqrt((r * r - dy * dy).coerceAtLeast(0f))
        ceil(r - half - 0.35f).toInt().coerceIn(0, cols / 2)
    }
    fun inside(x: Int, y: Int) = y in 0 until rows && x >= inset[y] && x < cols - inset[y]
    for (y in 0 until rows) for (x in inset[y] until cols - inset[y]) {
        val edge = outline != null &&
            (!inside(x - 1, y) || !inside(x + 1, y) || !inside(x, y - 1) || !inside(x, y + 1))
        drawRect(if (edge) outline!! else fill, Offset(ox + x * c, oy + y * c), Size(c, c))
    }
}
