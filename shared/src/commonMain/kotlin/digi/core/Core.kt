package digi.core

import kotlin.random.Random

/**
 * RNG. The original used new Random() all over the place.
 * Injected so tests can fix the results.
 */
interface Rng {
    /** Same meaning as Java Random.nextInt(bound): 0 until bound */
    fun nextInt(bound: Int): Int
    fun nextBoolean(): Boolean

    companion object {
        fun of(random: Random = Random.Default): Rng = object : Rng {
            override fun nextInt(bound: Int) = random.nextInt(bound)
            override fun nextBoolean() = random.nextBoolean()
        }
    }
}

/**
 * Local time calculation. Needed because sleep checks use "what hour is it now".
 * Platforms implement it reflecting time zone rules (including DST).
 */
fun interface LocalClock {
    /** epoch seconds → local hour (0..23) at that moment. Original Calendar.get(HOUR_OF_DAY) */
    fun hourOf(epochSeconds: Long): Int
}

/**
 * Things that happened during simulation. The UI uses them for animation/vibration/notifications; the notification scheduler for computing the next call time.
 * Corresponds to the original's sendBroadcast(alarm0, shitCall, ...).
 */
sealed interface PetEvent {
    val atEpoch: Long

    /** Call started (original alarm0): hunger/strength 0, sleepy (lights on) */
    data class CallStarted(override val atEpoch: Long, val reason: CallReason) : PetEvent
    /** Call ended (original alarm1): handled or timed out */
    data class CallEnded(override val atEpoch: Long, val reason: CallReason, val missed: Boolean) : PetEvent
    data class Pooped(override val atEpoch: Long, val count: Int) : PetEvent
    data class GotSick(override val atEpoch: Long) : PetEvent
    data class FellAsleep(override val atEpoch: Long) : PetEvent
    data class WokeUp(override val atEpoch: Long) : PetEvent
    data class Hatched(override val atEpoch: Long, val number: Int) : PetEvent
    data class Evolved(override val atEpoch: Long, val from: Int, val to: Int, val skipAnimation: Boolean) : PetEvent
    /** Evolution check failed (cantEvo shown) */
    data class EvolutionFailed(override val atEpoch: Long) : PetEvent
    /** About to die: revive input needed within dyingSeconds */
    data class Dying(override val atEpoch: Long) : PetEvent
    data class Died(override val atEpoch: Long, val number: Int) : PetEvent
}

enum class CallReason { HUNGER, STRENGTH, SLEEP }

/**
 * Evolution check (original DigimonService.evolution(number), :3239~5830).
 * Called by the simulation engine when evolution time arrives.
 * As in the original, the check may change pet's cantEvolve / deathCount (advanceEvo, ultEvo).
 */
fun interface EvolutionRule {
    fun decide(pet: Pet, save: SaveGame, rng: Rng): EvolutionDecision
}

sealed interface EvolutionDecision {
    /** Corresponds to the original evolution2(to) call */
    data class Evolve(val to: Int) : EvolutionDecision
    /** No evolution (conditions unmet, check failed, final form) */
    data object Stay : EvolutionDecision
}
