package digi.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TrainingTest {
    private val data = TestAssets.data
    private val greymon = data.species(56) // megahit 4, minGiga 30

    private fun pet() = Pet(number = 56, stage = 4, weight = 40, dp = 10)

    @Test
    fun entryChecks() {
        assertTrue(Training.enter(pet()).allowed)
        assertEquals(Training.Denied.NO_DP, Training.enter(pet().apply { dp = 0 }).denied)
        assertEquals(Training.Denied.SICK, Training.enter(pet().apply { sick = true }).denied)
        assertEquals(Training.Denied.INJURED, Training.enter(pet().apply { injured = true }).denied)
        assertEquals(Training.Denied.LIGHTS_OFF, Training.enter(pet().apply { lightOn = false }).denied)
        // If asleep, wake up first even if refused (original runMenu case 3)
        val sleepy = pet().apply { asleep = true; dp = 0 }
        val e = Training.enter(sleepy)
        assertEquals(Training.Denied.NO_DP, e.denied)
        assertTrue(e.wokeUp)
        assertEquals(1, sleepy.penalty)
    }

    @Test
    fun gaugeSpeed() {
        assertEquals(200, Training.gaugeParams(ScriptRngC(0)).stepMillis)
        val p = Training.gaugeParams(ScriptRngC(4))
        assertEquals(120, p.stepMillis)
        assertEquals(60, p.holdAtMaxExtraMillis)
        assertEquals(10, p.maxValue)
    }

    @Test
    fun gaugeSuccess() {
        val p = pet().apply { strength = 2 }
        val r = Training.applyGauge(p, greymon, 10)
        assertTrue(r.success)
        assertEquals(9, p.dp)
        assertEquals(3, p.strength)
        assertEquals(1, p.power)
        assertEquals(38, p.weight)
        assertEquals(1, p.trainingCount)
        assertEquals(3600, p.strengthTimer)
    }

    @Test
    fun gaugeMiss() {
        val p = pet().apply { weight = 30 }
        val r = Training.applyGauge(p, greymon, 9)
        assertFalse(r.success)
        assertEquals(9, p.dp)
        assertEquals(30, p.weight) // minGiga
        assertEquals(0, p.power)
        assertEquals(0, p.trainingCount) // original: failures don't count toward training count
    }

    @Test
    fun gaugeStrengthCapAndMacro() {
        val p = pet().apply { strength = 4 }
        val r = Training.applyGauge(p, greymon, 10, macroSuspected = true)
        assertEquals(4, p.strength)
        assertEquals(0, r.powerGained)
        assertEquals(0, p.power)
    }

    @Test
    fun shakeHitFormula() {
        assertEquals(0, Training.shakeHits(0, 4))
        assertEquals(5, Training.shakeHits(8, 4)) // 8 % 4 == 0 → mega hit
        // clicks=3, mh=4: 12i % 23 → 12,1,13,2,14 → i=2,4 hits
        assertEquals(2, Training.shakeHits(3, 4))
        // clicks=1, mh=7: 7i % 23 → 7,14,21,5,12 → i=1,4 hits
        assertEquals(2, Training.shakeHits(1, 7))
    }

    @Test
    fun shakeRewards() {
        val p = pet().apply { strength = 3 }
        val r = Training.applyShake(p, greymon, 3)
        assertEquals(2, r.hits)
        assertFalse(r.megahit)
        assertEquals(38, p.weight)
        assertEquals(1, p.power)
        assertEquals(4, p.strength)
        assertEquals(9, p.dp)
        assertEquals(1, p.trainingCount)

        val m = pet()
        val rm = Training.applyShake(m, greymon, 12)
        assertEquals(5, rm.hits)
        assertTrue(rm.megahit)
        assertEquals(32, m.weight) // 40 - 8
        assertEquals(4, m.power)
        assertEquals(4, m.strength)

        val zero = pet().apply { weight = 30 }
        val rz = Training.applyShake(zero, greymon, 0)
        assertEquals(0, rz.hits)
        assertEquals(30, zero.weight)
        assertEquals(1, zero.trainingCount)
        assertEquals(9, zero.dp)
    }

    @Test
    fun shakeChampionAlwaysMegahit() {
        val p = pet().apply { battleWin = 999 }
        val r = Training.applyShake(p, greymon, 0)
        assertTrue(r.megahit)
        assertEquals(4L, r.effectiveClicks)
    }

    @Test
    fun trainingCountCapsAt100() {
        val p = pet().apply { trainingCount = 100; dp = 50 }
        Training.applyShake(p, greymon, 3)
        Training.applyGauge(p, greymon, 10)
        assertEquals(100, p.trainingCount)
    }
}
