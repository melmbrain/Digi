package digi.core

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class LifecycleTest {
    private val data = TestAssets.data

    @Test
    fun eggChoicesDependOnDigitama() {
        assertEquals(listOf(24, 25, 227, 228), Lifecycle.eggChoices(SaveGame(digitama = 9)))
        assertEquals(listOf(24, 25, 227, 228, 736), Lifecycle.eggChoices(SaveGame(digitama = 10)))
    }

    @Test
    fun newEggIsReset() {
        val pet = Lifecycle.newEgg(227)
        assertEquals(227, pet.number)
        assertEquals(0, pet.stage)
        assertEquals(1L, pet.life)
        assertTrue(pet.isEgg)
        assertEquals(1, pet.ageSeconds)
    }

    @Test
    fun startEggKeepsMoneyLikeOriginalReset() {
        val pet = Pet(money = 500, stage = Pet.STAGE_DEAD, number = 56, poop = 5, sick = true)
        Lifecycle.startEgg(pet, 25)
        assertEquals(500, pet.money)
        assertEquals(25, pet.number)
        assertEquals(0, pet.poop)
        assertFalse(pet.sick)
        assertFalse(pet.isDead)
    }

    @Test
    fun hatchTableMatchesEvolutionPort() {
        for ((egg, baby) in Lifecycle.HATCH_TABLE) assertEquals(OriginalEvolution.hatchTarget(egg), baby, "egg $egg")
    }

    @Test
    fun hatchSetsBabyState() {
        val pet = Lifecycle.newEgg(25).apply { penaltySleep = 0 }
        val baby = Lifecycle.hatch(pet, data)
        assertEquals(110, baby)
        assertEquals(1, pet.stage)
        assertEquals(110, pet.number)
        assertEquals(25, pet.pastEvo[0])
        assertEquals(110, pet.pastEvo[1])
        assertEquals(1L, pet.life)
        assertEquals(40, pet.dp)
        assertEquals(5, pet.weight)
        assertEquals(0L, pet.power)
        assertEquals(0, pet.hungerTimer)
        assertEquals(180, pet.strengthTimer)
    }

    @Test
    fun setDefaultBonusesAndClamp() {
        val pet = Pet(power = 10, penaltySleep = 1, penalty = 3, deathCount = 9, cantEvolve = true, trainingCount = 7, lifeCarry = 4)
        Lifecycle.setDigimon(pet, 56, data) // Champion
        Lifecycle.setDefault(pet, data)
        assertEquals(1510L, pet.power)
        assertEquals(0, pet.penaltySleep)
        assertEquals(0, pet.penalty)
        assertEquals(0, pet.deathCount)
        assertFalse(pet.cantEvolve)
        assertEquals(0, pet.trainingCount)
        assertEquals(5L, pet.life)
        assertEquals(0L, pet.lifeCarry)
        assertEquals(84, pet.dp)
        assertEquals(30, pet.weight) // raised to minGiga
        assertEquals(56, pet.pastEvo[4])
    }

    @Test
    fun evolveSpecialBonuses() {
        val pet = Pet(power = 0, evolutionPending = true, evoPass = true)
        Lifecycle.evolve(pet, 195, data) // stage 6: +2000, special +2500
        assertEquals(4500L, pet.power)
        assertFalse(pet.evolutionPending)
        assertFalse(pet.evoPass)
        val p2 = Pet(power = 0)
        Lifecycle.evolve(p2, 233, data) // stage 3: +1000, special +2000
        assertEquals(3000L, p2.power)
    }

    @Test
    fun deathDigitamaAndMemories() {
        val save = SaveGame(digitama = 100)
        val champ = Pet(stage = 4, number = 56, power = 50)
        Lifecycle.die(champ, save)
        assertTrue(champ.isDead)
        assertEquals(100, save.digitama) // cap
        assertEquals(50L, save.memories[56]?.power)

        val rookie = Pet(stage = 3, number = 233, power = 5)
        val save2 = SaveGame()
        Lifecycle.die(rookie, save2)
        assertEquals(0, save2.digitama) // Rookie doesn't increase digitama
        assertEquals(5L, save2.memories[233]?.power)

        val baby = Pet(stage = 2, number = 133, power = 5)
        Lifecycle.die(baby, save2)
        assertNull(save2.memories[133])
    }

    @Test
    fun judgeDigiMemoryKeepsBestAndResetsCooldown() {
        val save = SaveGame()
        save.memories[56] = DigiMemory(cooldownUntilEpoch = 999, power = 100)
        Lifecycle.judgeDigiMemory(Pet(stage = 4, number = 56, power = 50), save)
        assertEquals(DigiMemory(999, 100), save.memories[56])
        Lifecycle.judgeDigiMemory(Pet(stage = 4, number = 56, power = 200), save)
        assertEquals(DigiMemory(0, 200), save.memories[56])
    }

    @Test
    fun reviveOnlyWhenDying() {
        val pet = Pet(stage = 4, number = 56)
        assertFalse(Lifecycle.revive(pet))
        pet.dying = true
        pet.dyingSeconds = 12
        assertTrue(Lifecycle.revive(pet))
        assertFalse(pet.dying)
    }

    /** Integration test running a few days from an egg with the real evolution rules */
    @Test
    fun integrationWithOriginalEvolution() {
        val start = 1_699_920_000L
        val slot = PetSlot("a", Lifecycle.newEgg(24), start)
        val save = SaveGame()
        val clock = LocalClock { t -> ((t / 3600) % 24).toInt() }
        val ev = Engine.advance(slot, save, start + 5 * 86_400L, clock, Rng.of(Random(3)), data, OriginalEvolution)
        assertEquals(705, ev.filterIsInstance<PetEvent.Hatched>().single().number)
        val evo = ev.filterIsInstance<PetEvent.Evolved>()
        assertTrue(evo.isNotEmpty())
        assertEquals(705, evo.first().from)
        assertEquals(2, data.species(evo.first().to).stage)
        assertTrue(slot.pet.isDead) // neglected for 5 days
    }
}
