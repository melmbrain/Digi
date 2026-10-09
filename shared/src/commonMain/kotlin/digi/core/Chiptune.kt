package digi.core

/**
 * Sound effects as piezo-buzzer style tunes (new). The original app played sampled sounds; these are our own
 * square-wave note sequences in the spirit of the 90s Digivice beeper, so every platform can synthesize them.
 */
object Chiptune {
    /** One note: [hz] = 0 is a rest */
    data class Note(val hz: Int, val ms: Int)

    private const val C5 = 523
    private const val E5 = 659
    private const val G5 = 784
    private const val C6 = 1047
    private const val E6 = 1319
    private const val G6 = 1568
    private const val B6 = 1976
    private const val C7 = 2093
    private const val E7 = 2637
    private const val G7 = 3136
    private const val C8 = 4186

    private fun n(vararg pairs: Int): List<Note> = pairs.toList().chunked(2).map { (hz, ms) -> Note(hz, ms) }

    fun notes(cue: Cue): List<Note> = when (cue) {
        Cue.BUTTON -> n(C7, 35)
        Cue.SHAKE -> n(2793, 25)
        Cue.ALARM -> n(E7, 120, 0, 80, E7, 120, 0, 80, E7, 120)
        Cue.DYING -> n(E7, 60)
        Cue.POOP -> n(C6, 80, G5, 80, C5, 140)
        Cue.HAPPY -> n(C6, 90, E6, 90, G6, 90, C7, 180)
        Cue.ANGRY -> n(330, 90, 311, 90, 294, 220)
        Cue.REFUSE -> n(392, 120, 0, 40, 330, 220)
        Cue.TRAINING -> n(E6, 60, G6, 60, B6, 140)
        Cue.BATTLE -> n(G6, 80, C7, 80, G6, 80, C7, 160)
        Cue.ATTACK -> n(G7, 30, 2349, 30, G6, 40)
        Cue.HIT -> n(C5, 60, 0, 30, 392, 100)
        Cue.HATCH -> n(C6, 80, G6, 80, C7, 80, E7, 80, C7, 220)
        Cue.EVOLUTION -> n(C6, 70, E6, 70, G6, 70, C7, 70, E7, 70, G7, 70, C8, 320)
        Cue.JOGRESS -> n(C7, 70, G6, 70, C7, 70, G6, 70, E7, 70, C7, 70, G7, 70, C8, 320)
        Cue.DEATH -> n(G5, 300, E5, 300, C5, 300, 262, 700)
    }

    /** When several cues come at once, the most important one plays (same order as vibration) */
    fun priority(cue: Cue): Int = when (cue) {
        Cue.BUTTON, Cue.SHAKE -> 0
        Cue.ALARM, Cue.DEATH, Cue.EVOLUTION, Cue.JOGRESS, Cue.HATCH -> 2
        else -> 1
    }
}
