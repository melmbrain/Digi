package digi.core

import kotlinx.serialization.Serializable

/**
 * Full state of one Digimon.
 *
 * Ported from the original DigimonService's static fields. Original names are noted in each field's comment
 * (the original serialized 56 entries to the save file "system", DigimonService.saveOrload:2464).
 *
 * The original assumed the service stayed alive and didn't save some timers/flags, but
 * the watch app is terminated frequently, so every value needed for simulation is kept here.
 */
@Serializable
data class Pet(
    // ── Identity ─────────────────────────────────────
    /** M_number */
    var number: Int = DEFAULT_EGG,
    /** D_stage: 0 egg, 1~10 stage, [STAGE_DEAD] dead */
    var stage: Int = 0,
    /** pastEvo: stage → species number at that stage (for branch checks) */
    var pastEvo: MutableMap<Int, Int> = mutableMapOf(),

    // ── Basic stats ────────────────────────────────
    /** M_life: time lived in the current form (seconds). 0 means egg not yet hatched */
    var life: Long = 0,
    /** M_year: age (days) */
    var age: Int = 0,
    /** D_yearCount: accumulated seconds until age +1 */
    var ageSeconds: Int = 0,
    /** M_giga: weight */
    var weight: Int = 0,
    /** M_hungry: hunger hearts */
    var hunger: Int = 0,
    /** M_strength: strength hearts 0~4 */
    var strength: Int = 0,
    /** M_dp */
    var dp: Int = 0,
    /** D_eat: protein counter (DP+2 every 4th) */
    var proteinCount: Int = 0,
    /** M_shit: poop 0~8 */
    var poop: Int = 0,
    /** M_money */
    var money: Int = 0,

    // ── Record / Training ──────────────────────────────
    /** M_battleWin */
    var battleWin: Int = 0,
    /** M_battleTotal */
    var battleTotal: Int = 0,
    /** M_tranning0: training points = battle power */
    var power: Long = 0,
    /** D_tranningCount: times trained in the current form (evolution branching) */
    var trainingCount: Int = 0,

    // ── Care mistakes / Death ─────────────────────────
    /** D_penalty: care mistakes (evolution branching) */
    var penalty: Int = 0,
    /** D_penaltySleep: 0~6, wake-up delay */
    var penaltySleep: Int = 0,
    /** D_lateSleep */
    var lateSleep: Int = 0,
    /** D_deathCount: death when over 15 */
    var deathCount: Int = 0,
    /** D_death: near-death (revive chance) state */
    var dying: Boolean = false,

    // ── State flags ──────────────────────────────
    /** D_disease */
    var sick: Boolean = false,
    /** D_kega */
    var injured: Boolean = false,
    /** D_sleep */
    var asleep: Boolean = false,
    /** D_light */
    var lightOn: Boolean = true,
    /** D_drool: awake after being woken from sleep */
    var wokenUp: Boolean = false,
    /** D_droolCount: seconds left until falling asleep again after being woken */
    var wokenUpSeconds: Int = 0,
    /** D_sleepDp: sleeping this long fills DP */
    var sleepDpSeconds: Int = 0,
    /** D_evolution: handle evolution on the next tick */
    var evolutionPending: Boolean = false,
    /** D_cantEvo: advanceEvo/ultEvo check already used */
    var cantEvolve: Boolean = false,
    /** D_pendulum: pendulum bonus achieved during egg state (watch: step count) */
    var pendulum: Boolean = false,
    /** lucemon / impmon: forced branch at Rookie after a barcode battle special encounter */
    var lucemonRoute: Boolean = false,
    var impmonRoute: Boolean = false,
    /** evoPass: skip the animation if evolution time was passed by over 5 s */
    var evoPass: Boolean = false,
    /** lifeTemp: seconds past evolution time (carried over to the next form's life) */
    var lifeCarry: Long = 0,

    // ── Call (alarm) timers ────────────────────────
    /** D_alarmHungry / D_alarmHungry2 / countDownH / hungryTemp */
    var alarmHunger: Boolean = false,
    var alarmHungerActive: Boolean = false,
    var alarmHungerCountdown: Int = 0,
    var alarmHungerLag: Int = 0,
    /** D_alarmStrength / D_alarmStrength2 / countDownS / strengthTemp */
    var alarmStrength: Boolean = false,
    var alarmStrengthActive: Boolean = false,
    var alarmStrengthCountdown: Int = 0,
    var alarmStrengthLag: Int = 0,
    /** D_alarmSleep / D_alarmSleep2 / countDownSl / sleepTemp */
    var alarmSleep: Boolean = false,
    var alarmSleepActive: Boolean = false,
    var alarmSleepCountdown: Int = 0,
    var alarmSleepLag: Int = 0,
    /** D_alarmDisease (stage-1 periodic sickness) */
    var alarmDisease: Boolean = false,

    // ── Periodic timers ──────────────────────────────
    /** D_hungryCount: hunger decreases when it reaches 0 or below */
    var hungerTimer: Int = 0,
    /** D_strengthCount */
    var strengthTimer: Int = 0,
    /** shitTimer (the original saved it separately in the "ETC" file) */
    var poopTimer: Int = 0,
    /** diseaseTemp: stage-1 sickness interval */
    var stage1DiseaseTimer: Int = 0,
    /** sleepTemp: stage-1 nap interval */
    var stage1SleepTimer: Int = 0,
    /** sleepTemp2: stage-1 nap time remaining */
    var stage1NapRemaining: Int = 0,
    /** Seconds left in the near-death animation (original stage_1 death sequence ≈25 s) */
    var dyingSeconds: Int = 0,
) {
    val isEgg: Boolean get() = stage == 0
    val isDead: Boolean get() = stage == STAGE_DEAD

    companion object {
        const val STAGE_DEAD = 100
        /** setEgg(24): basic egg */
        const val DEFAULT_EGG = 24
    }
}

/** One Digi-Memories entry (original DigiMemories: countDown, tranning) */
@Serializable
data class DigiMemory(
    /** Seconds remaining until next usable time (12-hour cooldown) */
    var cooldownUntilEpoch: Long = 0,
    /** Best training points while that species */
    var power: Long = 0,
)

/** Full save data for one device. Up to 3 pets + player-wide records. */
@Serializable
data class SaveGame(
    val pets: MutableList<PetSlot> = mutableListOf(),
    /** dm file: species number → record */
    val memories: MutableMap<Int, DigiMemory> = mutableMapOf(),
    /** BCD file: barcode string → last battle time (epoch seconds) */
    val barcodeCooldowns: MutableMap<String, Long> = mutableMapOf(),
    /** D_digitama: number of deaths at Champion or later (per pet in the original; player-wide with multiple pets) */
    var digitama: Int = 0,
    val settings: Settings = Settings(),
    /** Digidex: species raised directly (new) */
    val raised: MutableSet<Int> = mutableSetOf(),
    /** Digidex: species met in battle (new) */
    val seen: MutableSet<Int> = mutableSetOf(),
    /** Last viewed pet slot (reopening the app starts from this pet) */
    var currentSlotId: String? = null,
    /** Pedometer (new): last raw step-counter reading (-1 = not read yet). The counter keeps counting while the app is closed */
    var stepCounterLast: Long = -1,
    /** Pedometer: steps left until the next random encounter (0 = pick a new distance) */
    var stepsToEncounter: Int = 0,
    /** Pedometer: wild opponents met while walking (species numbers), waiting in Battle menu → WILD to be picked, up to [MAX_ENCOUNTERS] */
    val encounters: MutableList<Int> = mutableListOf(),
    /** Pedometer: mileage points ([STEPS_PER_MILE] steps each), spent in Training → MILES, up to [MAX_MILES] */
    var miles: Int = 0,
    /** Pedometer: steps not yet turned into a mile */
    var mileSteps: Int = 0,
) {
    companion object {
        const val MAX_PETS = 3
        const val MAX_ENCOUNTERS = 9
        const val STEPS_PER_MILE = 10
        const val MAX_MILES = 9_999
    }
}

/** One pet + the last simulated time */
@Serializable
data class PetSlot(
    val id: String,
    var pet: Pet,
    /** Last time Engine.advance was run (game epoch seconds, see [clockOffsetSeconds]) */
    var simulatedUntilEpoch: Long,
    /**
     * New: how far this pet's clock runs ahead of real time (seconds), added by the C-button speed hack.
     * Game time = real time + offset; time-of-day rules (bedtime) follow game time, like the hacked Pendulum's clock.
     */
    var clockOffsetSeconds: Long = 0,
) {
    /** This pet's game time (epoch seconds) at real time [nowMillis] */
    fun gameEpoch(nowMillis: Long): Long = nowMillis / 1000 + clockOffsetSeconds
}

@Serializable
data class Settings(
    /** f24ps: sound effects */
    var sound: Boolean = false,
    /** Vibration (buttons, calls, animations) */
    var haptics: Boolean = true,
    /** Call notifications (when the app is closed: hunger, strength, lights off, etc.) */
    var alarms: Boolean = true,
    /** 0 = dark default, 1~9 = original gbg0~gbg8 */
    var theme: Int = 0,
    /**
     * Time (seconds) without input in a menu before returning to the default screen. The original was fixed at 10 s (countDown).
     * Options: off (0), 5, 10, 15, 20, 25, 30 (user decision)
     */
    var menuTimeoutSeconds: Int = 10,
    /** New: C-button speed hack (the classic Pendulum trick). On the home screen with no icon selected, C fast-forwards time */
    var speedHack: Boolean = false,
) {
    /** For the settings screen: cycles off (0) → 5 → 10 → … → 30 → off */
    fun nextMenuTimeout(): Int = when (menuTimeoutSeconds) {
        0 -> MIN_MENU_TIMEOUT
        MAX_MENU_TIMEOUT -> 0
        else -> menuTimeoutSeconds + MENU_TIMEOUT_STEP
    }

    fun previousMenuTimeout(): Int = when (menuTimeoutSeconds) {
        0 -> MAX_MENU_TIMEOUT
        MIN_MENU_TIMEOUT -> 0
        else -> menuTimeoutSeconds - MENU_TIMEOUT_STEP
    }

    companion object {
        const val MENU_TIMEOUT_STEP = 5
        const val MIN_MENU_TIMEOUT = 5
        const val MAX_MENU_TIMEOUT = 30
    }
}
