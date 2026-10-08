package digi.core

import kotlin.random.Random
import kotlinx.serialization.json.Json

/**
 * Time simulation engine (original DigimonService 1-second main loop :888~1110 + hungryStrengthSleep :1118~1197
 * + runDot thread's stage_0/stage_1 state handling :837~866, :1215~1785).
 *
 * The watch app is mostly suspended, so on open it **catches up** from the last simulated time to now in 1-second ticks.
 * The original loop processed "elapsed seconds delta" in bulk; here we always run with delta = 1.
 * So the bulk (do/while) path the original used when resuming after the service stopped naturally matches the original's "real-time" behavior.
 *
 * Order within one tick (same as the original):
 * 1. If evolution is pending, check evolution (original :897)
 * 2. Per-stage handling: call timers, poop timer, stage-1 sickness/nap, evolution time, death count, sleep schedule (:906~1028)
 * 3. Hunger/strength decrease (:1029~1066)
 * 4. life/age increase, stage-1 timers (:1067~1088)
 * 5. If awake, advance hunger/strength/poop timers (:1090~1094)
 * 6. (runDot thread's part) hatching, near-death progression, pooping, sickness confirmation (:837~866)
 */
object Engine {

    /**
     * Maximum time caught up at once: 30 days.
     * If not opened for longer, only the first 30 days are simulated and the rest is discarded (as if the pet was "frozen" in that state).
     * 30 days without care almost certainly means death (unanswered calls → death count), so the outcome barely differs.
     */
    const val MAX_CATCH_UP_SECONDS: Long = 30L * 86_400L

    /** Original M_life cap: at or above this, life/age/stage-1 timers stop increasing (original :1067) */
    const val LIFE_CAP = 8_553_601L

    /** Call response time (original hungryStrengthSleep :1123, :1145) */
    const val CALL_WINDOW = 600

    /** Response time for the asleep-with-lights-on call (original :1178) */
    const val SLEEP_CALL_WINDOW = 1800

    /** Sleeping this long fills DP (original :1179, :1008) */
    const val SLEEP_DP_SECONDS = 28_800

    /** Time until falling asleep again after being woken (original :1180) */
    const val WOKEN_UP_SECONDS = 600

    /**
     * Simulates [slot] up to [toEpoch].
     * - toEpoch ≤ simulatedUntilEpoch (clock went backwards): does nothing and doesn't roll back.
     * - During offline catch-up nobody can answer calls or revive, so near death → death after 30 s.
     * @return events in chronological order. The UI uses them for animation/vibration, the notification scheduler for computing the next call.
     */
    fun advance(
        slot: PetSlot,
        save: SaveGame,
        toEpoch: Long,
        clock: LocalClock,
        rng: Rng,
        data: GameData,
        evolution: EvolutionRule,
    ): List<PetEvent> {
        val from = slot.simulatedUntilEpoch
        if (toEpoch <= from) return emptyList()
        val end = minOf(toEpoch, from + MAX_CATCH_UP_SECONDS)
        val events = ArrayList<PetEvent>()
        Sim(slot.pet, save, clock, rng, data, evolution, events, toEpoch).run(from + 1, end)
        slot.simulatedUntilEpoch = toEpoch
        Dex.recordRaised(save, slot.pet)
        return events
    }

    /**
     * "Dry run" for notification scheduling. Simulates a deep copy of [slot]/[save] for [horizonSeconds] and
     * returns upcoming events (call start, poop, falling asleep, evolution, near death…) with their times. The original is untouched.
     * This predicts assuming the user does nothing, so it must be recomputed when the user acts.
     * Random elements like evolution checks run with the fixed seed [seed].
     */
    fun predict(
        slot: PetSlot,
        save: SaveGame,
        clock: LocalClock,
        data: GameData,
        evolution: EvolutionRule,
        horizonSeconds: Long,
        seed: Int = 0,
    ): List<PetEvent> {
        val copySave = deepCopy(save)
        val copySlot = PetSlot(slot.id, deepCopy(slot.pet), slot.simulatedUntilEpoch)
        val to = slot.simulatedUntilEpoch + horizonSeconds.coerceIn(0, MAX_CATCH_UP_SECONDS)
        return advance(copySlot, copySave, to, clock, Rng.of(Random(seed)), data, evolution)
    }

    /** Only the [predict] events worth a local notification: call start, near death, poop, sickness */
    fun predictNotifications(
        slot: PetSlot,
        save: SaveGame,
        clock: LocalClock,
        data: GameData,
        evolution: EvolutionRule,
        horizonSeconds: Long,
    ): List<PetEvent> = predict(slot, save, clock, data, evolution, horizonSeconds).filter {
        it is PetEvent.CallStarted || it is PetEvent.Dying || it is PetEvent.Pooped || it is PetEvent.GotSick
    }

    private val copyJson = Json { encodeDefaults = true }

    internal fun deepCopy(pet: Pet): Pet = copyJson.decodeFromString(Pet.serializer(), copyJson.encodeToString(Pet.serializer(), pet))
    internal fun deepCopy(save: SaveGame): SaveGame =
        copyJson.decodeFromString(SaveGame.serializer(), copyJson.encodeToString(SaveGame.serializer(), save))
}

/** Simulator for one advance. Modifies [p] instead of the original DigimonService's static fields. */
private class Sim(
    val p: Pet,
    val save: SaveGame,
    val clock: LocalClock,
    val rng: Rng,
    val data: GameData,
    val rule: EvolutionRule,
    val events: MutableList<PetEvent>,
    /** Target time of advance (for deciding whether to skip the evolution animation) */
    val toEpoch: Long,
) {
    // Local hour cache: all time zone offsets are multiples of 15 min (900 s), so recompute only at 900 s boundaries
    private var hourValidUntil = Long.MIN_VALUE
    private var hourValidFrom = Long.MAX_VALUE
    private var cachedHour = 0

    private fun hourAt(t: Long): Int {
        if (t < hourValidFrom || t >= hourValidUntil) {
            cachedHour = clock.hourOf(t)
            val base = t - ((t % 900L) + 900L) % 900L
            hourValidFrom = base
            hourValidUntil = base + 900L
        }
        return cachedHour
    }

    private var speciesNumber = -1
    private var sp: Species = data.species(0)
    private fun species(): Species {
        if (speciesNumber != p.number) {
            speciesNumber = p.number
            sp = data.species(p.number)
        }
        return sp
    }

    /** Original shitting: when the main loop signals poop time, runDot's stage_1 actually poops */
    private var shitting = false
    /** Fell asleep with lights off this tick → ended immediately without a call (no CallEnded emitted) */
    private var silentSleepStart = false
    /** Near death started this tick (no countdown that tick) */
    private var dyingStartedNow = false

    fun run(fromTick: Long, toTick: Long) {
        var t = fromTick
        while (t <= toTick) {
            // Dead, or an egg before selection (life 0): nothing more to advance
            if (p.isDead || (p.stage == 0 && p.life == 0L)) return
            tick(t)
            t++
        }
    }

    private fun emit(e: PetEvent) {
        events.add(e)
    }

    fun tick(t: Long) {
        shitting = false
        silentSleepStart = false
        dyingStartedNow = false

        // 1. Evolution (original :897). Deferred while near death (the original sets D_evolution=false at sequence start, :1329)
        if (p.evolutionPending && !p.dying) evolve(t)
        if (0 > p.dp) p.dp = 0

        // 2. Per-stage handling
        if (1 == p.stage) {
            hungryStrengthSleep(t)
            // Stage-1 poop: 1150 s (original :910)
            if (1150 < p.poopTimer) {
                shitting = true
                if (p.poopTimer > 2300) {
                    do {
                        p.poop += 1
                        p.poopTimer -= 1150
                    } while (1150 < p.poopTimer)
                } else {
                    p.poopTimer -= 1150
                }
            }
            // Stage-1 periodic sickness (original :921)
            if (1850 < p.stage1DiseaseTimer) {
                p.stage1DiseaseTimer = 0
                p.alarmDisease = true
            }
            // Stage-1 nap (original :925)
            if (2400 < p.stage1SleepTimer) {
                p.stage1SleepTimer = 0
                p.alarmSleep = true
            }
            // Stage-1 evolution: life > 3600 (original :929)
            if (p.life > 3600) {
                p.lifeCarry = p.life - 3600
                if (5 < p.lifeCarry) p.evoPass = true
                p.evolutionPending = true
            }
        } else if (1 < p.stage && Pet.STAGE_DEAD != p.stage) {
            val s = species()
            // Evolution time (original :937)
            if (p.life > s.life) {
                p.lifeCarry = p.life - s.life
                if (5 < p.lifeCarry) p.evoPass = true
                p.evolutionPending = true
            }
            hungryStrengthSleep(t)
            // Stage 2+ poop: 10800 s (original :945)
            if (10800 < p.poopTimer) {
                shitting = true
                if (p.poopTimer > 21600) {
                    do {
                        p.poop += 1
                        p.poopTimer -= 10800
                        if (7 < p.poop) {
                            p.poop = 8
                            p.alarmDisease = true
                            p.deathCount += 1
                        }
                    } while (10800 < p.poopTimer)
                } else {
                    p.poopTimer -= 10800
                }
            }
            // Death count (original :962). delta is always 1, so there's no "stopped for over 60 s → instant death" path; goes to near death.
            if (15 < p.deathCount && Pet.STAGE_DEAD != p.stage) {
                p.deathCount = 15
                startDying(t)
            }
            sleepSchedule(t, s)
        }

        // 3. Hunger/strength decrease (original :1029)
        if (p.stage != 0 && Pet.STAGE_DEAD != p.stage && !p.asleep) {
            val cycle = species().callCycle
            if (1 > p.hungerTimer) {
                do {
                    if (4 < p.hunger) p.hunger -= 2 else p.hunger -= 1
                    p.hungerTimer += cycle
                } while (p.hungerTimer < 0 && cycle > 0)
                if (p.hunger < 0) {
                    if (-1 != p.hunger) {
                        p.penalty += -p.hunger
                        if (1 != p.stage) p.deathCount += -p.hunger
                    } else {
                        p.alarmHunger = true
                        p.alarmHungerLag = 1
                    }
                    p.hunger = 0
                }
            }
            if (1 > p.strengthTimer) {
                do {
                    p.strength -= 1
                    p.strengthTimer += cycle * 2
                } while (p.strengthTimer < 0 && cycle > 0)
                if (p.strength < 0) {
                    if (-1 != p.strength) {
                        p.penalty += -p.strength
                        if (1 != p.stage) p.deathCount += -p.strength
                    } else {
                        p.alarmStrength = true
                        p.alarmStrengthLag = 1
                    }
                    p.strength = 0
                }
            }
        }

        // 4. life / age (original :1067)
        if (Engine.LIFE_CAP > p.life && 0L != p.life) {
            p.life += 1
            p.ageSeconds += 1
            if (1 == p.stage) {
                p.stage1DiseaseTimer += 1
                p.stage1SleepTimer += 1
                if (p.asleep) {
                    p.stage1NapRemaining -= 1
                    if (p.stage1NapRemaining < 0) {
                        p.asleep = false
                        emit(PetEvent.WokeUp(t))
                    }
                }
            }
            if (86400 < p.ageSeconds) {
                p.age += 1
                p.ageSeconds -= 86400
                if (99 < p.age) p.age = 99
            }
        }

        // 5. Advance timers only while awake (original :1090)
        if (!p.asleep) {
            p.hungerTimer -= 1
            p.strengthTimer -= 1
            p.poopTimer += 1
        }

        // 6. runDot thread's part (original :846~866)
        if (p.stage == 0) {
            // stage_0: hatching (original :1236)
            if (Lifecycle.HATCH_LIFE < p.life) {
                val baby = Lifecycle.hatch(p, data)
                emit(PetEvent.Hatched(t, baby))
            }
        } else if (Pet.STAGE_DEAD != p.stage) {
            if (p.dying && !dyingStartedNow) {
                // stage_1 death sequence (original :1328). Revive only via Lifecycle.revive (UI input)
                p.dyingSeconds -= 1
                if (p.dyingSeconds <= 0) {
                    val number = p.number
                    Lifecycle.die(p, save)
                    emit(PetEvent.Died(t, number))
                    return
                }
            }
            if (shitting) poop(t)
        }
        if (Pet.STAGE_DEAD != p.stage && p.alarmDisease) {
            p.alarmDisease = false
            if (!p.sick) emit(PetEvent.GotSick(t))
            p.sick = true
        }
    }

    /** stage_1 pooping (original :1679~1785). Lights on/off differ only in animation; state changes are the same. */
    private fun poop(t: Long) {
        val s = species()
        p.poop += 1
        if (8 < p.poop) p.poop = 8 // the original had no cap (screen draws 8 or more the same)
        if (p.weight > s.minGiga) p.weight -= 1
        emit(PetEvent.Pooped(t, p.poop))
        if (7 < p.poop) {
            p.alarmDisease = true
            if (s.life < p.life) startDying(t)
        }
    }

    private fun startDying(t: Long) {
        if (p.dying) return
        p.dying = true
        p.dyingSeconds = Lifecycle.DYING_WINDOW_SECONDS
        p.evolutionPending = false
        dyingStartedNow = true
        emit(PetEvent.Dying(t))
    }

    /** Original evolution(number) → evolution2 (:897, :1931). The decision is delegated to [rule]. */
    private fun evolve(t: Long) {
        val from = p.number
        val wasCant = p.cantEvolve
        when (val d = rule.decide(p, save, rng)) {
            is EvolutionDecision.Evolve -> {
                // Besides the original evoPass (evolution time passed by over 5 s), also recommend skipping the animation for past evolutions during catch-up
                val skip = p.evoPass || (toEpoch - t > 5)
                Lifecycle.evolve(p, d.to, data)
                emit(PetEvent.Evolved(t, from, d.to, skip))
            }
            EvolutionDecision.Stay -> {
                // The original also leaves D_evolution set and re-checks on the next tick
                if (!wasCant && p.cantEvolve) emit(PetEvent.EvolutionFailed(t))
            }
        }
    }

    /** Original hungryStrengthSleep (:1118~1197). Emits events instead of sounds (alarm0/alarm1). */
    private fun hungryStrengthSleep(t: Long) {
        if (p.alarmHunger) {
            emit(PetEvent.CallStarted(t, CallReason.HUNGER))
            p.alarmHunger = false
            p.alarmHungerActive = true
            p.alarmHungerCountdown = Engine.CALL_WINDOW - p.alarmHungerLag
        }
        if (p.alarmHungerActive) {
            p.alarmHungerCountdown -= 1
            if (p.alarmHungerCountdown < 0 || p.alarmSleepActive) {
                p.alarmHungerActive = false
                emit(PetEvent.CallEnded(t, CallReason.HUNGER, missed = true))
                p.penalty += 1
                p.deathCount += 1
            }
            // The original eatcheck (ate food) handling belongs to the care code: feeding sets alarmHungerActive = false
            p.alarmHungerLag = 0
        }
        if (p.alarmStrength) {
            emit(PetEvent.CallStarted(t, CallReason.STRENGTH))
            p.alarmStrength = false
            p.alarmStrengthActive = true
            p.alarmStrengthCountdown = Engine.CALL_WINDOW - p.alarmStrengthLag
        }
        if (p.alarmStrengthActive) {
            p.alarmStrengthCountdown -= 1
            if (p.alarmStrengthCountdown < 0 || p.alarmSleepActive) {
                p.alarmStrengthActive = false
                emit(PetEvent.CallEnded(t, CallReason.STRENGTH, missed = true))
                p.penalty += 1
                p.deathCount += 1
            }
            if (p.alarmStrengthActive && p.strength > 0) {
                p.alarmStrengthActive = false
                emit(PetEvent.CallEnded(t, CallReason.STRENGTH, missed = false))
            }
            p.alarmStrengthLag = 0
        }
        if (p.alarmSleep) {
            // Call (notify) only if lights are on. If off, falls asleep quietly
            if (p.lightOn) emit(PetEvent.CallStarted(t, CallReason.SLEEP)) else silentSleepStart = true
            p.alarmSleep = false
            p.alarmSleepActive = true
            p.asleep = true
            emit(PetEvent.FellAsleep(t))
            // In the original, the stage-1 nap timer and the stage 2+ delay are the same variable (sleepTemp)
            val lag = if (1 == p.stage) p.stage1SleepTimer else p.alarmSleepLag
            p.alarmSleepCountdown = Engine.SLEEP_CALL_WINDOW - lag
            p.sleepDpSeconds = Engine.SLEEP_DP_SECONDS
            p.wokenUpSeconds = Engine.WOKEN_UP_SECONDS
            p.wokenUp = false
            // The original sleepTemp2 was never refilled after its static initial value 300 (same here, since stage 1 naps only once)
            if (1 == p.stage) p.stage1NapRemaining = Lifecycle.NAP_SECONDS
        }
        if (p.alarmSleepActive) {
            p.alarmSleepCountdown -= 1
            if (p.alarmSleepCountdown < 0) {
                p.alarmSleepActive = false
                emit(PetEvent.CallEnded(t, CallReason.SLEEP, missed = true))
                p.penalty += 1
                p.penaltySleep += 1
            }
            if (!p.lightOn) {
                if (p.alarmSleepActive && !silentSleepStart) emit(PetEvent.CallEnded(t, CallReason.SLEEP, missed = false))
                p.alarmSleepActive = false
                p.wokenUp = false
            }
        }
    }

    /** Stage 2+ sleep schedule (original :982~1027) */
    private fun sleepSchedule(t: Long, s: Species) {
        if (p.alarmSleep || p.alarmSleepActive) return
        if (!p.asleep) {
            if (5 < p.penaltySleep) {
                p.penaltySleep = 6
                p.lateSleep = 6
            } else {
                p.lateSleep = p.penaltySleep
            }
            if (!p.wokenUp) {
                val hour = hourAt(t)
                if (s.sleeptime <= hour || p.lateSleep + 8 > hour) {
                    p.alarmSleepLag = 1
                    p.alarmSleep = true
                }
            } else if (p.wokenUpSeconds < 0) {
                p.alarmSleepLag = 1
                p.alarmSleep = true
            } else {
                p.wokenUpSeconds -= 1
            }
        } else {
            if (p.sleepDpSeconds > 0) {
                p.sleepDpSeconds -= 1
            } else {
                p.dp = s.maxDp
                p.sleepDpSeconds = Engine.SLEEP_DP_SECONDS
            }
            val hour = hourAt(t)
            if (s.sleeptime > hour && p.lateSleep + 8 <= hour) {
                // The D_alarmSleep2 branch at original :1012 can never run due to this block's condition (!D_alarmSleep2), so omitted
                p.penaltySleep -= 1
                if (1 > p.penaltySleep) p.penaltySleep = 0
                p.lightOn = true
                p.asleep = false
                emit(PetEvent.WokeUp(t))
            }
        }
    }
}
