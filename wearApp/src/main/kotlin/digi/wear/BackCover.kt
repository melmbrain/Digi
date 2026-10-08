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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import digi.core.Cue
import kotlin.math.abs

/**
 * Homage to the classic Pendulum "speed up C" trick: open the back, pencil across the contact.
 *
 * Back plate (octagonal case, 4 corner screws + the battery door screw) → tap each screw out →
 * the board (capacitor, red wire, spring plates, two gold pads at the bottom) →
 * rub the gap between the gold pads (drag) until it is covered in graphite → shorted, speed hack on.
 * Rubbing a shorted gap again cleans it off and turns the hack off.
 * The case starts closed every time the settings open, just like the real thing.
 */
@Composable
fun BackCover(shorted: Boolean, haptics: Haptics, onShorted: (Boolean) -> Unit) {
    var screws by remember { mutableIntStateOf((1 shl SCREWS.size) - 1) }
    // Graphite across the gap, one bit per gap cell
    var graphite by remember { mutableStateOf(if (shorted) FULL else 0L) }
    var isShorted by remember { mutableStateOf(shorted) }
    // Rubbing on right after the gap flips (shorted/cleaned) shouldn't flip it straight back: wait a moment
    var flippedAt by remember { mutableStateOf(0L) }
    val open = screws == 0

    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        DotText(
            when {
                !open -> "BACK COVER"
                isShorted -> "C SHORTED!"
                else -> "PENCIL THE GAP"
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
                                if (screws and (1 shl i) != 0 && abs(cx - sx) <= 3 && abs(cy - sy) <= 3) {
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
                                    flippedAt = System.currentTimeMillis()
                                    haptics.play(listOf(Cue.EVOLUTION))
                                    onShorted(now)
                                }
                            },
                        ) { change, _ ->
                            if (System.currentTimeMillis() - flippedAt < SWITCH_DELAY_MS) return@detectDragGestures
                            val cx = (change.position.x / (size.width / COLS)).toInt() - GAP_X
                            val cy = (change.position.y / (size.height / ROWS)).toInt() - GAP_Y
                            for (dy in -1..1) for (dx in -1..1) {
                                val x = cx + dx
                                val y = cy + dy
                                if (x in 0 until GAP_W && y in 0 until GAP_H) {
                                    val bit = 1L shl (y * GAP_W + x)
                                    graphite = if (erasing) graphite and bit.inv() else graphite or bit
                                }
                            }
                            change.consume()
                        }
                    }
                },
        ) {
            val c = size.width / COLS
            val px = Array(ROWS) { arrayOfNulls<Color>(COLS) }
            if (!open) paintBackPlate(px, screws) else paintBoard(px, graphite)
            for (y in 0 until ROWS) for (x in 0 until COLS) {
                px[y][x]?.let { drawRect(it, Offset(x * c, y * c), Size(c, c)) }
            }
        }
    }
}

// ── Pixel art ─────────────────────────────────────────────

private typealias Pixels = Array<Array<Color?>>

private fun Pixels.set(x: Int, y: Int, color: Color) {
    if (y in indices && x in this[y].indices) this[y][x] = color
}

private fun Pixels.rect(x0: Int, y0: Int, x1: Int, y1: Int, color: Color) {
    for (y in y0..y1) for (x in x0..x1) set(x, y, color)
}

/** Octagonal case like the Pendulum: corners cut at 45° */
private fun inCase(x: Int, y: Int): Boolean =
    x in 0 until COLS && y in 0 until ROWS &&
        x + y >= CHAMFER && (COLS - 1 - x) + y >= CHAMFER &&
        x + (ROWS - 1 - y) >= CHAMFER && (COLS - 1 - x) + (ROWS - 1 - y) >= CHAMFER

private fun Pixels.caseShape(fill: Color, edge: Color) {
    for (y in 0 until ROWS) for (x in 0 until COLS) {
        if (!inCase(x, y)) continue
        val border = !inCase(x - 1, y) || !inCase(x + 1, y) || !inCase(x, y - 1) || !inCase(x, y + 1)
        set(x, y, if (border) edge else fill)
    }
}

/** Phillips screw head (5×5, round) or the empty hole once it's out */
private fun Pixels.screw(cx: Int, cy: Int, present: Boolean) {
    if (!present) {
        rect(cx - 1, cy, cx + 1, cy, Hole)
        rect(cx, cy - 1, cx, cy + 1, Hole)
        return
    }
    for (dy in -2..2) for (dx in -2..2) {
        if (abs(dx) == 2 && abs(dy) == 2) continue
        val ring = abs(dx) == 2 || abs(dy) == 2
        val cross = (dx == 0 && abs(dy) <= 1) || (dy == 0 && abs(dx) <= 1)
        set(cx + dx, cy + dy, if (ring) ScrewEdge else if (cross) Slot else Screw)
    }
}

private fun paintBackPlate(px: Pixels, screws: Int) {
    px.caseShape(Plastic, PlasticEdge)
    // Battery door: outline, printed lines (the © BANDAI / caution text), divider, then its screw
    px.rect(13, 3, 27, 22, PlasticLight)
    for (x in 13..27) { px.set(x, 3, PlasticEdge); px.set(x, 22, PlasticEdge); px.set(x, 16, PlasticEdge) }
    for (y in 3..22) { px.set(13, y, PlasticEdge); px.set(27, y, PlasticEdge) }
    for (row in listOf(5, 7, 9)) for (x in 15..25) if ((x + row) % 3 != 0) px.set(x, row, Print)
    for (x in 15..22) if (x % 2 == 0) px.set(x, 13, Print) // serial number
    SCREWS.forEachIndexed { i, (sx, sy) -> px.screw(sx, sy, screws and (1 shl i) != 0) }
}

private fun paintBoard(px: Pixels, graphite: Long) {
    px.caseShape(Board, PlasticEdge)
    // Traces
    for (x in 10..33) px.set(x, 15, Trace)
    for (y in 3..15) px.set(24, y, Trace)
    for (y in 15..21) px.set(33, y, Trace)
    for (x in 5..11) px.set(x, 17, Trace)
    for (y in 17..22) px.set(11, y, Trace)
    // Electrolytic capacitor (black can, silver top, stripe)
    px.rect(6, 4, 9, 13, CapBody)
    px.rect(6, 4, 9, 4, Silver)
    for (y in 5..13) px.set(9, y, CapStripe)
    // Resistors (tan bodies with colour bands)
    for (ry in listOf(5, 11)) {
        px.rect(3, ry, 4, ry + 3, ResistorBody)
        px.rect(3, ry + 1, 4, ry + 1, BandRed)
        px.rect(3, ry + 2, 4, ry + 2, BandBlack)
    }
    // Red wire looping over the top
    for ((x, y) in listOf(14 to 6, 15 to 5, 16 to 4, 17 to 4, 18 to 4, 19 to 5, 20 to 6, 20 to 7)) px.set(x, y, Wire)
    // Spring plate with its arm down to the round pad
    px.rect(14, 8, 20, 11, Silver)
    px.set(15, 9, SilverDark); px.set(19, 9, SilverDark)
    for (y in 12..17) { px.set(19, y, Silver); px.set(20, y, SilverDark) }
    // Metal bracket on the right
    px.rect(27, 4, 31, 5, Silver)
    px.rect(30, 6, 31, 16, Silver)
    // Board screws
    px.set(25, 3, Silver); px.set(34, 20, Silver); px.set(4, 20, Silver)
    // Gold pads: square on the left, round on the right — the gap between them is where the pencil goes
    px.rect(13, 19, 16, 22, Gold)
    px.set(14, 20, GoldDark); px.set(15, 21, GoldDark)
    for (y in 18..23) for (x in 19..24) {
        val dx = x - 21.5f
        val dy = y - 20.5f
        if (dx * dx + dy * dy <= 7.5f) px.set(x, y, if (dx * dx + dy * dy <= 1.5f) GoldDark else Gold)
    }
    for (y in 0 until GAP_H) for (x in 0 until GAP_W) {
        if (graphite and (1L shl (y * GAP_W + x)) != 0L) px.set(GAP_X + x, GAP_Y + y, Lead)
    }
}

private fun coverage(bits: Long): Float = java.lang.Long.bitCount(bits).toFloat() / (GAP_W * GAP_H)

private const val SWITCH_DELAY_MS = 1_500L
private const val COLS = 40
private const val ROWS = 26
private const val CHAMFER = 5
private val CELL_DP = 3.dp

/** Pencil area: across the gap between the two gold pads (overlapping their edges) */
private const val GAP_X = 16
private const val GAP_Y = 19
private const val GAP_W = 5
private const val GAP_H = 4
private val FULL = (1L shl (GAP_W * GAP_H)) - 1

/** 4 case screws in the corners + the battery door screw */
private val SCREWS = listOf(5 to 5, 34 to 5, 5 to 20, 34 to 20, 20 to 19)

private val Fg = Color(0xFFC6E3A0)
private val Dim = Color(0xFF6E7F62)
private val Plastic = Color(0xFF6F9A5E)
private val PlasticLight = Color(0xFF7FAC6C)
private val PlasticEdge = Color(0xFF2F4A28)
private val Print = Color(0xFF557A49)
private val Screw = Color(0xFFB4BEA6)
private val ScrewEdge = Color(0xFF59654F)
private val Slot = Color(0xFF2E3529)
private val Hole = Color(0xFF14190F)
private val Board = Color(0xFF238A43)
private val Trace = Color(0xFF55B86C)
private val CapBody = Color(0xFF16191B)
private val CapStripe = Color(0xFF5B6168)
private val ResistorBody = Color(0xFFC9A46A)
private val BandRed = Color(0xFFB8402F)
private val BandBlack = Color(0xFF2A2A2A)
private val Wire = Color(0xFFD8343A)
private val Silver = Color(0xFFBFC6CC)
private val SilverDark = Color(0xFF7F878E)
private val Gold = Color(0xFFD9B45A)
private val GoldDark = Color(0xFF9C7A2E)
private val Lead = Color(0xFF55595F)
