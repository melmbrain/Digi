package digi.core

/**
 * State transitions over a pet's life: new egg, hatching, applying evolution, death, revival.
 *
 * Ports the state-changing parts of the original DigimonService's reset(:2775), setEgg(:5903), stage_0 hatching(:1215), evolution()'s egg branch(:3251~3338),
 * setDigimon(:5831), setDefault(:1883), evolution2(:1931), judgeDigiMemory(:1867),
 * and death handling(:964, :1377). Animation (enterArray/pause/motion) is left out; only state is handled.
 */
object Lifecycle {

    /** life (seconds) needed to hatch an egg. Original stage_0: `60 < M_life` (original DigimonService:1236) */
    const val HATCH_LIFE = 60L

    /** Near-death revive window (seconds). Original stage_1 death sequence: 2 s×5 + 1 s×10 + 0.5 s×20 = 30 s (original DigimonService:1337~1373) */
    const val DYING_WINDOW_SECONDS = 30

    /** The 4 basic eggs (original DigimonActivity:3884~3893) */
    val BASIC_EGGS = listOf(24, 25, 227, 228)

    /** Egg added when D_digitama > 9 (original DigimonActivity:3866~3880) */
    const val BONUS_EGG = 736

    /** Egg → hatched species (original evolution()'s egg branch, DigimonService:3251~3338) */
    val HATCH_TABLE: Map<Int, Int> = mapOf(24 to 705, 25 to 110, 227 to 321, 228 to 218, 736 to 705)

    /** Selectable eggs (original DigimonActivity:3866: adds 736 if `9 < D_digitama`) */
    fun eggChoices(save: SaveGame): List<Int> =
        if (9 < save.digitama) BASIC_EGGS + BONUS_EGG else BASIC_EGGS

    /**
     * Creates a pet with a newly chosen egg.
     * The original, on confirming the egg choice, does reset() → M_number = egg → M_life = 1 (original DigimonActivity:4076~4082).
     * With life = 1 the engine starts advancing time and it hatches 60 s later.
     */
    fun newEgg(eggNumber: Int): Pet = Pet().also { startEgg(it, eggNumber) }

    /**
     * Resets an existing pet object to a new egg (original reset + setEgg + M_life=1).
     * The original reset() didn't touch M_money, M_dp, so they carried over to the next egg → kept here too.
     */
    fun startEgg(pet: Pet, eggNumber: Int) {
        reset(pet)
        pet.number = eggNumber
        pet.life = 1
    }

    /**
     * Original reset() (DigimonService:2775). Initializes only these fields.
     * Difference from the original: stage-1 sickness/nap timers (diseaseTemp, sleepTemp, sleepTemp2) weren't reset in the original
     * and only returned to 0/0/300 on service restart. To remove the accidental behavior of the next egg's stage-1 nap coming early,
     * we reset them to the service start values here.
     */
    fun reset(pet: Pet) {
        pet.alarmDisease = false
        pet.alarmHunger = false
        pet.alarmHungerActive = false
        pet.alarmSleep = false
        pet.alarmSleepActive = false
        pet.alarmStrength = false
        pet.alarmStrengthActive = false
        pet.wokenUp = false
        pet.trainingCount = 0
        pet.stage = 0
        pet.penalty = 0
        pet.penaltySleep = 0
        pet.age = 0
        pet.ageSeconds = 1
        pet.battleWin = 0
        pet.battleTotal = 0
        pet.power = 1
        pet.hunger = 0
        pet.strength = 0
        pet.number = Pet.DEFAULT_EGG
        pet.asleep = false
        pet.lightOn = true
        pet.poop = 0
        pet.injured = false
        pet.sick = false
        pet.evolutionPending = false
        pet.hungerTimer = 0
        pet.strengthTimer = 0
        pet.sleepDpSeconds = 0
        pet.wokenUpSeconds = 0
        pet.lateSleep = 0
        pet.dying = false
        pet.dyingSeconds = 0
        pet.deathCount = 0
        pet.weight = 0
        pet.pendulum = false
        pet.cantEvolve = false
        pet.pastEvo.clear()
        pet.poopTimer = 0
        pet.lifeCarry = 0
        pet.life = 0
        // Not in the original reset, but these were initial values on service restart (see KDoc above)
        pet.evoPass = false
        pet.stage1DiseaseTimer = 0
        pet.stage1SleepTimer = 0
        pet.stage1NapRemaining = NAP_SECONDS
        pet.alarmHungerCountdown = 0
        pet.alarmStrengthCountdown = 0
        pet.alarmSleepCountdown = 0
        pet.alarmHungerLag = 0
        pet.alarmStrengthLag = 0
        pet.alarmSleepLag = 0
    }

    /** Original sleepTemp2 initial value 300 (original DigimonService:688): stage-1 nap length */
    const val NAP_SECONDS = 300

    /**
     * State part of the original setDigimon(:5831). Species constants (callCycle, sleeptime, EVOTIME, MaxDP, minGiga…)
     * aren't stored in Pet but read directly from [GameData.species].
     */
    fun setDigimon(pet: Pet, number: Int, data: GameData) {
        val sp = data.species(number)
        pet.stage = sp.stage
        pet.number = sp.number
        if (pet.weight < sp.minGiga) pet.weight = sp.minGiga
        pet.pastEvo[pet.stage] = pet.number
    }

    /**
     * Original setDefault (:1883). Initialization right after evolution.
     * @param jogress original enterJogress: for Jogress evolution, DP 0 and reduced stage 5/6 training bonus.
     */
    fun setDefault(pet: Pet, data: GameData, jogress: Boolean = false) {
        pet.life = 1 + pet.lifeCarry
        pet.hungerTimer = 0
        pet.strengthTimer = 0
        pet.penalty = 0
        pet.deathCount = 0
        pet.penaltySleep -= 1
        if (pet.penaltySleep < 1) pet.penaltySleep = 0
        pet.dp = if (jogress) 0 else data.species(pet.number).maxDp
        pet.wokenUp = false
        pet.alarmHungerActive = false
        pet.alarmStrengthActive = false
        pet.cantEvolve = false
        pet.trainingCount = 0
        pet.lifeCarry = 0
        pet.power += when (pet.stage) {
            1, 2 -> 100L
            3 -> 1000L
            4 -> 1500L
            5 -> if (jogress) 250L else 1000L
            6 -> if (jogress) 1000L else 2000L
            7 -> 1000L
            else -> 0L
        }
        if (MAX_POWER < pet.power) pet.power = MAX_POWER
    }

    /** Training point cap in the original setDefault (:1925) */
    const val MAX_POWER = 9223372036854775800L

    /**
     * State changes of the original evolution2(:1931): setDigimon → setDefault → clear evoPass/D_evolution → special bonuses.
     * State changes are the same regardless of animation (evoPass, lights off).
     */
    fun evolve(pet: Pet, to: Int, data: GameData, jogress: Boolean = false) {
        setDigimon(pet, to, data)
        setDefault(pet, data, jogress)
        pet.evoPass = false
        pet.evolutionPending = false
        // Original DigimonService:2197~2202
        if (195 == to) pet.power += 2500L
        if (233 == to) pet.power += 2000L
    }

    /**
     * Egg hatching (original stage_0 :1236~1302 + evolution() egg branch :3251~3338).
     * @return hatched species number
     */
    fun hatch(pet: Pet, data: GameData): Int {
        // TODO(watch-pedometer): in the original, shaking (M_click) over 100 times as an egg sets D_pendulum = true (:1240).
        //  On the watch, the UI/platform sets pet.pendulum = true when the step count exceeds the target during the egg state.
        val egg = pet.number
        pet.pastEvo[0] = egg
        pet.stage = 1
        val baby = HATCH_TABLE[egg] ?: HATCH_TABLE.getValue(Pet.DEFAULT_EGG)
        // evolution() egg branch: similar to setDefault but different (strength timer = callCycle, no penaltySleep floor, no training bonus)
        setDigimon(pet, baby, data)
        val sp = data.species(baby)
        pet.life = 1 + pet.lifeCarry
        pet.hungerTimer = 0
        pet.strengthTimer = sp.callCycle
        pet.penalty = 0
        pet.deathCount = 0
        pet.penaltySleep -= 1 // no 0 floor here in the original either (stage 1 doesn't use the sleep schedule, so no effect)
        // minGiga = M_giga: weight right after hatching = species minGiga, so not stored separately
        pet.dp = sp.maxDp
        pet.wokenUp = false
        pet.alarmHungerActive = false
        pet.alarmStrengthActive = false
        pet.lifeCarry = 0
        // Initialization after stage_0's evolution() call (:1287~1302)
        pet.poop = 0
        pet.age = 0
        pet.hunger = 0
        pet.strength = 0
        pet.battleWin = 0
        pet.battleTotal = 0
        pet.power = 0
        return baby
    }

    /**
     * Original judgeDigiMemory (:1867). Records Digi-Memories on death or departure at Rookie (3) or later.
     * If there's no record or the training points are higher, replace with a new record (cooldown also reset to 0, as in the original).
     */
    fun judgeDigiMemory(pet: Pet, save: SaveGame) {
        if (2 < pet.stage) {
            val old = save.memories[pet.number]
            if (old == null || old.power < pet.power) {
                save.memories[pet.number] = DigiMemory(cooldownUntilEpoch = 0, power = pet.power)
            }
        }
    }

    /**
     * Death (original DigimonService:964~971, :1377~1385).
     * At Champion (4) or later, D_digitama +1 (cap 100), Digi-Memories record, stage = dead.
     */
    fun die(pet: Pet, save: SaveGame) {
        if (3 < pet.stage) save.digitama += 1
        if (100 < save.digitama) save.digitama = 100
        judgeDigiMemory(pet, save)
        pet.stage = Pet.STAGE_DEAD
        pet.dying = false
        pet.dyingSeconds = 0
        pet.evolutionPending = false
    }

    /**
     * Revive from near death (when M_click > 99 is reached in original stage_1 :1338~1363).
     * The original effect is only D_death = false — D_deathCount stays at 15, so one more care mistake brings near death again.
     *
     * TODO(watch-pedometer): the original required shaking the device over 100 times within 30 s. On the watch, the UI counts screen taps/continuous
     *  crown rotation (or steps) and calls this when the condition is met. The condition check is the UI's job.
     * @return true if revived (false if not near death)
     */
    fun revive(pet: Pet): Boolean {
        if (!pet.dying || pet.isDead) return false
        pet.dying = false
        pet.dyingSeconds = 0
        return true
    }
}
