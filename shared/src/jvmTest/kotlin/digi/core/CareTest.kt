package digi.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** RNG that yields values in a preset order. Fails if the call order differs from the original. */
internal class ScriptRngC(vararg values: Any) : Rng {
    private val q = ArrayDeque(values.toList())
    val remaining: Int get() = q.size
    override fun nextInt(bound: Int): Int {
        val v = q.removeFirst()
        check(v is Int && v in 0 until bound) { "Expected nextInt($bound), script value $v" }
        return v
    }
    override fun nextBoolean(): Boolean {
        val v = q.removeFirst()
        check(v is Boolean) { "Expected nextBoolean(), script value $v" }
        return v
    }
}

class CareTest {
    private val data = TestAssets.data
    private val greymon = data.species(56) // maxGiga 24, minGiga 30, maxDp 84, callCycle 3600

    private fun greymonPet() = Pet(number = 56, stage = 4, weight = 40, hunger = 0, strength = 0, dp = 10)

    @Test
    fun meatFeeds() {
        val p = greymonPet()
        val r = Care.feedMeat(p, greymon)
        assertEquals(Care.FeedOutcome.ATE, r.outcome)
        assertFalse(r.wokeUp)
        assertEquals(1, p.hunger)
        assertEquals(41, p.weight)
        assertEquals(3600, p.hungerTimer)
    }

    @Test
    fun meatRefusals() {
        val full = greymonPet().apply { hunger = 24; alarmHungerActive = true }
        assertEquals(Care.FeedOutcome.REFUSED_FULL, Care.feedMeat(full, greymon).outcome)
        assertFalse(full.alarmHungerActive) // original eatcheck: merely choosing ends the call
        assertEquals(24, full.hunger)
        assertEquals(40, full.weight)

        val sick = greymonPet().apply { sick = true }
        assertEquals(Care.FeedOutcome.REFUSED_SICK, Care.feedMeat(sick, greymon).outcome)
        assertEquals(0, sick.hunger)

        val hurt = greymonPet().apply { injured = true }
        assertEquals(Care.FeedOutcome.REFUSED_INJURED, Care.feedMeat(hurt, greymon).outcome)

        val dark = greymonPet().apply { lightOn = false; asleep = true }
        assertEquals(Care.FeedOutcome.LIGHTS_OFF, Care.feedMeat(dark, greymon).outcome)
        assertTrue(dark.asleep)
        assertEquals(0, dark.penalty)
    }

    @Test
    fun feedingSleepingPetWakesIt() {
        val p = greymonPet().apply { asleep = true; alarmSleepActive = true }
        val r = Care.feedMeat(p, greymon)
        assertTrue(r.wokeUp)
        assertFalse(p.asleep)
        assertFalse(p.alarmSleepActive)
        assertTrue(p.wokenUp)
        assertEquals(1, p.penalty)
        assertEquals(1, p.penaltySleep)
        assertEquals(1, p.hunger)
    }

    @Test
    fun stageOneDoesNotGainWeight() {
        val baby = data.species(1)
        val p = Pet(number = 1, stage = 1, weight = 5)
        Care.feedMeat(p, baby)
        assertEquals(5, p.weight)
        assertEquals(1, p.hunger)
    }

    @Test
    fun proteinEveryFourthGivesDp() {
        val p = greymonPet()
        repeat(3) { assertFalse(Care.feedProtein(p, greymon).dpBonus) }
        assertEquals(3, p.strength)
        assertEquals(10, p.dp)
        val r = Care.feedProtein(p, greymon)
        assertTrue(r.dpBonus)
        assertEquals(12, p.dp)
        assertEquals(0, p.proteinCount)
        assertEquals(4, p.strength)
        assertEquals(48, p.weight)
        // Eats even with strength 4
        assertEquals(Care.FeedOutcome.ATE, Care.feedProtein(p, greymon).outcome)
        assertEquals(4, p.strength)
        assertEquals(1, p.proteinCount)
    }

    @Test
    fun proteinDpCappedAtMax() {
        val p = greymonPet().apply { dp = 83; proteinCount = 3 }
        Care.feedProtein(p, greymon)
        assertEquals(84, p.dp)
    }

    @Test
    fun proteinOverweightTriggersDisease() {
        val p = greymonPet().apply { weight = 98; cantEvolve = true }
        Care.feedProtein(p, greymon)
        assertEquals(99, p.weight)
        assertTrue(p.alarmDisease)
        assertEquals(1, p.deathCount)
        // Doesn't increase further at 99
        p.alarmDisease = false
        Care.feedProtein(p, greymon)
        assertEquals(99, p.weight)
        assertFalse(p.alarmDisease)
    }

    @Test
    fun proteinWhenSickStillAddsWeightLikeOriginal() {
        val p = greymonPet().apply { sick = true }
        val r = Care.feedProtein(p, greymon)
        assertEquals(Care.FeedOutcome.REFUSED_SICK, r.outcome)
        assertEquals(0, p.strength)
        assertEquals(0, p.proteinCount)
        assertEquals(42, p.weight)

        val hurt = greymonPet().apply { injured = true }
        assertEquals(Care.FeedOutcome.REFUSED_INJURED, Care.feedProtein(hurt, greymon).outcome)
        assertEquals(40, hurt.weight)
    }

    @Test
    fun medicineFiftyPercent() {
        val p = greymonPet().apply { sick = true }
        assertEquals(Care.CureOutcome.FAILED, Care.giveMedicine(p, ScriptRngC(false)).outcome)
        assertTrue(p.sick)
        assertEquals(Care.CureOutcome.CURED, Care.giveMedicine(p, ScriptRngC(true)).outcome)
        assertFalse(p.sick)
        // No RNG used when not sick
        val rng = ScriptRngC()
        assertEquals(Care.CureOutcome.NOT_NEEDED, Care.giveMedicine(p, rng).outcome)
    }

    @Test
    fun bandageFortyPercent() {
        val p = greymonPet().apply { injured = true }
        assertEquals(Care.CureOutcome.FAILED, Care.giveBandage(p, ScriptRngC(4)).outcome)
        assertTrue(p.injured)
        assertEquals(Care.CureOutcome.CURED, Care.giveBandage(p, ScriptRngC(3)).outcome)
        assertFalse(p.injured)
    }

    @Test
    fun cleanAndLight() {
        val p = greymonPet().apply { poop = 5 }
        p.asleep = true
        assertFalse(Care.clean(p))
        p.asleep = false
        Care.setLight(p, false)
        assertFalse(Care.clean(p))
        Care.setLight(p, true)
        assertTrue(Care.clean(p))
        assertEquals(0, p.poop)
        assertFalse(Care.clean(p))
    }

    @Test
    fun statusValues() {
        val p = greymonPet().apply { dp = 75; battleWin = 2; battleTotal = 3; age = 12; money = 77; life = 111600 }
        val s = Care.status(p, greymon)
        assertEquals(38, s.dpShown) // ceil(75/2)
        assertEquals(42, s.maxDpShown)
        assertEquals(38 * 14 / 42, s.dpBar)
        assertEquals(66, s.winRate) // floor(2/3*100), float division
        assertFalse(s.champion)
        assertEquals(7, s.evolutionBar) // 111600*14/223200
        assertTrue(s.canBattle && s.canJogress)
        assertEquals(1, s.type)

        val fresh = Care.status(greymonPet(), greymon)
        assertEquals(0, fresh.winRate) // 0/0 → NaN → 0
        val late = Care.status(greymonPet().apply { life = 300000 }, greymon)
        assertNull(late.evolutionBar)
        assertTrue(Care.status(greymonPet().apply { battleWin = 999; battleTotal = 999 }, greymon).champion)
    }
}
