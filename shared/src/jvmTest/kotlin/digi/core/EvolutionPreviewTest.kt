package digi.core

import digi.core.EvolutionPreview.Req
import digi.core.EvolutionPreview.Status
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class EvolutionPreviewTest {
    private val data = TestAssets.data

    /** Whether the species shown as "this happens in the current state" in the preview matches the actual check result */
    private fun assertMatchesDecide(pet: Pet, save: SaveGame = SaveGame()) {
        val preview = EvolutionPreview.of(pet, save, data)
        val met = preview.branches.filter { it.status == Status.MET }
        val actual = OriginalEvolution.decide(pet.copy(pastEvo = pet.pastEvo.toMutableMap()), save, Rng.of())
        when (actual) {
            is EvolutionDecision.Evolve -> {
                assertEquals(1, met.size, "there must be exactly 1 MET path: ${preview.branches}")
                assertEquals(actual.to, met.single().to)
            }
            EvolutionDecision.Stay -> assertTrue(met.isEmpty())
        }
    }

    @Test
    fun stage1ShowsThreeTrainingBranches() {
        // Botamon (705): training >5 → 133, >2 → 90, otherwise 726
        val pet = Pet(number = 705, stage = 1, life = 1000, trainingCount = 4)
        val p = EvolutionPreview.of(pet, SaveGame(), data)
        assertEquals(setOf(133, 90, 726), p.branches.map { it.to }.toSet())
        assertEquals(90, p.branches.single { it.status == Status.MET }.to)
        assertEquals(2600L, p.secondsUntilEvolution)
        assertMatchesDecide(pet)
    }

    @Test
    fun champBranchesFollowTrainingAndPenalty() {
        val rookie = OriginalEvolution.speciesWithRules.first { OriginalEvolution.rule(it) is EvoNode.Champ }
        for (training in listOf(10, 30)) for (penalty in listOf(0, 5)) {
            val pet = Pet(number = rookie, stage = 3, trainingCount = training, penalty = penalty)
            val p = EvolutionPreview.of(pet, SaveGame(), data)
            assertEquals(4, p.branches.size)
            assertMatchesDecide(pet)
        }
    }

    @Test
    fun advanceRollShowsChanceWithoutSideEffects() {
        // Lucemon (233): advanceEvo success → 234, failure → 414 (a species whose only condition is advanceEvo)
        val number = 233
        val species = data.species(number)
        val pet = Pet(number = number, stage = species.stage, battleTotal = 40, battleWin = 40, penalty = 0)
        val before = pet.copy()
        val p = EvolutionPreview.of(pet, SaveGame(), data)
        assertEquals(before, pet, "preview must not change state")
        val chance = p.branches.filter { it.status == Status.CHANCE }
        assertTrue(chance.isNotEmpty())
        // Win rate 100% → +60
        assertTrue(chance.any { it.chancePercent == 60 || it.chancePercent == 40 }, "$number ${p.branches}")
    }

    @Test
    fun advanceBlockedUnder30BattlesGoesToFailurePath() {
        val pet = Pet(number = 233, stage = data.species(233).stage, battleTotal = 10)
        val p = EvolutionPreview.of(pet, SaveGame(), data)
        // Lucemon: advanceEvo success → 234, failure (including under 30 battles) → 414
        assertEquals(414, p.branches.single { it.status == Status.MET }.to)
        assertTrue(p.branches.any { it.to == 234 && it.status == Status.UNMET })
        assertMatchesDecide(pet)
    }

    @Test
    fun lucemonFlagForcesRookieRoute() {
        val baby = OriginalEvolution.speciesWithRules.first { OriginalEvolution.rule(it) is EvoNode.Rookie }
        val pet = Pet(number = baby, stage = 2, lucemonRoute = true)
        val p = EvolutionPreview.of(pet, SaveGame(), data)
        val met = p.branches.single { it.status == Status.MET }
        assertEquals(OriginalEvolution.LUCEMON, met.to)
        assertEquals(listOf<Req>(Req.SpecialRoute(233)), met.requirements)
    }

    @Test
    fun finalFormHasNoBranches() {
        val last = (0 until data.speciesCount).first { it !in OriginalEvolution.speciesWithRules && data.species(it).stage == 6 }
        val p = EvolutionPreview.of(Pet(number = last, stage = 6), SaveGame(), data)
        assertTrue(p.branches.isEmpty())
        assertNull(p.secondsUntilEvolution)
    }

    @Test
    fun matchesDecideAcrossAllRuleSpeciesForSampleStates() {
        // Run every species in a state with no chance checks (0 battles) and compare the preview with the actual check
        for (n in OriginalEvolution.speciesWithRules) {
            val s = data.species(n)
            if (s.stage == 0) continue
            for (training in listOf(0, 4, 30)) for (penalty in listOf(0, 4, 7)) {
                val pet = Pet(number = n, stage = s.stage, trainingCount = training, penalty = penalty)
                assertMatchesDecide(pet)
            }
        }
    }

    @Test
    fun dexRecordsRaisedAndSeen() {
        val save = SaveGame()
        val pet = Pet(number = 56, stage = 4, pastEvo = mutableMapOf(0 to 24, 1 to 705, 2 to 133, 3 to 1, 4 to 56))
        Dex.recordRaised(save, pet)
        assertEquals(Dex.Entry.RAISED, Dex.entry(save, 705))
        assertEquals(Dex.Entry.UNKNOWN, Dex.entry(save, 24), "eggs don't count as raised species")
        save.seen += 88
        assertEquals(Dex.Entry.SEEN, Dex.entry(save, 88))
        val (found, total) = Dex.progress(save, data)
        assertEquals(752, total)
        assertEquals(5, found)
        assertNotNull(save.raised.firstOrNull())
    }

    @Test
    fun undiscoveredBranchesAreHidden() {
        val pet = Pet(number = 705, stage = 1, life = 1000, trainingCount = 4)
        val save = SaveGame().apply { raised += 90 }
        val p = EvolutionPreview.of(pet, save, data)
        assertTrue(p.branches.single { it.to == 90 }.discovered)
        assertTrue(p.branches.filter { it.to != 90 }.none { it.discovered })
    }

    @Test
    fun silhouetteFillsInterior() {
        val sprite = data.sprite(56, SpriteKind.MOVE0)
        val sil = Dex.silhouette(sprite)
        // All original dots are included in the silhouette, and the silhouette is larger than the original (filled inside)
        for (r in 0 until 16) assertEquals(sprite.rows[r], sprite.rows[r] and sil.rows[r])
        assertTrue(sil.rows.sumOf { java.lang.Long.bitCount(it) } > sprite.rows.sumOf { java.lang.Long.bitCount(it) })
        // Blank cells connected to the outline are not filled
        assertTrue(Dex.silhouette(Sprite.EMPTY).isEmpty)
    }
}
