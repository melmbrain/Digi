package digi.core

/**
 * Care menu: feeding (meat, protein, medicine, bandage), cleaning, lights, wake-up, status screen.
 *
 * In the original, DigimonActivity's menu threads (callMenu2_2 etc.) mixed animation with state changes.
 * Here state changes apply immediately, and results needed for animation are returned (PORTING_PLAN ch. 5 item 7).
 *
 * Menu entry conditions (original runMenu, DigimonActivity:963):
 * 0 status – always / 1 feed – lights on / 2 training – lights on / 3 battle – lights on /
 * 4 clean/lights – always / 6 Digi-Memories – at least 1 record.
 * (The original menu numbers and button handling are off by one, but the meaning is as above.)
 */
object Care {

    /** Weight cap (99 throughout the original) */
    const val MAX_WEIGHT = 99

    /** Strength heart cap */
    const val MAX_STRENGTH = 4

    /**
     * Wake a sleeping Digimon. The original always did this first when confirming in the feed/training/battle menus
     * (original DigimonActivity:979, 3919, 3951, 3965, 4007).
     *
     * The 600 s (D_droolCount) until falling asleep again after waking is pre-filled with 600 "when falling asleep" in the original
     * (original DigimonService:1180). Waking doesn't touch it, so [Pet.wokenUpSeconds] is left as is here too.
     * → The simulation engine must set wokenUpSeconds = 600 when the pet falls asleep.
     *
     * @return true if actually woken (care mistake +1)
     */
    fun wakeIfAsleep(pet: Pet): Boolean {
        if (!pet.asleep) return false
        pet.asleep = false
        pet.alarmSleepActive = false // D_alarmSleep2 = false
        pet.penalty += 1
        pet.penaltySleep += 1
        pet.wokenUp = true // D_drool
        return true
    }

    // ── Feeding ─────────────────────────────────────

    enum class FeedOutcome {
        /** Ate */
        ATE,
        /** Full: hunger >= maxGiga (meat) */
        REFUSED_FULL,
        /** Refusal animation due to sickness. For protein, weight/DP changes still apply despite the refusal (as in the original) */
        REFUSED_SICK,
        /** Refused due to injury */
        REFUSED_INJURED,
        /** Lights off, so the feed menu can't be opened at all (original runMenu case 2) */
        LIGHTS_OFF,
        /** Egg/dead state */
        NOT_AVAILABLE,
    }

    data class FeedResult(
        val outcome: FeedOutcome,
        /** Woke a sleeping Digimon while trying to feed (care mistake +1) */
        val wokeUp: Boolean,
        /** 4th protein applied DP +2 */
        val dpBonus: Boolean = false,
    )

    private fun feedMenuBlocked(pet: Pet): FeedOutcome? = when {
        pet.isEgg || pet.isDead -> FeedOutcome.NOT_AVAILABLE
        !pet.lightOn -> FeedOutcome.LIGHTS_OFF
        else -> null
    }

    /**
     * Meat (original DigimonActivity:2063~2129, button handling :3910).
     * Conditions: hunger < maxGiga, not sick/injured. On success hunger +1, weight +1 (except stage 1), hunger timer reset.
     */
    fun feedMeat(pet: Pet, species: Species): FeedResult {
        feedMenuBlocked(pet)?.let { return FeedResult(it, wokeUp = false) }
        val woke = wakeIfAsleep(pet)
        // Original eatcheck = true (:2069): merely choosing meat (even if refused) ends an ongoing hunger call
        // without a care mistake (DigimonService:1137). The engine has no separate eatcheck, so turn it off here.
        pet.alarmHungerActive = false
        if (!(species.maxGiga > pet.hunger && !pet.sick && !pet.injured)) {
            val why = when {
                pet.sick -> FeedOutcome.REFUSED_SICK
                pet.injured -> FeedOutcome.REFUSED_INJURED
                else -> FeedOutcome.REFUSED_FULL
            }
            return FeedResult(why, woke)
        }
        pet.hungerTimer = species.callCycle // D_hungryCount = callCycle (original :2071)
        addWeight(pet, 1)
        pet.hunger += 1
        return FeedResult(FeedOutcome.ATE, woke)
    }

    /**
     * Protein (original DigimonActivity:2186~2240).
     * - Injured: no change.
     * - Not sick and strength < 4: strength +1, strength timer reset.
     * - If D_eat is 3 (4th), DP +2 (up to MaxDP), D_eat = 0. Otherwise D_eat +1 only when not sick.
     * - Weight +2 (except stage 1). Above 99, clamp to 99 + sickness next tick (D_alarmDisease) + death count +1 if D_cantEvo.
     * In the original, weight gain/DP bonus apply even when sick and only the animation shows refusal — ported as is.
     */
    fun feedProtein(pet: Pet, species: Species): FeedResult {
        feedMenuBlocked(pet)?.let { return FeedResult(it, wokeUp = false) }
        val woke = wakeIfAsleep(pet)
        if (pet.injured) return FeedResult(FeedOutcome.REFUSED_INJURED, woke)
        if (!pet.sick && MAX_STRENGTH > pet.strength) {
            pet.strength += 1
            pet.strengthTimer = species.callCycle // D_strengthCount = callCycle (original :2193)
        }
        var bonus = false
        if (pet.proteinCount == 3) {
            if (species.maxDp > pet.dp) {
                pet.dp += 2
                bonus = true
            }
            pet.proteinCount = 0
            if (species.maxDp < pet.dp) pet.dp = species.maxDp
        } else if (!pet.sick) {
            pet.proteinCount += 1
        }
        addWeight(pet, 2)
        return FeedResult(if (pet.sick) FeedOutcome.REFUSED_SICK else FeedOutcome.ATE, woke, bonus)
    }

    /** Original: if (1 != D_stage && 99 != giga) { giga += n; if (99 < giga) {99, D_alarmDisease, cantEvo→deathCount+1} } */
    private fun addWeight(pet: Pet, n: Int) {
        if (pet.stage != 1 && pet.weight != MAX_WEIGHT) {
            pet.weight += n
            if (MAX_WEIGHT < pet.weight) {
                pet.alarmDisease = true // sickness next tick (original DigimonService:858)
                pet.weight = MAX_WEIGHT
                if (pet.cantEvolve) pet.deathCount += 1
            }
        }
    }

    enum class CureOutcome {
        CURED,
        /** Cure failed (chance) */
        FAILED,
        /** Nothing to cure (no RNG used) */
        NOT_NEEDED,
        LIGHTS_OFF,
        NOT_AVAILABLE,
    }

    data class CureResult(val outcome: CureOutcome, val wokeUp: Boolean)

    /** Medicine: if sick, 50% full cure (original DigimonActivity:2424~2434, r.nextBoolean()) */
    fun giveMedicine(pet: Pet, rng: Rng): CureResult {
        feedMenuBlocked(pet)?.let { return CureResult(it.toCure(), wokeUp = false) }
        val woke = wakeIfAsleep(pet)
        if (!pet.sick) return CureResult(CureOutcome.NOT_NEEDED, woke)
        return if (rng.nextBoolean()) {
            pet.sick = false
            CureResult(CureOutcome.CURED, woke)
        } else {
            CureResult(CureOutcome.FAILED, woke)
        }
    }

    /** Bandage: if injured, 40% full cure (original DigimonActivity:2582~2592, r.nextInt(10) < 4) */
    fun giveBandage(pet: Pet, rng: Rng): CureResult {
        feedMenuBlocked(pet)?.let { return CureResult(it.toCure(), wokeUp = false) }
        val woke = wakeIfAsleep(pet)
        if (!pet.injured) return CureResult(CureOutcome.NOT_NEEDED, woke)
        return if (rng.nextInt(10) < 4) {
            pet.injured = false
            CureResult(CureOutcome.CURED, woke)
        } else {
            CureResult(CureOutcome.FAILED, woke)
        }
    }

    private fun FeedOutcome.toCure() =
        if (this == FeedOutcome.LIGHTS_OFF) CureOutcome.LIGHTS_OFF else CureOutcome.NOT_AVAILABLE

    // ── Clean / Lights ──────────────────────────────

    /**
     * Clean (original DigimonActivity:4024 → DigimonService:1802).
     * Only with lights on + awake. Sets poop to 0 if any.
     * @return true if actually cleaned
     */
    fun clean(pet: Pet): Boolean {
        if (pet.isEgg || pet.isDead) return false
        if (!(pet.lightOn && !pet.asleep)) return false
        if (pet.poop == 0) return false
        pet.poop = 0
        return true
    }

    /**
     * Lights on/off (original DigimonActivity:4033~4038). Always allowed; only the flag changes.
     * Care mistakes for sleeping with lights on / lights-out checks are the simulation engine's job.
     */
    fun setLight(pet: Pet, on: Boolean) {
        pet.lightOn = on
    }

    // ── Status screen ────────────────────────────────

    /**
     * Values shown on the 8 status pages (original callMenu1 / viewStatus, DigimonActivity:1324, 1455~2016).
     */
    data class StatusInfo(
        /** Page 0: age (days), weight */
        val age: Int,
        val weight: Int,
        /** Page 1: hunger hearts 0~4 (4 or more fills all 4) */
        val hungerHearts: Int,
        /** Page 2: strength hearts 0~4 */
        val strengthHearts: Int,
        /** Page 3: the original shows DP halved (rounded up): ceil(dp/2) / ceil(maxDp/2) */
        val dpShown: Int,
        val maxDpShown: Int,
        /** Page 3 bar segments 0~14: (dpShown*14)/maxDpShown */
        val dpBar: Int,
        /** Page 4: win rate % = floor(win/total*100) (float division, original :1821 / fb:2079). 0 if no battles */
        val winRate: Int,
        /** Page 4: at 999 wins, show champion instead of win rate */
        val champion: Boolean,
        val battleWin: Int,
        val battleTotal: Int,
        /** Page 5: can battle/Jogress, attribute (0 Free 1 Vaccine 2 Data 3 Virus) */
        val canBattle: Boolean,
        val canJogress: Boolean,
        val type: Int,
        /** Page 6: evolution gauge 0~14 = life*14/evoTime. null if life > evoTime (original shows no bar) */
        val evolutionBar: Int?,
        /** Page 7: money */
        val money: Int,
    )

    fun status(pet: Pet, species: Species): StatusInfo {
        // Math.ceil(dp / 2.0f)
        val dpShown = kotlin.math.ceil(pet.dp / 2.0f).toInt()
        val maxDpShown = kotlin.math.ceil(species.maxDp / 2.0f).toInt()
        val win = pet.battleWin.toShort().toFloat()
        val total = pet.battleTotal.toShort().toFloat()
        // (byte) Math.floor(win / total * 100f): 0/0 = NaN → (int)NaN = 0
        val rate = kotlin.math.floor((win / total * 100.0f).toDouble()).toInt()
        val evoBar = if (pet.life.toInt() > species.life || species.life == 0) null
        else (pet.life.toInt() * 14) / species.life
        return StatusInfo(
            age = pet.age,
            weight = pet.weight,
            hungerHearts = pet.hunger.coerceIn(0, 4),
            strengthHearts = pet.strength.coerceIn(0, 4),
            dpShown = dpShown,
            maxDpShown = maxDpShown,
            dpBar = if (maxDpShown == 0) 0 else (dpShown * 14) / maxDpShown,
            winRate = rate,
            champion = pet.battleWin == 999,
            battleWin = pet.battleWin,
            battleTotal = pet.battleTotal,
            canBattle = species.battle,
            canJogress = species.jogress,
            type = species.type,
            evolutionBar = evoBar,
            money = pet.money,
        )
    }
}
