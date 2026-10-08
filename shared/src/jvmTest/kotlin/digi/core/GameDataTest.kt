package digi.core

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Test loader that reads the actual files in assets/ */
object TestAssets {
    val data: GameData by lazy {
        val dir = File(System.getProperty("digi.assets") ?: "../assets")
        GameData.load(
            File(dir, "species.json").readText(),
            File(dir, "sprites.bin").readBytes(),
            File(dir, "system_sprites.json").readText(),
        )
    }
}

class GameDataTest {
    private val data = TestAssets.data

    @Test
    fun loadsAllSpecies() {
        assertEquals(752, data.speciesCount)
        data.species.forEachIndexed { i, s -> assertEquals(i, s.number) }
    }

    @Test
    fun greymonMatchesOriginalDb() {
        val g = data.species(56)
        assertTrue(g.name.isNotEmpty())
        assertEquals(4, g.stage)
        assertEquals(3600, g.callCycle)
        assertEquals(21, g.sleeptime)
        assertEquals(84, g.maxDp)
        assertEquals(223200, g.life)
        // Original move0 first dots: (0,4), (0,6), (0,7)
        val move0 = data.sprite(56, SpriteKind.MOVE0)
        assertTrue(move0.isOn(0, 4) && move0.isOn(0, 6) && move0.isOn(0, 7))
        assertFalse(move0.isOn(0, 5))
        assertTrue(data.sprite(56, SpriteKind.MOVE2).isEmpty)
    }

    @Test
    fun systemSpritesPresent() {
        listOf("meat", "shit0", "shit1", "heartFull", "heartEmpty", "lightoff", "death", "TL", "BJ")
            .forEach { assertFalse(data.system(it).isEmpty, it) }
        // lightoff is a 32×16 screen with everything lit
        val off = data.system("lightoff")
        assertTrue(off.isOn(0, 0) && off.isOn(15, 31))
    }
}
