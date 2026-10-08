package digi.core

/**
 * Art for the watch face (new). WFF watch faces can't run code, so the app (or a build tool)
 * pre-renders the Digimon walking motion as an animated GIF. Common Kotlin so the same code can regenerate it on the watch.
 */
object FaceArt {

    /** One frame + display duration */
    data class Frame(val lcd: LcdFrame, val durationMs: Int)

    /**
     * One loop of the default-screen walk (original stage_1 motion script, 500ms interval). Consecutive identical images are merged.
     * States like poop/sickness/sleep are not included (complications show state; regenerate only when the species changes).
     */
    fun idleLoop(data: GameData, number: Int): List<Frame> {
        val species = data.species(number)
        val pet = Pet(number = number, stage = species.stage, life = 1)
        val scenes = Scenes(data)
        val steps = if (species.stage == 0) 2 else Motion.script(species.type).size
        val raw = (0 until steps).map { i -> scenes.idle(pet, i * Motion.DELAY_MS).frame() }
        return merge(raw.map { Frame(it, Motion.DELAY_MS.toInt()) })
    }

    /**
     * What the watch face shows (new). The face is re-pushed when this changes, so it follows bedtime and the light switch.
     * Sickness, poop etc. are left to the status complication.
     */
    enum class Look {
        /** Walking around (default screen) */
        AWAKE,
        /** Asleep with the light on: sleeping pose + Zz */
        SLEEP,
        /** Asleep with the light off: the dark "sleeping" screen */
        SLEEP_DARK,
        /** Awake but the light is off: the dark "light off" screen */
        DARK;

        companion object {
            fun of(pet: Pet): Look = when {
                !pet.lightOn && pet.asleep -> SLEEP_DARK
                !pet.lightOn -> DARK
                pet.asleep -> SLEEP
                else -> AWAKE
            }
        }
    }

    /** One loop of the default screen for [look] (same drawing as the app's home screen) */
    fun loop(data: GameData, number: Int, look: Look): List<Frame> {
        if (look == Look.AWAKE) return idleLoop(data, number)
        val species = data.species(number)
        val pet = Pet(number = number, stage = species.stage, life = 1).apply {
            asleep = look == Look.SLEEP || look == Look.SLEEP_DARK
            lightOn = look == Look.SLEEP
        }
        val scenes = Scenes(data)
        // Sleep screens change every 2 s (two images); the light-off screen is still
        val length = if (look == Look.DARK) Motion.DELAY_MS else SLEEP_LOOP_MS
        val raw = (0 until (length / Motion.DELAY_MS).toInt()).map { i -> scenes.idle(pet, i * Motion.DELAY_MS).frame() }
        return merge(raw.map { Frame(it, Motion.DELAY_MS.toInt()) })
    }

    private const val SLEEP_LOOP_MS = 4_000L

    /** Merge consecutive identical images (delays summed). If first and last match, leave them, since they join when the GIF loops */
    internal fun merge(frames: List<Frame>): List<Frame> {
        val out = ArrayList<Frame>()
        for (f in frames) {
            val last = out.lastOrNull()
            if (last != null && last.lcd == f.lcd) out[out.size - 1] = last.copy(durationMs = last.durationMs + f.durationMs)
            else out += f
        }
        return out
    }
}

/**
 * GIF encoder for the dot LCD (4 colors, 2-bit). Implemented directly, without external libraries, so it runs on the watch too.
 *
 * Size reduction:
 * - The unlit dot grid (LCD background) never moves, so it's laid as a static image ([background]) on the watch face,
 *   and the GIF draws **only lit dots on a transparent background** (only changing info → much smaller)
 * - The original 32×18 cells (including top/bottom margin rows) are scaled by integer [cell] → no blurring
 * - 4-color palette so the LZW min code size is 2 bits; each frame is fully cleared and redrawn (disposal 2) to simplify transparency
 */
object LcdGif {
    /** Palette (RGB) */
    data class Palette(val panel: Int, val dotOff: Int, val dotOn: Int)

    val DEFAULT = Palette(0x151A13, 0x232A20, 0xC6E3A0)

    private const val CLEAR = 0 // transparent
    private const val PANEL = 1
    private const val OFF = 2
    private const val ON = 3

    fun width(cols: Int, cell: Int) = cols * cell
    fun height(cell: Int) = (LcdFrame.HEIGHT + 2) * cell

    /** GIF animating only the lit dots (transparent background) */
    fun encode(frames: List<FaceArt.Frame>, cell: Int, gap: Int = 1, palette: Palette = DEFAULT): ByteArray {
        require(frames.isNotEmpty() && cell > gap)
        val cols = frames.maxOf { it.lcd.width }
        val w = width(cols, cell)
        val h = height(cell)
        val out = ByteSink()
        header(out, w, h, palette)
        // Loop forever (NETSCAPE2.0)
        out.byte(0x21); out.byte(0xFF); out.byte(11); out.ascii("NETSCAPE2.0")
        out.byte(3); out.byte(1); out.u16(0); out.byte(0)
        for (f in frames) {
            // Graphic control: disposal 2 (clear to transparent before next frame), transparent color used, delay in 1/100 s
            out.byte(0x21); out.byte(0xF9); out.byte(4)
            out.byte(0b0000_1001); out.u16((f.durationMs + 5) / 10); out.byte(CLEAR); out.byte(0)
            val px = raster(cols, cell, gap) { r, c -> if (f.lcd.isOn(r - 1, c - (cols - f.lcd.width) / 2)) ON else CLEAR }
            image(out, w, h, px)
        }
        out.byte(0x3B)
        return out.toByteArray()
    }

    /** Static LCD background (panel + unlit dot grid). A single still GIF */
    fun background(cols: Int, cell: Int, gap: Int = 1, palette: Palette = DEFAULT): ByteArray {
        val w = width(cols, cell)
        val h = height(cell)
        val out = ByteSink()
        header(out, w, h, palette)
        image(out, w, h, raster(cols, cell, gap, fill = PANEL) { _, _ -> OFF })
        out.byte(0x3B)
        return out.toByteArray()
    }

    private fun header(out: ByteSink, w: Int, h: Int, palette: Palette) {
        out.ascii("GIF89a")
        out.u16(w); out.u16(h)
        out.byte(0b1000_0001) // global palette, 4 colors
        out.byte(CLEAR); out.byte(0)
        for (rgb in listOf(0x000000, palette.panel, palette.dotOff, palette.dotOn)) {
            out.byte(rgb shr 16 and 0xFF); out.byte(rgb shr 8 and 0xFF); out.byte(rgb and 0xFF)
        }
    }

    private fun image(out: ByteSink, w: Int, h: Int, px: ByteArray) {
        out.byte(0x2C); out.u16(0); out.u16(0); out.u16(w); out.u16(h); out.byte(0)
        lzw(out, px, minCodeSize = 2)
    }

    /** Paints each cell with [color](row, col). Row 0 = top margin row. Gaps between cells and empty cells use [fill] */
    private inline fun raster(cols: Int, cell: Int, gap: Int, fill: Int = CLEAR, color: (Int, Int) -> Int): ByteArray {
        val w = cols * cell
        val rows = LcdFrame.HEIGHT + 2
        val img = ByteArray(w * rows * cell) { fill.toByte() }
        for (r in 0 until rows) for (c in 0 until cols) {
            val v = color(r, c).toByte()
            if (v.toInt() == CLEAR) continue
            val px = c * cell
            val py = r * cell
            for (dy in 0 until cell - gap) for (dx in 0 until cell - gap) img[(py + dy) * w + px + dx] = v
        }
        return img
    }

    /** GIF LZW (variable code length, reset at 4095) */
    private fun lzw(out: ByteSink, px: ByteArray, minCodeSize: Int) {
        out.byte(minCodeSize)
        val clear = 1 shl minCodeSize
        val eoi = clear + 1
        val sub = SubBlocks(out)
        var codeSize = minCodeSize + 1
        var next = eoi + 1
        val dict = HashMap<Int, Int>() // (prefix shl 8 | byte) → code
        sub.write(clear, codeSize)
        var prefix = px[0].toInt()
        for (i in 1 until px.size) {
            val k = px[i].toInt()
            val key = (prefix shl 8) or k
            val found = dict[key]
            if (found != null) {
                prefix = found
                continue
            }
            sub.write(prefix, codeSize)
            if (next < 4096) {
                dict[key] = next++
                if (next > (1 shl codeSize) && codeSize < 12) codeSize++
            } else {
                sub.write(clear, codeSize)
                dict.clear()
                codeSize = minCodeSize + 1
                next = eoi + 1
            }
            prefix = k
        }
        sub.write(prefix, codeSize)
        sub.write(eoi, codeSize)
        sub.finish()
    }

    /** Splits the LZW bitstream into 255-byte blocks */
    private class SubBlocks(private val out: ByteSink) {
        private val block = ByteArray(255)
        private var n = 0
        private var acc = 0
        private var bits = 0

        fun write(code: Int, size: Int) {
            acc = acc or (code shl bits)
            bits += size
            while (bits >= 8) {
                put(acc and 0xFF)
                acc = acc ushr 8
                bits -= 8
            }
        }

        private fun put(b: Int) {
            block[n++] = b.toByte()
            if (n == 255) flush()
        }

        private fun flush() {
            if (n == 0) return
            out.byte(n)
            for (i in 0 until n) out.byte(block[i].toInt())
            n = 0
        }

        fun finish() {
            if (bits > 0) put(acc and 0xFF)
            acc = 0; bits = 0
            flush()
            out.byte(0) // block terminator
        }
    }

    private class ByteSink {
        private var buf = ByteArray(4096)
        private var size = 0

        fun byte(v: Int) {
            if (size == buf.size) buf = buf.copyOf(buf.size * 2)
            buf[size++] = v.toByte()
        }

        fun u16(v: Int) { byte(v and 0xFF); byte(v shr 8 and 0xFF) }
        fun ascii(s: String) = s.forEach { byte(it.code) }
        fun toByteArray() = buf.copyOf(size)
    }
}
