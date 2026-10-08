package digi.core

/**
 * Training (original DigimonActivity callMenu3_1 / callMenu3_2, :2761~3400).
 *
 * Timing/input is handled by the UI; here we only do "player input result → apply rewards".
 * - Gauge game (classical): [gaugeParams] sets the speed, then [applyGauge] with the stopped value.
 * - Shake game (pendulum): [applyShake] with the shake count. To be replaced by step points on the watch.
 */
object Training {

    /** M_tranning0 cap (original 9223372036854775800L) */
    const val MAX_POWER = 9223372036854775800L

    /** D_tranningCount cap (original `if (100 > D_tranningCount) ++`) */
    const val MAX_TRAINING_COUNT = 100

    enum class Denied {
        /** Lights off, so the training menu can't be opened (original runMenu case 3) */
        LIGHTS_OFF,
        NOT_AVAILABLE,
        NO_DP,
        SICK,
        INJURED,
    }

    /** Result of entering the training menu. Even if refused, the wake-up (care mistake) may already have been applied. */
    data class Entry(val denied: Denied?, val wokeUp: Boolean) {
        val allowed: Boolean get() = denied == null
    }

    /**
     * Enter the training menu (original runMenu case 3, DigimonActivity:974~995).
     * Lights must be on → wake if asleep (care mistake) → refuse if DP 0 / sick / injured.
     * Barcode battles and my-Digimon-vs-my-Digimon battles are also under this menu, so they use the same checks.
     */
    fun enter(pet: Pet): Entry {
        if (pet.isEgg || pet.isDead) return Entry(Denied.NOT_AVAILABLE, false)
        if (!pet.lightOn) return Entry(Denied.LIGHTS_OFF, false)
        val woke = Care.wakeIfAsleep(pet)
        val denied = when {
            // The original compares (short)dp == 0. This port prevents negative DP from occurring.
            pet.dp <= 0 -> Denied.NO_DP
            pet.sick -> Denied.SICK
            pet.injured -> Denied.INJURED
            else -> null
        }
        return Entry(denied, woke)
    }

    // ── Gauge game ──────────────────────────────

    /**
     * Gauge display parameters (original DigimonActivity:2782~2856).
     * Rises by 1 every [stepMillis] from 0 → 10; at 10 it stays [stepMillis] + [holdAtMaxExtraMillis], then returns to 0.
     * The value at the moment the player presses is [applyGauge]'s stoppedAt.
     */
    data class GaugeParams(
        val stepMillis: Int,
        val maxValue: Int = 10,
        val holdAtMaxExtraMillis: Int = stepMillis / 2,
    )

    /** stepTime = 200 - nextInt(5) * 20 → 200/180/160/140/120 ms (original :2782) */
    fun gaugeParams(rng: Rng): GaugeParams = GaugeParams(stepMillis = 200 - rng.nextInt(5) * 20)

    data class GaugeResult(val success: Boolean, val powerGained: Long)

    /**
     * Apply the gauge result (original callMenu3_2, DigimonActivity:3228~3360).
     * - Stopped at 10: DP-1, training count+1, strength+1 (if under 4), strength timer reset, training points+1, weight-2 (min minGiga).
     * - Failure: DP-1, weight-1 (min minGiga). The original doesn't increase the training count on failure.
     *
     * @param macroSuspected original isMacro: if the touch is at exactly the same coordinates as last time (macro), no training points.
     *   Defaults to false on the watch.
     */
    fun applyGauge(pet: Pet, species: Species, stoppedAt: Int, macroSuspected: Boolean = false): GaugeResult {
        pet.dp = (pet.dp - 1).coerceAtLeast(0)
        if (stoppedAt == 10) {
            if (MAX_TRAINING_COUNT > pet.trainingCount) pet.trainingCount += 1
            if (pet.strength != Care.MAX_STRENGTH) pet.strength += 1
            pet.strengthTimer = species.callCycle
            val gain = if (macroSuspected) 0L else 1L
            addPower(pet, gain)
            pet.weight -= 2
            if (species.minGiga > pet.weight) pet.weight = species.minGiga
            return GaugeResult(true, gain)
        }
        pet.weight -= 1
        if (species.minGiga > pet.weight) pet.weight = species.minGiga
        return GaugeResult(false, 0)
    }

    // ── Shake game ──────────────────────────────

    /** Shake result 0~5 → (weight loss, training points, strength) (original :2952~3015) */
    private val SHAKE_REWARDS = arrayOf(
        Triple(1, 0L, 0), // 0: weight -1 only if above minGiga
        Triple(2, 1L, 1),
        Triple(2, 1L, 1),
        Triple(4, 2L, 2),
        Triple(4, 2L, 2),
        Triple(8, 4L, 4),
    )

    /**
     * Hits over the 5 shake rounds (original DigimonActivity:2902~2939).
     * - clicks != 0 && clicks % megahit == 0 → mega hit, result 5.
     * - Otherwise +1 for each round i (1..5) where clicks != 0 && (clicks*i*megahit) % 23 < 11.
     * In the original, clicks is fixed during the rounds, so the mega hit condition is round-independent.
     */
    fun shakeHits(clicks: Long, megahit: Int): Int {
        val mh = megahit.coerceAtLeast(1).toLong() // only eggs have 0 (can't train). Prevents division by 0
        if (clicks != 0L && clicks % mh == 0L) return 5
        if (clicks == 0L) return 0
        var result = 0
        for (i in 1..5) if (11 > (clicks * i * mh) % 23) result++
        return result
    }

    data class ShakeResult(
        /** 0~5 (5 = mega hit animation or 5 consecutive hits) */
        val hits: Int,
        val megahit: Boolean,
        val powerGained: Long,
        /** Count actually used for the check (with the 999-win adjustment) */
        val effectiveClicks: Long,
    )

    /**
     * Apply the shake result (original :2872~3021).
     * @param clickCount shakes during 4 seconds (original M_click). TODO(watch-pedometer): replace with step points.
     */
    fun applyShake(pet: Pet, species: Species, clickCount: Long, macroSuspected: Boolean = false): ShakeResult {
        // At 999 wins, always a mega hit (original :2888)
        val clicks = if (pet.battleWin == 999) species.megahit.toLong() else clickCount
        val hits = shakeHits(clicks, species.megahit)
        val mega = clicks != 0L && clicks % species.megahit.coerceAtLeast(1) == 0L
        pet.dp = (pet.dp - 1).coerceAtLeast(0)
        val (weightLoss, power, strength) = SHAKE_REWARDS[hits]
        var gained = 0L
        if (hits == 0) {
            if (species.minGiga < pet.weight) pet.weight -= weightLoss
        } else {
            pet.weight -= weightLoss
            gained = if (macroSuspected) 0L else power
            addPower(pet, gained)
            pet.strength += strength
            pet.strengthTimer = species.callCycle
        }
        if (MAX_TRAINING_COUNT > pet.trainingCount) pet.trainingCount += 1
        if (species.minGiga > pet.weight) pet.weight = species.minGiga
        if (Care.MAX_STRENGTH < pet.strength) pet.strength = Care.MAX_STRENGTH
        return ShakeResult(hits, mega, gained, clicks)
    }

    internal fun addPower(pet: Pet, n: Long) {
        pet.power = if (pet.power > MAX_POWER - n) MAX_POWER else pet.power + n
    }
}
