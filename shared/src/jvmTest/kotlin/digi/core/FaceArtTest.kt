package digi.core

import java.io.ByteArrayInputStream
import javax.imageio.ImageIO
import javax.imageio.metadata.IIOMetadataNode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FaceArtTest {
    private val data = TestAssets.data

    @Test
    fun idleLoopMergesRepeatedFrames() {
        val frames = FaceArt.idleLoop(data, 56)
        val script = Motion.script(data.species(56).type).size
        assertEquals(script * Motion.DELAY_MS.toInt(), frames.sumOf { it.durationMs }, "total loop time preserved")
        assertTrue(frames.size <= script)
        for (i in 1 until frames.size) assertTrue(frames[i].lcd != frames[i - 1].lcd, "consecutive identical images must be merged")
        // Merging itself: 3 identical frames → 1, durations summed
        val a = FaceArt.Frame(frames[0].lcd, 500)
        assertEquals(listOf(FaceArt.Frame(frames[0].lcd, 1500)), FaceArt.merge(listOf(a, a, a)))
    }

    /** Re-read with Java's GIF decoder and composite the partial frames → pixel-identical to the original frames */
    @Test
    fun gifDecodesBackToSameFrames() {
        val frames = FaceArt.idleLoop(data, 56)
        val cell = 6
        val gif = LcdGif.encode(frames, cell)
        val reader = ImageIO.getImageReadersByFormatName("gif").next()
        reader.input = ImageIO.createImageInputStream(ByteArrayInputStream(gif))
        val n = reader.getNumImages(true)
        assertEquals(frames.size, n)
        val w = LcdFrame.WIDTH * cell
        val h = (LcdFrame.HEIGHT + 2) * cell
        for (i in 0 until n) {
            val img = reader.read(i)
            val meta = reader.getImageMetadata(i).getAsTree("javax_imageio_gif_image_1.0") as IIOMetadataNode
            assertEquals(w, img.width); assertEquals(h, img.height)
            // Top-left pixel of each cell: lit dot = on color, others = transparent (the background grid is laid separately)
            val f = frames[i].lcd
            for (r in 0 until LcdFrame.HEIGHT + 2) for (c in 0 until LcdFrame.WIDTH) {
                val argb = img.getRGB(c * cell, r * cell)
                if (f.isOn(r - 1, c)) assertEquals(LcdGif.DEFAULT.dotOn, argb and 0xFFFFFF, "frame $i cell ($r,$c)")
                else assertEquals(0, argb ushr 24, "frame $i cell ($r,$c) transparent")
            }
            val gce = meta.getElementsByTagName("GraphicControlExtension").item(0) as IIOMetadataNode
            assertEquals((frames[i].durationMs + 5) / 10, gce.getAttribute("delayTime").toInt())
        }
    }

    @Test
    fun backgroundIsGridOfOffDots() {
        val cell = 6
        val img = ImageIO.read(ByteArrayInputStream(LcdGif.background(LcdFrame.WIDTH, cell)))
        assertEquals(LcdGif.DEFAULT.dotOff, img.getRGB(0, 0) and 0xFFFFFF)
        assertEquals(LcdGif.DEFAULT.panel, img.getRGB(cell - 1, 0) and 0xFFFFFF, "gap between cells = panel color")
    }

    @Test
    fun gifIsSmall() {
        // 10px cells (320×180, nearly 1:1 with watch screen pixels → sharp). Only lit dots on a transparent background, so one walking loop ≤ 64KB
        // (original resolution 1px is 3KB, but WFF upscaling blurs it, so not used — PORTING_PLAN ch. 9)
        val gif = LcdGif.encode(FaceArt.idleLoop(data, 56), cell = 10)
        assertTrue(gif.size < 64_000, "GIF ${gif.size} bytes")
    }

    @Test
    fun sleepAndDarkLooks() {
        val sleep = FaceArt.loop(data, 56, FaceArt.Look.SLEEP)
        assertEquals(2, sleep.size, "two sleeping images")
        assertEquals(listOf(2000, 2000), sleep.map { it.durationMs })
        val sleepDark = FaceArt.loop(data, 56, FaceArt.Look.SLEEP_DARK)
        assertEquals(2, sleepDark.size)
        assertEquals(LcdFrame.of(data.system("sleeping1"), 0), sleepDark[0].lcd.let { LcdFrame(it.rows) })
        val dark = FaceArt.loop(data, 56, FaceArt.Look.DARK)
        assertEquals(1, dark.size, "light off is a still image")
        assertEquals(FaceArt.idleLoop(data, 56), FaceArt.loop(data, 56, FaceArt.Look.AWAKE))
        val pet = Pet(number = 56, lightOn = false, asleep = true)
        assertEquals(FaceArt.Look.SLEEP_DARK, FaceArt.Look.of(pet))
        assertEquals(FaceArt.Look.DARK, FaceArt.Look.of(pet.copy(asleep = false)))
        assertEquals(FaceArt.Look.SLEEP, FaceArt.Look.of(pet.copy(lightOn = true)))
        assertEquals(FaceArt.Look.AWAKE, FaceArt.Look.of(pet.copy(lightOn = true, asleep = false)))
    }
}
