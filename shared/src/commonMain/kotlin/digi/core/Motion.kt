package digi.core

/**
 * Default-screen motion script (original DigimonService.stage_1, :1396~1612).
 *
 * The original runDot thread raises motion from 0 to D_maxMotion every 500ms (DELAY_TIME), then back to 0
 * (original :870~878). For each motion, it calls enterArray with the script's (pm, sprite).
 * D_maxMotion is set by attribute (M_Type): Data (2) 47, otherwise 32 (original setDigimon :5866).
 * So one loop is 33 steps (16.5 s) or 48 steps (24 s).
 *
 * [sideMoveByPoop] (by poop count) is subtracted from pm so the Digimon is pushed left, away from the poop.
 */
internal object Motion {

    /** Original DELAY_TIME (original DigimonService:38) */
    const val DELAY_MS = 500L

    class Step(val pm: Int, val kind: SpriteKind)

    private val M0 = SpriteKind.MOVE0
    private val M1 = SpriteKind.MOVE1
    private val CR = SpriteKind.CRY
    private val HP = SpriteKind.HAPPY
    private val AT = SpriteKind.ATTACK

    private fun script(vararg s: Pair<Int, SpriteKind>) = s.map { Step(it.first, it.second) }

    /** M_Type 0 (Free)·1 (Vaccine): motion 0..32 (original :1400~1442) */
    private val VACCINE = script(
        0 to M0, -2 to M1, -4 to M0, -2 to M0, 0 to M1, -2 to M1, -4 to M0, -6 to M1,
        -4 to M0, -6 to M1, -8 to CR, -6 to M1, -4 to M1, -6 to M1, -4 to M1, -2 to M0,
        0 to M1, 2 to M0, 4 to M1, 6 to M0, 4 to M0, 2 to M1, 2 to M1, 4 to M0,
        4 to M0, 6 to M1, 8 to CR, 6 to M1, 8 to CR, 6 to M1, 6 to M1, 4 to M0,
        2 to M1,
    )

    /** M_Type 2 (Data): motion 0..47 (original :1443~1521) */
    private val DATA = script(
        0 to M0, 0 to HP, 0 to M1, -2 to M0, -2 to M0, 0 to M1, 0 to M0, 2 to CR,
        2 to M0, 4 to M1, 4 to M1, 2 to CR, 2 to M1, 2 to M0, 4 to HP, 6 to M1,
        8 to CR, 8 to M0, 8 to M1, 6 to M0, 4 to HP, 2 to M1, 0 to M0, 0 to M1,
        0 to CR, 0 to HP, 0 to M0, 0 to M0, -2 to CR, -4 to M1, -6 to HP, -6 to M0,
        -8 to CR, -6 to M1, -6 to M0, -4 to M1, -4 to M0, -6 to HP, -8 to CR, -8 to M0,
        -8 to M1, -6 to M0, -4 to M1, -4 to M1, -4 to M0, -4 to M0, -2 to M1, 0 to M0,
    )

    /** M_Type 3 (Virus): motion 0..32 (original :1522~1611) */
    private val VIRUS = script(
        0 to M0, -2 to M1, -4 to M0, -6 to M1, -8 to AT, -6 to M1, -4 to M0, -2 to M1,
        0 to M0, 0 to M0, 0 to M0, 0 to M0, 0 to M0, 2 to M1, 4 to M0, 6 to M1,
        8 to AT, 6 to M1, 4 to M0, 2 to M1, 0 to M0, 2 to M1, 4 to M0, 6 to M1,
        8 to AT, 6 to M1, 4 to M0, 2 to M1, 0 to M0, 0 to M0, 0 to M0, 0 to M0,
        0 to M0,
    )

    /** Motion values facing right (horizontally mirrored) (original enterArray :2264~2287). 100 forces mirroring for animations */
    private val MIRROR_VACCINE = setOf(3, 4, 8, 12, 14, 15, 16, 17, 18, 19, 22, 23, 25, 26, 27, 28, 29, 100)
    private val MIRROR_DATA = setOf(
        4, 5, 6, 7, 8, 9, 13, 14, 15, 16, 17, 23, 24, 25, 26, 34, 35, 40, 41, 42, 45, 46, 47, 100,
    )
    private val MIRROR_VIRUS = setOf(5, 6, 7, 8, 10, 12, 13, 14, 15, 16, 20, 21, 22, 23, 24, 28, 30, 32, 100)

    fun script(type: Int): List<Step> = when (type) {
        2 -> DATA
        3 -> VIRUS
        else -> VACCINE
    }

    /** Original enterArray's mirroring check (motion value + M_Type) */
    fun mirrored(type: Int, motion: Int): Boolean = motion in when (type) {
        2 -> MIRROR_DATA
        3 -> MIRROR_VIRUS
        else -> MIRROR_VACCINE
    }

    /** Original getSideMoveByShit (:1309): poop 1~2 → 8, 3~4 → 16, 5~6 → 24, 7 → 32, 8 or more → 40 */
    fun sideMoveByPoop(poop: Int): Int = when {
        poop <= 0 -> 0
        poop <= 2 -> 8
        poop <= 4 -> 16
        poop <= 6 -> 24
        poop == 7 -> 32
        else -> 40
    }

    /** Shift temp2 for sickness/sleep screens (original :1616~1626): poop 7 is also 32 (differs from getSideMoveByShit) */
    fun sideMoveSickOrSleep(poop: Int): Int = when {
        poop <= 0 -> 0
        poop <= 2 -> 8
        poop <= 4 -> 16
        poop <= 6 -> 24
        else -> 32
    }

    /** Shift temp for the pooping animation (original :1680~1690): 0~1 → 0, 2~3 → 8, 4~5 → 16, 6~7 → 24, otherwise 32 */
    fun sideMoveWhilePooping(poop: Int): Int = when {
        poop <= 1 -> 0
        poop <= 3 -> 8
        poop <= 5 -> 16
        poop <= 7 -> 24
        else -> 32
    }

    /** Poop positions (original shitMotion0/1, :2205~2240): addArray(x, y) for the n-th poop (1-based) */
    val POOP_POSITIONS = listOf(16 to 8, 16 to 0, 8 to 8, 8 to 0, 0 to 8, 0 to 0, -8 to 8, -8 to 0)
}
