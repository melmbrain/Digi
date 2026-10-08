package digi.core

/**
 * Drawing buffer mimicking the original DigimonService.past (list of lit dots [row, col]).
 *
 * Coordinates are as in the original: rows 0..15, columns are "original columns". The screen (ActivityView.drawBack) draws at original column + 8, so
 * visible original columns are -8..23, and [LcdFrame] column = original column + 8 (original ActivityView:113).
 * Out-of-range dots stay in the buffer (e.g. when moving dots for the cleaning animation) and are clipped when making a frame.
 *
 * - [enter] = original enterArray(pm, …): clears the buffer and draws the sprite shifted by pm (original DigimonService:2260)
 * - [add] = original addArray(x, y, …): draws additionally at column +x, row +y (original DigimonService:2290)
 * - mirror = the original's "facing right" motion (certain motion values or 100): column = 15 - c + pm (original :2266, :2299)
 */
internal class Dots {
    // Packed as row*1024 + (col+512)
    private val pts = ArrayList<Int>()

    fun clear() {
        pts.clear()
    }

    /** Original enterArray(pm, sprite) */
    fun enter(pm: Int, sprite: Sprite, mirror: Boolean = false): Dots {
        pts.clear()
        return add(pm, 0, sprite, mirror)
    }

    /** Original addArray(x, y, sprite). mirror is the original's doingBattle && motion == 100 case */
    fun add(x: Int, y: Int, sprite: Sprite, mirror: Boolean = false): Dots {
        for (r in 0 until 16) {
            val row = sprite.rows[r]
            if (row == 0L) continue
            for (c in 0 until 32) {
                if ((row shr c) and 1L == 1L) put(r + y, if (mirror) 15 - c + x else c + x)
            }
        }
        return this
    }

    /** One dot (original coordinates) */
    fun put(row: Int, col: Int) {
        pts.add(row * 1024 + (col + 512))
    }

    /** Shift all dots left by 1 (original cleaning animation: past column values -1, DigimonService:1795) */
    fun shiftLeft() {
        for (i in pts.indices) pts[i] = pts[i] - 1
    }

    /** Erase dots with row ≤ [row] (original evolution2 curtain animation, DigimonService:2003) */
    fun removeRowsUpTo(row: Int) {
        pts.removeAll { rowOf(it) <= row }
    }

    fun copy(): Dots = Dots().also {
        it.pts.addAll(pts)
        it.fitAll = fitAll
        it.zones.putAll(zones)
    }

    /**
     * New (watch): if true, widens the frame so dots outside the original screen (columns 0..31) aren't clipped.
     * For paused screens like menus (e.g. the medicine icon in the feed menu is 9 cells and was clipped by 1 in the original).
     * Not used for scenes where leaving the screen is the animation, like walking or cleaning.
     */
    var fitAll = false

    /** Touch choices: choice → that image's dots (same format as pts) */
    private val zones = LinkedHashMap<Int, List<Int>>()

    /** Records the image drawn in [block] as choice [choice] (new, watch touch UI) */
    fun zone(choice: Int, block: Dots.() -> Unit): Dots {
        val from = pts.size
        block()
        if (pts.size > from) zones[choice] = pts.subList(from, pts.size).toList()
        return this
    }

    fun frame(): LcdFrame {
        var left = 0
        var right = LcdFrame.WIDTH - 1
        if (fitAll) {
            for (p in pts) {
                if (rowOf(p) !in 0..15) continue
                val c = colOf(p) + 8
                if (c < left) left = c
                if (c > right) right = c
            }
            // So it doesn't look clipped against the edge, add 1 cell of margin if the image touches the last column
            if (pts.any { colOf(it) + 8 == left }) left -= 1
            if (pts.any { colOf(it) + 8 == right }) right += 1
        }
        val width = (right - left + 1).coerceAtMost(64)
        // Index 0 = top margin row (row -1), 1..16 = screen, 17 = bottom margin row (row 16)
        fun bitsOf(points: List<Int>): LongArray {
            val out = LongArray(LcdFrame.HEIGHT + 2)
            for (p in points) {
                val r = rowOf(p)
                val c = colOf(p) + 8 - left
                if (r in -1..LcdFrame.HEIGHT && c in 0 until width) out[r + 1] = out[r + 1] or (1L shl c)
            }
            return out
        }
        val all = bitsOf(pts)
        // If the top and bottom rows are fully lit (like a lights-off screen), also light the top/bottom margin rows
        // (otherwise a bright screen looks like it has a dark border)
        val full = if (width == 64) -1L else (1L shl width) - 1
        if (all[1] == full && all[LcdFrame.HEIGHT] == full) {
            all[0] = full
            all[LcdFrame.HEIGHT + 1] = full
        }
        val z = zones.map { (choice, points) -> TouchZone(choice, fillShape(bitsOf(points))) }
        return LcdFrame(all.copyOfRange(1, LcdFrame.HEIGHT + 1), width, z, above = all[0], below = all[LcdFrame.HEIGHT + 1])
    }

    /**
     * Image-shaped area: on each row, from the image's leftmost dot to its rightmost dot.
     * Images with unclosed outlines (e.g. the medicine bubble touching the top row with no top edge) also get their inside filled,
     * while rows without the image and cells outside it are excluded.
     */
    private fun fillShape(mask: LongArray): LongArray = LongArray(mask.size) { r ->
        val row = mask[r]
        if (row == 0L) return@LongArray 0L
        val first = row.countTrailingZeroBits()
        val last = 63 - row.countLeadingZeroBits()
        if (last == 63) -1L shl first else ((1L shl (last + 1)) - 1) and (-1L shl first)
    }

    private fun rowOf(p: Int): Int = p.floorDiv(1024)
    private fun colOf(p: Int): Int = p.mod(1024) - 512
}

/** LcdFrame ↔ ASCII ('#' on, '.' off). For test failure messages and debugging */
fun LcdFrame.toAscii(): String = buildString {
    for (r in 0 until LcdFrame.HEIGHT) {
        for (c in 0 until width) append(if (isOn(r, c)) '#' else '.')
        if (r < LcdFrame.HEIGHT - 1) append('\n')
    }
}

/** Inverse of [toAscii]. 16 lines, 32 chars per line */
fun lcdFrameOfAscii(text: String): LcdFrame {
    val lines = text.trim().lines().map { it.trim() }
    require(lines.size == LcdFrame.HEIGHT) { "Must be 16 lines: ${lines.size}" }
    return LcdFrame(LongArray(16) { r ->
        val line = lines[r]
        require(line.length == LcdFrame.WIDTH) { "Must be 32 cells: '$line'" }
        var bits = 0L
        for (c in 0 until 32) if (line[c] == '#') bits = bits or (1L shl c)
        bits
    })
}
