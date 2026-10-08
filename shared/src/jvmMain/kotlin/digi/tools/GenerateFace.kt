package digi.tools

import digi.core.DotFont
import digi.core.FaceArt
import digi.core.GameData
import digi.core.LcdFrame
import digi.core.LcdGif
import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO

/**
 * Watch face (WFF) image generator (build tool, runs on Windows).
 * Usage: GenerateFace <assets folder> <wearFace res folder> <species number> [cell pixels]
 * Later, the same FaceArt/LcdGif code will generate these on the watch and swap them in via Watch Face Push.
 */
private const val BG_CELL = 10

fun main(args: Array<String>) {
    val assets = File(args[0])
    val res = File(args[1])
    val number = args[2].toInt()
    val cell = args.getOrNull(3)?.toInt() ?: 10
    val data = GameData.load(
        File(assets, "species.json").readText(),
        File(assets, "sprites.bin").readBytes(),
        File(assets, "system_sprites.json").readText(),
    )
    val drawable = File(res, "drawable").apply { mkdirs() }
    val frames = FaceArt.idleLoop(data, number)
    val walk = LcdGif.encode(frames, cell, gap = if (cell > 1) 1 else 0)
    File(drawable, "digimon_walk.gif").writeBytes(walk)
    // The background grid is a single still image, so always sharp 10px cells (independent of the walking GIF scale)
    // PNG (not GIF) so the watch can swap in a full-colour theme background (FaceBuilder)
    File(drawable, "lcd_bg.gif").delete()
    val bg = ImageIO.read(java.io.ByteArrayInputStream(LcdGif.background(LcdFrame.WIDTH, BG_CELL)))
    ImageIO.write(bg, "png", File(drawable, "lcd_bg.png"))
    // Still image for always-on display/list: first frame's lit dots only (transparent-background PNG)
    ImageIO.write(litOnly(frames.first().lcd, cell, LcdGif.DEFAULT.dotOn), "png", File(drawable, "digimon_thumb.png"))
    // Watch face list preview: black background + LCD
    ImageIO.write(preview(frames.first().lcd), "png", File(drawable, "preview.png"))
    // Dot font for the clock (same DotFont as the app): two sets, for the active screen / always-on display
    for ((family, rgb) in listOf("dot" to LcdGif.DEFAULT.dotOn, "dotdim" to 0x7A8C66)) {
        for (ch in FONT_CHARS) {
            ImageIO.write(glyph(ch, rgb), "png", File(drawable, "${family}_${glyphName(ch)}.png"))
        }
    }
    println("species $number: ${frames.size} frames, walk gif ${walk.size} B")
}

/** Characters used for the clock */
private const val FONT_CHARS = "0123456789:"
/** Pixels per font dot */
const val FONT_DOT = 8

private fun glyphName(ch: Char) = if (ch == ':') "colon" else ch.toString()

/** One dot character (including 1 cell of spacing on the right) */
private fun glyph(ch: Char, rgb: Int): BufferedImage {
    val g = DotFont.glyph(ch)
    val img = BufferedImage((DotFont.W + 1) * FONT_DOT, DotFont.H * FONT_DOT, BufferedImage.TYPE_INT_ARGB)
    for (r in 0 until DotFont.H) for (c in 0 until DotFont.W) {
        if (g[r][c] != '#') continue
        for (dy in 0 until FONT_DOT - 1) for (dx in 0 until FONT_DOT - 1) {
            img.setRGB(c * FONT_DOT + dx, r * FONT_DOT + dy, (0xFF shl 24) or rgb)
        }
    }
    return img
}

private fun litOnly(f: LcdFrame, cell: Int, rgb: Int): BufferedImage {
    val img = BufferedImage(LcdFrame.WIDTH * cell, (LcdFrame.HEIGHT + 2) * cell, BufferedImage.TYPE_INT_ARGB)
    for (r in 0 until LcdFrame.HEIGHT + 2) for (c in 0 until LcdFrame.WIDTH) {
        if (!f.isOn(r - 1, c)) continue
        val g = if (cell > 1) 1 else 0
        for (dy in 0 until cell - g) for (dx in 0 until cell - g) img.setRGB(c * cell + dx, r * cell + dy, (0xFF shl 24) or rgb)
    }
    return img
}

private fun preview(f: LcdFrame): BufferedImage {
    val size = 450
    val cell = 10
    val img = BufferedImage(size, size, BufferedImage.TYPE_INT_RGB)
    val ox = (size - LcdFrame.WIDTH * cell) / 2
    val oy = (size - (LcdFrame.HEIGHT + 2) * cell) / 2
    for (r in 0 until LcdFrame.HEIGHT + 2) for (c in 0 until LcdFrame.WIDTH) {
        val rgb = if (f.isOn(r - 1, c)) LcdGif.DEFAULT.dotOn else LcdGif.DEFAULT.dotOff
        for (dy in 0 until cell) for (dx in 0 until cell) {
            img.setRGB(ox + c * cell + dx, oy + r * cell + dy, if (dx == cell - 1 || dy == cell - 1) LcdGif.DEFAULT.panel else rgb)
        }
    }
    return img
}
