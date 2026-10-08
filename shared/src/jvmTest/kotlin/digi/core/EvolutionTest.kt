package digi.core

import digi.core.EvolutionDecision.Evolve
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.test.fail

/** Fake RNG that returns preset values in order. Records the bounds it was called with. */
private class FakeRng(vararg values: Int) : Rng {
    private val queue = ArrayDeque(values.toList())
    val bounds = mutableListOf<Int>()
    override fun nextInt(bound: Int): Int {
        bounds += bound
        return queue.removeFirstOrNull() ?: fail("more RNG calls than expected")
    }
    override fun nextBoolean(): Boolean = fail("nextBoolean is not used")
}

class EvolutionTest {
    private val data = TestAssets.data
    private val rule = OriginalEvolution

    private fun pet(number: Int, vararg past: Pair<Int, Int>, init: Pet.() -> Unit = {}) =
        Pet(number = number, stage = data.species(number).stage, pastEvo = mutableMapOf(*past)).apply(init)

    private fun decide(p: Pet, save: SaveGame = SaveGame(), rng: Rng = FakeRng()) = rule.decide(p, save, rng)

    // ── In-Training I → II (original :3341) ────────────────────────

    @Test
    fun stage1UsesTrainingCount() {
        fun at(t: Int) = decide(pet(705, 0 to 24) { trainingCount = t })
        assertEquals(Evolve(133), at(6))
        assertEquals(Evolve(90), at(5))
        assertEquals(Evolve(90), at(3))
        assertEquals(Evolve(726), at(2))
        assertEquals(Evolve(726), at(0))
    }

    @Test
    fun eggsHatch() {
        assertEquals(705, rule.hatchTarget(24))
        assertEquals(110, rule.hatchTarget(25))
        assertEquals(321, rule.hatchTarget(227))
        assertEquals(218, rule.hatchTarget(228))
        assertEquals(705, rule.hatchTarget(736))
        assertEquals(null, rule.hatchTarget(705))
        listOf(24, 25, 227, 228, 736).forEach {
            assertEquals(0, data.species(it).stage)
            assertEquals(1, data.species(rule.hatchTarget(it)!!).stage)
            assertEquals(Evolve(rule.hatchTarget(it)!!), decide(pet(it)))
        }
    }

    // ── rookieEvo (original :5757) ───────────────────────────

    @Test
    fun rookieEvoPenaltyThresholds() {
        fun at(p: Int) = decide(pet(90) { penalty = p })
        assertEquals(Evolve(91), at(0))
        assertEquals(Evolve(91), at(2))
        assertEquals(Evolve(92), at(3))
        assertEquals(Evolve(92), at(5))
        assertEquals(Evolve(305), at(6))
        assertEquals(Evolve(305), at(20))
    }

    @Test
    fun lucemonAndImpmonOverrideRookie() {
        val p = pet(90) { lucemonRoute = true; impmonRoute = true; penalty = 10 }
        assertEquals(Evolve(233), decide(p))
        assertFalse(p.lucemonRoute)
        assertTrue(p.impmonRoute, "lucemon is used first and impmon remains (original order)")
        val q = pet(90) { impmonRoute = true }
        assertEquals(Evolve(194), decide(q))
        assertFalse(q.impmonRoute)
    }

    @Test
    fun koromonFromDigitama736IgnoresLucemon() {
        // Original :3389 — Koromon from egg 736 doesn't go through rookieEvo
        val p = pet(133, 0 to 736) { trainingCount = 6; lucemonRoute = true }
        assertEquals(Evolve(721), decide(p))
        assertTrue(p.lucemonRoute)
        assertEquals(Evolve(77), decide(pet(133, 0 to 736) { trainingCount = 5 }))
        assertEquals(Evolve(77), decide(pet(133, 0 to 24)))
        // Nothing happens unless from egg 24/736
        assertEquals(EvolutionDecision.Stay, decide(pet(133, 0 to 25)))
        assertEquals(EvolutionDecision.Stay, decide(pet(133)))
    }

    // ── champEvo (original :5780): 24 < training, 4 > care mistakes ─────

    @Test
    fun champEvoThresholds() {
        fun at(t: Int, p: Int) = decide(pet(77, 0 to 24, 3 to 77) { trainingCount = t; penalty = p })
        assertEquals(Evolve(56), at(25, 3))
        assertEquals(Evolve(34), at(25, 4))
        assertEquals(Evolve(135), at(24, 3))
        assertEquals(Evolve(137), at(24, 4))
        assertEquals(Evolve(135), at(0, 0))
        // Agumon from egg 736 → Agumon (Hakase)
        assertEquals(Evolve(720), decide(pet(77, 0 to 736)))
    }

    // ── perfectEvo / ultiEvo + advanceEvo ────────────────

    @Test
    fun perfectEvoThresholds() {
        // Greymon (from Agumon): after advanceEvo succeeds, perfectEvo(62, 41, 172, 139)
        fun at(total: Int, p: Int): EvolutionDecision {
            val pet = pet(56, 3 to 77) { battleTotal = total; battleWin = total; penalty = p }
            return decide(pet, rng = FakeRng(0))
        }
        assertEquals(Evolve(62), at(40, 3))
        assertEquals(Evolve(41), at(40, 4))
        assertEquals(Evolve(172), at(39, 3))
        assertEquals(Evolve(139), at(39, 4))
    }

    @Test
    fun ultiEvoThresholds() {
        fun at(total: Int, p: Int): EvolutionDecision {
            val pet = pet(62, 3 to 77) { battleTotal = total; battleWin = total; penalty = p }
            return decide(pet, rng = FakeRng(0))
        }
        assertEquals(Evolve(69), at(80, 2))
        assertEquals(Evolve(183), at(80, 3))
        assertEquals(Evolve(691), at(79, 2))
        assertEquals(Evolve(189), at(79, 3))
    }

    @Test
    fun pastEvoSelectsBranch() {
        // Greymon: from Agumon (77) / from Palmon…(348) / otherwise → no evolution (original :3603)
        val a = pet(56, 3 to 348) { battleTotal = 40; battleWin = 40 }
        assertEquals(Evolve(350), decide(a, rng = FakeRng(0)))
        val other = pet(56, 3 to 5) { battleTotal = 40; battleWin = 40 }
        val rng = FakeRng()
        assertEquals(EvolutionDecision.Stay, decide(other, rng = rng))
        assertTrue(rng.bounds.isEmpty(), "on pastEvo mismatch, advanceEvo is not rolled (short-circuit)")
        assertFalse(other.cantEvolve)
        assertEquals(0, other.deathCount)
    }

    @Test
    fun advanceEvoNeeds30BattlesAndDoesNotConsume() {
        val p = pet(6) { battleTotal = 29; battleWin = 29 }
        val rng = FakeRng()
        assertEquals(EvolutionDecision.Stay, decide(p, rng = rng))
        assertTrue(rng.bounds.isEmpty())
        assertFalse(p.cantEvolve)
        assertEquals(0, p.deathCount)
    }

    @Test
    fun advanceEvoFailureConsumesAndSetsDeathCount() {
        val p = pet(6) { battleTotal = 30; battleWin = 30 }  // win rate 100% → 60
        val rng = FakeRng(60)
        assertEquals(EvolutionDecision.Stay, decide(p, rng = rng))
        assertEquals(listOf(100), rng.bounds)
        assertTrue(p.cantEvolve)
        assertEquals(15, p.deathCount)
        // The second check isn't even rolled
        val rng2 = FakeRng()
        assertEquals(EvolutionDecision.Stay, decide(p, rng = rng2))
        assertTrue(rng2.bounds.isEmpty())
    }

    @Test
    fun advanceEvoSuccessAlsoSetsFlags() {
        val p = pet(6) { battleTotal = 30; battleWin = 30 }
        assertEquals(Evolve(101), decide(p, rng = FakeRng(59)))
        assertTrue(p.cantEvolve)
        assertEquals(15, p.deathCount)
    }

    @Test
    fun advanceEvoProbability() {
        fun rate(win: Int, total: Int, digitama: Int = 0, pendulum: Boolean = false): Int {
            // probability = max value for which rand(100) < rate is true + 1
            var r = 0
            while (r < 100) {
                val p = pet(6) { battleWin = win; battleTotal = total; this.pendulum = pendulum }
                if (!OriginalEvolution.advanceEvo(p, SaveGame(digitama = digitama), FakeRng(r))) break
                r++
            }
            return r
        }
        assertEquals(60, rate(30, 30))
        assertEquals(50, rate(80, 100))
        assertEquals(40, rate(79, 100))
        assertEquals(40, rate(70, 100))
        assertEquals(20, rate(69, 100))
        assertEquals(20, rate(40, 100))
        assertEquals(0, rate(39, 100))
        assertEquals(50, rate(24, 30))   // 0.8f*100f = 80
        assertEquals(40, rate(21, 30))   // 70
        assertEquals(10, rate(0, 30, digitama = 1))
        assertEquals(20, rate(0, 30, digitama = 5))
        assertEquals(30, rate(0, 30, digitama = 10))
        assertEquals(10, rate(0, 30, pendulum = true))
        assertEquals(100, rate(30, 30, digitama = 100, pendulum = true))  // 60+30+10, no AndroGochi +10
        assertEquals(90, rate(30, 30, digitama = 9, pendulum = true))
    }

    @Test
    fun battleRateUsesFloatDivision() {
        // jadx's normal output looked like integer division, but the bytecode is float (original :5911)
        assertEquals(50, OriginalEvolution.battleRate(Pet(battleWin = 99, battleTotal = 100)))
        assertEquals(20, OriginalEvolution.battleRate(Pet(battleWin = 1, battleTotal = 2)))
        assertEquals(60, OriginalEvolution.battleRate(Pet(battleWin = 3, battleTotal = 3)))
    }

    @Test
    fun ultEvoRequires100BattlesAndPenaltyAtMost1() {
        // Satanmon… 199 → 200 (original :5678)
        val ok = pet(199) { battleTotal = 100; penalty = 1 }
        assertEquals(Evolve(200), decide(ok))
        assertTrue(ok.cantEvolve)
        assertEquals(15, ok.deathCount)
        assertEquals(EvolutionDecision.Stay, decide(pet(199) { battleTotal = 99; penalty = 0 }))
        assertEquals(EvolutionDecision.Stay, decide(pet(199) { battleTotal = 100; penalty = 2 }))
        val used = pet(199) { battleTotal = 200; cantEvolve = true }
        assertEquals(EvolutionDecision.Stay, decide(used))
        assertEquals(0, used.deathCount)
    }

    @Test
    fun lucemonLineFallsBackWhenAdvanceFails() {
        // Lucemon: advanceEvo success → 234, failure (or under 30 battles) → 414 (original :5684)
        assertEquals(Evolve(234), decide(pet(233) { battleTotal = 30; battleWin = 30 }, rng = FakeRng(0)))
        assertEquals(Evolve(414), decide(pet(233) { battleTotal = 30; battleWin = 30 }, rng = FakeRng(99)))
        assertEquals(Evolve(414), decide(pet(233)))
    }

    @Test
    fun metalTyranomonOnlyContinuesFromTyranomonLines() {
        // Original :4660 — MetalTyrannomon evolves only when pastEvo[4] is Tyrannomon (135)/DarkTyrannomon (165).
        // MetalTyrannomon coming from Greymon (56) etc. is a blocked path in the original too (differs from fan charts).
        val stuck = pet(172, 3 to 77, 4 to 56) { battleTotal = 80; battleWin = 80 }
        val rng = FakeRng()
        assertEquals(EvolutionDecision.Stay, decide(stuck, rng = rng))
        assertTrue(rng.bounds.isEmpty())
        assertEquals(Evolve(691), decide(pet(172, 3 to 77, 4 to 135) { battleTotal = 79; battleWin = 79 }, rng = FakeRng(0)))
        assertEquals(Evolve(71), decide(pet(172, 4 to 165) { battleTotal = 80; battleWin = 80 }, rng = FakeRng(0)))
    }

    @Test
    fun unknownSpeciesStays() {
        assertEquals(EvolutionDecision.Stay, decide(pet(69)))  // WarGreymon: final
    }

    // ── Full path ───────────────────────────────────────

    /** Mimics the engine's job: species replacement + pastEvo record + per-form counter reset */
    private fun Pet.becomes(to: Int) {
        number = to
        stage = data.species(to).stage
        pastEvo[stage] = to
        trainingCount = 0
        penalty = 0
        cantEvolve = false
    }

    @Test
    fun agumonLineToWarGreymon() {
        val p = Pet(number = 24, stage = 0)
        p.pastEvo[0] = 24
        val chain = mutableListOf<Int>()
        fun step(rng: Rng = FakeRng()) {
            val d = rule.decide(p, SaveGame(), rng)
            val to = (d as? Evolve)?.to ?: fail("did not evolve: ${p.number}")
            chain += to
            p.becomes(to)
        }
        step()                                   // egg → Botamon
        p.trainingCount = 6; step()              // → Koromon
        p.penalty = 0; step()                    // → Agumon
        p.trainingCount = 25; step()             // → Greymon
        p.battleTotal = 40; p.battleWin = 40; step(FakeRng(0))   // → MetalGreymon
        p.battleTotal = 80; p.battleWin = 80; step(FakeRng(0))   // → WarGreymon
        assertEquals(listOf(705, 133, 77, 56, 62, 69), chain)
        assertTrue(data.species(56).name.isNotEmpty())
        assertEquals(mapOf(0 to 24, 1 to 705, 2 to 133, 3 to 77, 4 to 56, 5 to 62, 6 to 69), p.pastEvo)
    }

    // ── Whole-table validation ────────────────────────────────────

    private fun targets(n: EvoNode): List<Int> = when (n) {
        EvoNode.Stay -> emptyList()
        is EvoNode.Go -> listOf(n.to)
        is EvoNode.Hatch -> listOf(n.to)
        is EvoNode.Rookie -> listOf(n.a, n.b, n.c, OriginalEvolution.LUCEMON, OriginalEvolution.IMPMON)
        is EvoNode.Champ -> listOf(n.a, n.b, n.c, n.d)
        is EvoNode.Perfect -> listOf(n.a, n.b, n.c, n.d)
        is EvoNode.Ulti -> listOf(n.a, n.b, n.c, n.d)
        is EvoNode.If -> targets(n.then) + targets(n.otherwise)
    }

    /** Evolutions whose stage isn't +1, as in the original data (from → to). Stage 7~10 (special) targets are allowed separately. */
    private val stageExceptions = setOf(
        77 to 720,                                          // Agumon → Agumon (Hakase) (3→3)
        243 to 680, 7 to 680, 679 to 680, 137 to 680,       // → Minotarumon (4→4)
        680 to 245, 680 to 70, 680 to 681, 680 to 189,      // Minotarumon (4) → Mega (6)
        198 to 199, 199 to 200, 195 to 215,                 // Mega → Mega (6→6)
        233 to 234,                                         // Lucemon (3) → Falldown Mode (5)
        194 to 195,                                         // Impmon (3) → Beelzemon (6)
    )

    @Test
    fun everyTargetIsValidAndNextStage() {
        val bad = mutableListOf<String>()
        val seenExceptions = mutableSetOf<Pair<Int, Int>>()
        for (from in rule.speciesWithRules) {
            val node = rule.rule(from)!!
            assertTrue(node != EvoNode.Stay, "$from: rule is always Stay")
            for (to in targets(node)) {
                if (to !in 0..751) { bad += "$from → $to out of range"; continue }
                val fs = data.species(from).stage
                val ts = data.species(to).stage
                when {
                    ts == fs + 1 -> {}
                    ts >= 7 -> {}
                    (from to to) in stageExceptions -> seenExceptions += from to to
                    else -> bad += "$from[$fs] → $to[$ts]"
                }
            }
        }
        assertTrue(bad.isEmpty(), bad.joinToString("\n"))
        assertEquals(stageExceptions, seenExceptions, "exception list doesn't match the table")
        assertEquals(241, rule.speciesWithRules.size)
    }
}
