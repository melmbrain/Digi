package digi.wear

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import digi.core.Cue

/**
 * Homage to the classic Pendulum "speed up C" trick: open the back, pencil over the C contact.
 *
 * Closed cover with 4 screws → tap each screw to remove it → the board shows the A/B/C contacts →
 * rub the C pad (drag) until it is covered in graphite → C is shorted and the speed hack turns on.
 * Rubbing a shorted pad again erases it and turns the hack off.
 * The cover starts closed every time the settings open, just like the real thing.
 */
@Composable
fun BackCover(shorted: Boolean, haptics: Haptics, onShorted: (Boolean) -> Unit) {
    var screws by remember { mutableIntStateOf(0b1111) }
    // Graphite on the C pad, one bit per pad cell
    var graphite by remember { mutableStateOf(if (shorted) FULL else 0L) }
    var isShorted by remember { mutableStateOf(shorted) }
    // Rubbing on right after the pad flips (shorted/cleaned) shouldn't flip it straight back: wait a moment
    var shortedAt by remember { mutableStateOf(0L) }
    val open = screws == 0

    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        DotText(
            when {
                !open -> "BACK COVER"
                isShorted -> "C SHORTED!"
                else -> "RUB C PAD"
            },
            if (isShorted) Fg else Dim,
            dot = 1.5.dp,
        )
        Canvas(
            Modifier
                .size(width = CELL_DP * COLS, height = CELL_DP * ROWS)
                .pointerInput(open) {
                    if (!open) {
                        detectTapGestures { pos ->
                            val cx = (pos.x / (size.width / COLS)).toInt()
                            val cy = (pos.y / (size.height / ROWS)).toInt()
                            SCREWS.forEachIndexed { i, (sx, sy) ->
                                if (screws and (1 shl i) != 0 && cx in sx - 2..sx + 2 && cy in sy - 2..sy + 2) {
                                    screws = screws and (1 shl i).inv()
                                    haptics.play(listOf(Cue.BUTTON))
                                }
                            }
                        }
                    }
                }
                .pointerInput(open, isShorted) {
                    if (open) {
                        val erasing = isShorted
                        detectDragGestures(
                            onDragEnd = {
                                val now = if (erasing) coverage(graphite) >= 0.3f else coverage(graphite) >= 0.7f
                                if (now != isShorted) {
                                    isShorted = now
                                    graphite = if (now) FULL else 0L
                                    shortedAt = System.currentTimeMillis()
                                    haptics.play(listOf(Cue.EVOLUTION))
                                    onShorted(now)
                                }
                            },
                        ) { change, _ ->
                            if (System.currentTimeMillis() - shortedAt < SWITCH_DELAY_MS) return@detectDragGestures
                            val cx = (change.position.x / (size.width / COLS)).toInt() - PAD_X
                            val cy = (change.position.y / (size.height / ROWS)).toInt() - PAD_Y
                            for (dy in -1..1) for (dx in -1..1) {
                                val x = cx + dx
                                val y = cy + dy
                                if (x in 0 until PAD_W && y in 0 until PAD_H) {
                                    val bit = 1L shl (y * PAD_W + x)
                                    graphite = if (erasing) graphite and bit.inv() else graphite or bit
                                }
                            }
                            change.consume()
                        }
                    }
                },
        ) {
            val c = size.width / COLS
            fun cell(x: Int, y: Int, color: Color) = drawRect(color, Offset(x * c, y * c), Size(c, c))
            if (!open) drawCover(::cell, screws) else drawBoard(::cell, graphite)
        }
    }
}

private fun DrawScope.drawCover(cell: (Int, Int, Color) -> Unit, screws: Int) {
    outlineBox(cell, Casing, Fg)
    // Battery door seam in the middle
    for (x in 9..20) { cell(x, 6, Dim); cell(x, 13, Dim) }
    for (y in 6..13) { cell(9, y, Dim); cell(20, y, Dim) }
    SCREWS.forEachIndexed { i, (sx, sy) ->
        if (screws and (1 shl i) != 0) {
            // Round 5×5 head with a diagonal flat-head slot
            for (dy in -2..2) for (dx in -2..2) {
                if (kotlin.math.abs(dx) == 2 && kotlin.math.abs(dy) == 2) continue
                val edge = kotlin.math.abs(dx) == 2 || kotlin.math.abs(dy) == 2
                cell(sx + dx, sy + dy, if (dx == -dy && !edge) Slot else if (edge) ScrewEdge else Screw)
            }
        } else {
            for (dy in -1..1) for (dx in -1..1) if (dx == 0 || dy == 0) cell(sx + dx, sy + dy, Hole)
        }
    }
}

private fun DrawScope.drawBoard(cell: (Int, Int, Color) -> Unit, graphite: Long) {
    outlineBox(cell, Board, Fg)
    // Traces
    for (x in 3..26) cell(x, 15, Trace)
    for (x in listOf(5, 14, 23)) for (y in 12..15) cell(x, y, Trace)
    // Silkscreen letters above the pads
    for ((i, px) in listOf(2, 11, PAD_X).withIndex()) {
        val g = LETTERS[i]
        for (y in g.indices) for (x in 0 until 3) if (g[y][x] == '#') cell(px + 2 + x, 1 + y, Fg)
    }
    // A, B pads and the C pad (interleaved comb contacts)
    for ((i, px) in listOf(2, 11, PAD_X).withIndex()) {
        for (y in 0 until PAD_H) for (x in 0 until PAD_W) {
            val comb = if (y % 2 == 0) x != PAD_W - 1 else x != 0
            val inC = i == 2
            val lead = inC && graphite and (1L shl (y * PAD_W + x)) != 0L
            cell(px + x, PAD_Y + y, if (lead) Lead else if (comb) Pad else Board)
        }
    }
}

private fun outlineBox(cell: (Int, Int, Color) -> Unit, fill: Color, edge: Color) {
    for (y in 0 until ROWS) for (x in 0 until COLS) {
        // Stepped corners
        val corner = (x == 0 || x == COLS - 1) && (y == 0 || y == ROWS - 1)
        if (corner) continue
        val border = x == 0 || y == 0 || x == COLS - 1 || y == ROWS - 1 ||
            ((x == 1 || x == COLS - 2) && (y == 1 || y == ROWS - 2))
        cell(x, y, if (border) edge else fill)
    }
}

private fun coverage(bits: Long): Float = java.lang.Long.bitCount(bits).toFloat() / (PAD_W * PAD_H)

private const val SWITCH_DELAY_MS = 1_500L
private const val COLS = 30
private const val ROWS = 20
private val CELL_DP = 4.dp
private const val PAD_X = 20
private const val PAD_Y = 6
private const val PAD_W = 7
private const val PAD_H = 5
private val FULL = (1L shl (PAD_W * PAD_H)) - 1
private val LETTERS = listOf(
    listOf(".#.", "#.#", "###", "#.#", "#.#"),
    listOf("##.", "#.#", "##.", "#.#", "##."),
    listOf(".##", "#..", "#..", "#..", ".##"),
)
private val SCREWS = listOf(4 to 4, 25 to 4, 4 to 15, 25 to 15)

private val Fg = Color(0xFFC6E3A0)
private val Dim = Color(0xFF6E7F62)
private val Casing = Color(0xFF2A3326)
private val Screw = Color(0xFFB4BEA6)
private val ScrewEdge = Color(0xFF7C8770)
private val Slot = Color(0xFF3A4434)
private val Hole = Color(0xFF0E120C)
private val Board = Color(0xFF1C3A22)
private val Trace = Color(0xFF3F7A45)
private val Pad = Color(0xFFD9B45A)
private val Lead = Color(0xFF5A5F66)
