package digi.wear

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.imageResource

/**
  * LCD theme (Settings -> Theme). 0 = dark default, 1-9 = original scenery backgrounds gbg0-gbg8.
 *
  * The original (ActivityView:57-125) laid a scenery image under the LCD and drew semi-transparent black dots on top:
  * on dot = pixelblack (about 60-80% black), off dot = pixelwhite (about 4-16% black).
 */
data class LcdTheme(
    val id: Int,
    val background: ImageBitmap?,
    val panel: Color,
    val dotOn: Color,
    val dotOff: Color,
) {
    companion object {
        const val COUNT = 10

        val BACKGROUNDS = listOf(
            R.drawable.gbg0, R.drawable.gbg1, R.drawable.gbg2, R.drawable.gbg3, R.drawable.gbg4,
            R.drawable.gbg5, R.drawable.gbg6, R.drawable.gbg7, R.drawable.gbg8,
        )

        val DARK = LcdTheme(0, null, Color(0xFF151A13), Color(0xFFC6E3A0), Color(0xFF232A20))
    }
}

/** The current theme used by the whole screen */
val LocalLcdTheme = compositionLocalOf { LcdTheme.DARK }

@Composable
fun lcdTheme(id: Int): LcdTheme {
    if (id !in 1 until LcdTheme.COUNT) return LcdTheme.DARK
    val bg = ImageBitmap.imageResource(LcdTheme.BACKGROUNDS[id - 1])
    return LcdTheme(
        id = id,
        background = bg,
        panel = Color(0xFFE8EEF0),
        dotOn = Color(0xB8101010), // original pixelblack
        dotOff = Color(0x1C101010), // original pixelwhite
    )
}
