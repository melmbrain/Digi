package digi.core

import java.time.Instant
import java.time.ZoneId
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class EngineTest {
    private val data = TestAssets.data

    /** UTC midnight (2023-11-14 00:00:00Z) */
    private val day0 = 1_699_920_000L
    private fun at(hour: Int, day: Int = 0) = day0 + day * 86_400L + hour * 3_600L

    /** Hour in UTC */
    private val utc = LocalClock { t -> ((t / 3600) % 24).toInt() }

    private val stay = EvolutionRule { _, _, _ -> EvolutionDecision.Stay }

    private fun rng(seed: Int = 1) = Rng.of(Random(seed))

    /** Greymon (56, Champion, callCycle 3600, bedtime 21:00) — full hunger/strength, ample timers */
    private fun greymon(): Pet = Pet().apply {
        Lifecycle.setDigimon(this, 56, data)
        life = 1
        hunger = 4
        strength = 4
        hungerTimer = 1_000_000
        strengthTimer = 1_000_000
        dp = 84
    }

    private fun slotOf(pet: Pet, from: Long) = PetSlot("a", pet, from)

    private fun SaveGame.run(slot: PetSlot, to: Long, rule: EvolutionRule = stay, r: Rng = rng(), clock: LocalClock = utc) =
        Engine.advance(slot, this, to, clock, r, data, rule)

    @Test
    fun hungerDecrementsOnCallCycle() {
        // Stage 1 (705, callCycle 180)
        val pet = Pet().apply {
            Lifecycle.setDigimon(this, 705, data)
            life = 1
            hunger = 3
            strength = 4
            hungerTimer = 180
            strengthTimer = 1_000_000
        }
        val slot = slotOf(pet, at(12))
        val save = SaveGame()
        save.run(slot, at(12) + 180)
        assertEquals(3, pet.hunger)
        save.run(slot, at(12) + 181)
        assertEquals(2, pet.hunger)
        assertEquals(180, pet.hungerTimer + 1) // refilled to callCycle, then 1 s passed
        save.run(slot, at(12) + 181 + 180)
        assertEquals(1, pet.hunger)
    }

    @Test
    fun hungerOverFourDropsByTwo() {
        val pet = greymon().apply { hunger = 6; hungerTimer = 1 }
        val slot = slotOf(pet, at(12))
        SaveGame().run(slot, at(12) + 2)
        assertEquals(4, pet.hunger)
    }

    @Test
    fun missedHungerCallGivesPenalty() {
        val pet = greymon().apply { hunger = 0; hungerTimer = 1 }
        val start = at(12)
        val slot = slotOf(pet, start)
        val save = SaveGame()
        val ev1 = save.run(slot, start + 601)
        val started = ev1.filterIsInstance<PetEvent.CallStarted>().single()
        assertEquals(CallReason.HUNGER, started.reason)
        assertEquals(start + 3, started.atEpoch)
        assertTrue(ev1.none { it is PetEvent.CallEnded })
        assertTrue(pet.alarmHungerActive)
        assertEquals(0, pet.penalty)

        val ev2 = save.run(slot, start + 602)
        val ended = ev2.filterIsInstance<PetEvent.CallEnded>().single()
        assertTrue(ended.missed)
        assertEquals(start + 602, ended.atEpoch)
        assertEquals(1, pet.penalty)
        assertEquals(1, pet.deathCount)
        assertFalse(pet.alarmHungerActive)
    }

    @Test
    fun answeredCallHasNoPenalty() {
        val pet = greymon().apply { hunger = 0; hungerTimer = 1 }
        val start = at(12)
        val slot = slotOf(pet, start)
        val save = SaveGame()
        save.run(slot, start + 100)
        assertTrue(pet.alarmHungerActive)
        // Feeding (the care code's job): eatcheck → call cleared
        pet.hunger = 1
        pet.alarmHungerActive = false
        save.run(slot, start + 1000)
        assertEquals(0, pet.penalty)
    }

    @Test
    fun strengthCallEndsWhenStrengthRestored() {
        val pet = greymon().apply { strength = 0; strengthTimer = 1 }
        val start = at(12)
        val slot = slotOf(pet, start)
        val save = SaveGame()
        save.run(slot, start + 10)
        assertTrue(pet.alarmStrengthActive)
        pet.strength = 1
        val ev = save.run(slot, start + 11)
        val ended = ev.filterIsInstance<PetEvent.CallEnded>().single()
        assertEquals(CallReason.STRENGTH, ended.reason)
        assertFalse(ended.missed)
        assertEquals(0, pet.penalty)
    }

    @Test
    fun sleepsAndWakesByLocalHour() {
        val pet = greymon().apply { lightOn = false; dp = 10 }
        val slot = slotOf(pet, at(20))
        val save = SaveGame()
        val ev = save.run(slot, at(9, day = 1))
        val slept = ev.filterIsInstance<PetEvent.FellAsleep>().single()
        assertEquals(at(21) + 1, slept.atEpoch) // detected on the 21:00:00 tick → falls asleep on the next tick
        val woke = ev.filterIsInstance<PetEvent.WokeUp>().single()
        assertEquals(at(8, day = 1), woke.atEpoch)
        // Lights were off, so no call/care mistake
        assertTrue(ev.none { it is PetEvent.CallStarted })
        assertEquals(0, pet.penalty)
        assertFalse(pet.asleep)
        assertTrue(pet.lightOn)
        // Slept over 8 hours (28800 s), so DP is full
        assertEquals(84, pet.dp)
    }

    @Test
    fun lightLeftOnWhileAsleepIsPenalty() {
        val pet = greymon()
        val slot = slotOf(pet, at(20))
        val save = SaveGame()
        val ev = save.run(slot, at(23))
        val call = ev.filterIsInstance<PetEvent.CallStarted>().single()
        assertEquals(CallReason.SLEEP, call.reason)
        val end = ev.filterIsInstance<PetEvent.CallEnded>().single { it.reason == CallReason.SLEEP }
        assertTrue(end.missed)
        assertEquals(1800L, end.atEpoch - call.atEpoch + 1) // 1800 - lag(1) s response window
        assertEquals(1, pet.penalty)
        assertEquals(1, pet.penaltySleep)
        assertTrue(pet.asleep)
    }

    @Test
    fun penaltySleepDelaysWakeUp() {
        val pet = greymon().apply { lightOn = false; penaltySleep = 2 }
        val slot = slotOf(pet, at(20))
        val ev = SaveGame().run(slot, at(12, day = 1))
        assertEquals(at(10, day = 1), ev.filterIsInstance<PetEvent.WokeUp>().single().atEpoch)
        assertEquals(1, pet.penaltySleep)
    }

    @Test
    fun poopCadenceStage2Plus() {
        val pet = greymon().apply { weight = 35 }
        val start = at(9)
        val slot = slotOf(pet, start)
        val ev = SaveGame().run(slot, start + 21_602)
        val poops = ev.filterIsInstance<PetEvent.Pooped>()
        assertEquals(listOf(start + 10_802, start + 21_602), poops.map { it.atEpoch })
        assertEquals(listOf(1, 2), poops.map { it.count })
        assertEquals(33, pet.weight)
    }

    @Test
    fun eightPoopsMakeSick() {
        val pet = greymon().apply { poop = 7; poopTimer = 10_800 }
        val slot = slotOf(pet, at(9))
        val ev = SaveGame().run(slot, at(9) + 2)
        assertEquals(8, pet.poop)
        assertTrue(pet.sick)
        assertNotNull(ev.filterIsInstance<PetEvent.GotSick>().singleOrNull())
    }

    @Test
    fun hatchNapAndEvolutionAt3600() {
        val pet = Lifecycle.newEgg(24)
        val start = at(10)
        val slot = slotOf(pet, start)
        var calls = 0
        val rule = EvolutionRule { p, _, _ ->
            calls++
            if (p.stage == 1) EvolutionDecision.Evolve(133) else EvolutionDecision.Stay
        }
        val save = SaveGame()
        val ev = save.run(slot, start + 2 * 3600, rule)
        val hatched = ev.filterIsInstance<PetEvent.Hatched>().single()
        assertEquals(705, hatched.number)
        assertEquals(start + 60, hatched.atEpoch) // starts at life 1, the tick where 60 < life
        // Stage-1 nap: 300 s after 2400 s
        val nap = ev.filterIsInstance<PetEvent.FellAsleep>().first()
        val napEnd = ev.filterIsInstance<PetEvent.WokeUp>().first()
        assertTrue(nap.atEpoch - hatched.atEpoch in 2400L..2405L, "${nap.atEpoch - hatched.atEpoch}")
        assertTrue(napEnd.atEpoch - nap.atEpoch in 300L..302L)
        // Stage-1 sickness (1850 s)
        assertTrue(ev.any { it is PetEvent.GotSick })

        val evo = ev.filterIsInstance<PetEvent.Evolved>().single()
        assertEquals(705, evo.from)
        assertEquals(133, evo.to)
        assertTrue(evo.atEpoch - hatched.atEpoch in 3600L..3603L, "${evo.atEpoch - hatched.atEpoch}")
        assertEquals(1, calls)
        assertEquals(2, pet.stage)
        assertEquals(133, pet.number)
        assertEquals(705, pet.pastEvo[1])
        assertEquals(133, pet.pastEvo[2])
        assertEquals(100L, pet.power)
        assertTrue(evo.skipAnimation) // evolution that passed during catch-up
    }

    @Test
    fun evolutionStayRetriesEveryTick() {
        val pet = Pet().apply { Lifecycle.setDigimon(this, 133, data); life = 43_200; hunger = 4; strength = 4; hungerTimer = 1_000_000; strengthTimer = 1_000_000 }
        var calls = 0
        val rule = EvolutionRule { _, _, _ -> calls++; EvolutionDecision.Stay }
        val slot = slotOf(pet, at(10))
        SaveGame().run(slot, at(10) + 12, rule)
        assertEquals(10, calls) // tick 2: detected (life 43201 > 43200), ticks 3~12: checked every tick (original keeps D_evolution)
        assertTrue(pet.evolutionPending)
    }

    @Test
    fun deathAfterDeathCountOver15() {
        val pet = greymon().apply { deathCount = 16; power = 777 }
        val start = at(12)
        val slot = slotOf(pet, start)
        val save = SaveGame(digitama = 3)
        val ev = save.run(slot, start + 100)
        val dying = ev.filterIsInstance<PetEvent.Dying>().single()
        val died = ev.filterIsInstance<PetEvent.Died>().single()
        assertEquals(start + 1, dying.atEpoch)
        assertEquals(Lifecycle.DYING_WINDOW_SECONDS.toLong(), died.atEpoch - dying.atEpoch)
        assertEquals(56, died.number)
        assertTrue(pet.isDead)
        assertEquals(4, save.digitama)
        assertEquals(777L, save.memories[56]?.power)
        // No further progress after death
        assertTrue(save.run(slot, start + 10_000).isEmpty())
    }

    @Test
    fun reviveDuringDyingWindow() {
        val pet = greymon().apply { deathCount = 16 }
        val start = at(12)
        val slot = slotOf(pet, start)
        val save = SaveGame()
        save.run(slot, start + 10)
        assertTrue(pet.dying)
        assertTrue(Lifecycle.revive(pet))
        save.run(slot, start + 100)
        assertFalse(pet.isDead)
        assertFalse(pet.dying)
        assertEquals(15, pet.deathCount) // stays 15, as in the original
    }

    @Test
    fun clockMovedBackDoesNothing() {
        val pet = greymon()
        val slot = slotOf(pet, at(12))
        val before = Engine.deepCopy(pet)
        assertTrue(SaveGame().run(slot, at(11)).isEmpty())
        assertEquals(at(12), slot.simulatedUntilEpoch)
        assertEquals(before, pet)
    }

    @Test
    fun catchUpCappedAt30Days() {
        val pet = Lifecycle.newEgg(25)
        val start = at(0)
        val slot = slotOf(pet, start)
        val to = start + 40 * 86_400L
        val ev = SaveGame().run(slot, to)
        assertEquals(to, slot.simulatedUntilEpoch)
        assertTrue(ev.all { it.atEpoch <= start + Engine.MAX_CATCH_UP_SECONDS })
        assertTrue(pet.isDead) // dies if neglected for 30 days
    }

    /** Fake rule that uses RNG for evolution checks */
    private val randomRule = EvolutionRule { p, _, r ->
        when (p.stage) {
            1 -> EvolutionDecision.Evolve(if (r.nextBoolean()) 133 else 140)
            2 -> EvolutionDecision.Evolve(listOf(3, 4, 5)[r.nextInt(3)])
            else -> EvolutionDecision.Stay
        }
    }

    private fun normalize(ev: List<PetEvent>) = ev.map { if (it is PetEvent.Evolved) it.copy(skipAnimation = false) else it }

    @Test
    fun catchUpOneJumpEqualsManySmallSteps() {
        val start = at(7)
        val to = start + 3 * 86_400L
        val seoul = ZoneId.of("Asia/Seoul")
        val clock = LocalClock { t -> Instant.ofEpochSecond(t).atZone(seoul).hour }

        val a = slotOf(Lifecycle.newEgg(227), start)
        val saveA = SaveGame()
        val evA = saveA.run(a, to, randomRule, rng(42), clock)

        val b = slotOf(Lifecycle.newEgg(227), start)
        val saveB = SaveGame()
        val rB = rng(42)
        val steps = Random(7)
        val evB = ArrayList<PetEvent>()
        var now = start
        while (now < to) {
            now = minOf(to, now + 1 + steps.nextInt(5000))
            evB += saveB.run(b, now, randomRule, rB, clock)
        }

        assertEquals(a.pet, b.pet)
        assertEquals(saveA, saveB)
        assertEquals(normalize(evA), normalize(evB))
        assertTrue(evA.any { it is PetEvent.Evolved })
    }

    @Test
    fun sevenDaysRunsFast() {
        val seoul = ZoneId.of("Asia/Seoul")
        val clock = LocalClock { t -> Instant.ofEpochSecond(t).atZone(seoul).hour }
        fun runWeek(): Long {
            val pet = greymon().apply { hungerTimer = 3600; strengthTimer = 7200 }
            val slot = slotOf(pet, at(0))
            val save = SaveGame()
            val t0 = System.nanoTime()
            // 7 days = 604,800 ticks. Neglect would kill it, so clear death count/poop every 6 hours to keep it alive
            for (q in 1..28) {
                save.run(slot, at(0) + q * 21_600L, stay, rng(), clock)
                pet.deathCount = 0
                pet.poop = 0
            }
            val ms = (System.nanoTime() - t0) / 1_000_000
            assertFalse(pet.isDead)
            return ms
        }
        runWeek() // JIT warm-up
        val ms = runWeek()
        println("7-day (604,800 ticks) simulation: ${ms}ms")
        assertTrue(ms < 1000, "7-day simulation took ${ms}ms")
    }

    @Test
    fun predictDoesNotMutateAndFindsNextCall() {
        val pet = greymon().apply { hunger = 0; hungerTimer = 100 }
        val slot = slotOf(pet, at(12))
        val save = SaveGame()
        val before = Engine.deepCopy(pet)
        val upcoming = Engine.predictNotifications(slot, save, utc, data, stay, horizonSeconds = 3600)
        val call = upcoming.filterIsInstance<PetEvent.CallStarted>().first()
        assertEquals(CallReason.HUNGER, call.reason)
        assertEquals(at(12) + 102, call.atEpoch)
        assertEquals(before, pet)
        assertEquals(at(12), slot.simulatedUntilEpoch)
    }

    @Test
    fun predictSleepTime() {
        val pet = greymon()
        val slot = slotOf(pet, at(12))
        val ev = Engine.predict(slot, SaveGame(), utc, data, stay, horizonSeconds = 12 * 3600L)
        val sleepCall = ev.filterIsInstance<PetEvent.CallStarted>().first { it.reason == CallReason.SLEEP }
        assertEquals(at(21) + 1, sleepCall.atEpoch)
    }
}
