package digi.core

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** Fixed data for one Digimon species (original DigimonDB). See analysis/PORTING_PLAN.md for field meanings. */
@Serializable
data class Species(
    val number: Int,
    /** Name from the original data (Korean) */
    val name: String,
    /** Official Japanese name (katakana). Filled from analysis/data/names_ja.json → build_assets.py */
    val nameJa: String = "",
    /** 0 egg, 1~2 In-Training, 3 Rookie, 4 Champion, 5 Ultimate, 6 Mega, 7~10 special */
    val stage: Int,
    /** 0 Free, 1 Vaccine, 2 Data, 3 Virus */
    val type: Int,
    val battle: Boolean,
    val jogress: Boolean,
    /** Time until evolution (seconds) */
    val life: Int,
    /** Interval (seconds) for losing 1 hunger heart. Strength is 2x */
    val callCycle: Int,
    /** Bedtime (hour) */
    val sleeptime: Int,
    val minGiga: Int,
    val maxGiga: Int,
    val maxDp: Int,
    val megahit: Int,
)

/** Digimon sprite kinds. Must match the storage order in assets/sprites.bin. */
enum class SpriteKind {
    MOVE0, MOVE1, MOVE2, CRY, BU, HAPPY, ANGRY, WEAPON,
    ATTACK, DISEASE0, DISEASE1, SLEEP0, SLEEP1,
}

/**
 * 16-row dot image. Bit c of row r is dot (r, c).
 * Digimon are 16×16, system graphics 32×16 (columns 0..31).
 */
class Sprite(val rows: LongArray) {
    init {
        require(rows.size == 16)
    }

    val isEmpty: Boolean get() = rows.all { it == 0L }

    fun isOn(row: Int, col: Int): Boolean = row in 0..15 && col in 0..31 && (rows[row] shr col) and 1L == 1L

    companion object {
        val EMPTY = Sprite(LongArray(16))
    }
}

class GameData private constructor(
    val species: List<Species>,
    private val sprites: Array<Array<Sprite>>,
    private val systemSprites: Map<String, Sprite>,
) {
    val speciesCount: Int get() = species.size

    fun species(number: Int): Species = species[number]

    fun sprite(number: Int, kind: SpriteKind): Sprite = sprites[number][kind.ordinal]

    /** Field name in the original SystemPix/SystemPix2 (e.g. "meat", "shit0", "heartFull") */
    fun system(name: String): Sprite = systemSprites[name] ?: error("System sprite not found: $name")

    companion object {
        private val json = Json { ignoreUnknownKeys = true }

        /** The platform reads the three files in assets/ and passes them in. */
        fun load(speciesJson: String, spritesBin: ByteArray, systemSpritesJson: String): GameData {
            val meta = json.decodeFromString<SpeciesFile>(speciesJson)
            require(meta.spriteKinds.map { it.uppercase() } == SpriteKind.entries.map { it.name }) {
                "sprites.bin sprite order differs from SpriteKind: ${meta.spriteKinds}"
            }
            val sprites = readSprites(spritesBin, meta.species.size)
            val system = json.decodeFromString<Map<String, List<Long>>>(systemSpritesJson)
                .mapValues { (_, rows) -> Sprite(rows.toLongArray()) }
            return GameData(meta.species, sprites, system)
        }

        private fun readSprites(bin: ByteArray, expectedCount: Int): Array<Array<Sprite>> {
            require(bin.size >= 9 && bin.decodeToString(0, 4) == "DGSP") { "sprites.bin magic mismatch" }
            fun u16(at: Int) = (bin[at].toInt() and 0xFF) or ((bin[at + 1].toInt() and 0xFF) shl 8)
            val version = u16(4)
            val count = u16(6)
            val kinds = bin[8].toInt() and 0xFF
            require(version == 1) { "Unsupported sprites.bin version: $version" }
            require(count == expectedCount && kinds == SpriteKind.entries.size) { "sprites.bin size mismatch" }
            require(bin.size == 9 + count * kinds * 32) { "sprites.bin length mismatch" }
            var p = 9
            return Array(count) {
                Array(kinds) {
                    Sprite(LongArray(16) { u16(p).toLong().also { p += 2 } })
                }
            }
        }
    }

    @Serializable
    private class SpeciesFile(val spriteKinds: List<String>, val species: List<Species>)
}
