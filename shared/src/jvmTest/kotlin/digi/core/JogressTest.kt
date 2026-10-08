package digi.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class JogressTest {
    private val data = TestAssets.data
    private val now = 1_800_000_000L

    private fun full(number: Int) = Pet(number = number, stage = data.species(number).stage, weight = 40,
        dp = data.species(number).maxDp)

    @Test
    fun recipesAreSymmetric() {
        val pairs = listOf(
            Triple(205, 675, 206), Triple(205, 135, 206),
            Triple(69, 70, 88),
            Triple(360, 65, 361),
            Triple(56, 340, 143), Triple(56, 167, 143), Triple(56, 205, 143),
            Triple(360, 67, 184),
            Triple(658, 303, 427),
            Triple(184, 427, 434),
        )
        for ((a, b, r) in pairs) {
            assertEquals(r, Jogress.resultOf(a, b), "$a+$b")
            assertEquals(r, Jogress.resultOf(b, a), "$b+$a")
        }
        assertEquals(7, Jogress.RECIPES.size)
        assertNull(Jogress.resultOf(56, 83)) // Dinobeemon: not in the DB
        assertNull(Jogress.resultOf(675, 135))
        assertNull(Jogress.resultOf(205, 205))
    }

    @Test
    fun recipeMaterialsAreJogressCapable() {
        for (r in Jogress.RECIPES) for (n in r.b + r.a) {
            assertTrue(data.species(n).jogress && data.species(n).battle, "$n")
        }
    }

    @Test
    fun readinessFollowsOriginal() {
        val s = data.species(205) // maxDp 76
        assertNull(Jogress.readiness(full(205), s))
        assertNull(Jogress.readiness(full(205).apply { dp = 75 }, s)) // 76-2 < 75
        assertEquals("DP not full", Jogress.readiness(full(205).apply { dp = 74 }, s))
        assertTrue(Jogress.readiness(full(205).apply { injured = true }, s) != null)
        assertNull(Jogress.readiness(full(205).apply { sick = true }, s)) // the original doesn't check sickness
        assertTrue(Jogress.readiness(full(333), data.species(333)) != null) // non-Jogress species
    }

    @Test
    fun petPartnerIsConsumed() {
        val save = SaveGame()
        save.pets += PetSlot("a", full(205), now)
        save.pets += PetSlot("b", full(675), now)
        val r = Jogress.attempt(save, "a", Jogress.Partner.Slot("b"), data, now)
        assertEquals(Jogress.JogressResult.Success(206, "b"), r)
        val evolved = Jogress.apply(save, "a", r, data)!!
        assertEquals(206, evolved.number)
        assertEquals(0, evolved.dp)
        assertEquals(1, evolved.life)
        assertEquals(listOf("a"), save.pets.map { it.id })
    }

    @Test
    fun mismatchChangesNothing() {
        val save = SaveGame()
        save.pets += PetSlot("a", full(205), now)
        save.pets += PetSlot("b", full(69), now)
        assertEquals(Jogress.JogressResult.Mismatch, Jogress.attempt(save, "a", Jogress.Partner.Slot("b"), data, now))
        assertNull(Jogress.apply(save, "a", Jogress.JogressResult.Mismatch, data))
        assertEquals(2, save.pets.size)
    }

    @Test
    fun partnerMustBeReady() {
        val save = SaveGame()
        save.pets += PetSlot("a", full(205), now)
        save.pets += PetSlot("b", full(675).apply { dp = 10 }, now)
        assertIs<Jogress.JogressResult.Denied>(Jogress.attempt(save, "a", Jogress.Partner.Slot("b"), data, now))
        assertIs<Jogress.JogressResult.Denied>(Jogress.attempt(save, "a", Jogress.Partner.Slot("a"), data, now))
    }

    @Test
    fun memoryPartnerStaysWithoutCooldown() {
        val save = SaveGame()
        save.pets += PetSlot("a", full(69), now)
        save.memories[70] = DigiMemory(0, 1234)
        val r = Jogress.attempt(save, "a", Jogress.Partner.Memory(70), data, now)
        assertEquals(Jogress.JogressResult.Success(88, null), r)
        assertEquals(1234, save.memories[70]!!.power)
        // User decision: Jogress with a record partner has no cooldown
        assertEquals(0, save.memories[70]!!.cooldownUntilEpoch)
        Jogress.apply(save, "a", r, data)
        assertEquals(88, save.pets[0].pet.number)
        assertTrue(70 in save.memories)
    }
}
