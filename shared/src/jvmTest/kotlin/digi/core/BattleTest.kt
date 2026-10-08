package digi.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class BattleTest {
    private val data = TestAssets.data
    private val now = 1_800_000_000L

    private fun greymon() = Pet(number = 56, stage = 4, weight = 40, dp = 10, power = 3499)

    // ── Barcode parsing ──────────────────────────────

    @Test
    fun ean13UsesLastFiveDigits() {
        assertEquals(14809 % 752, Barcode.opponentIndex("8801043014809"))
        assertEquals(521, Barcode.opponentIndex("8801043014809"))
        assertEquals(23456 % 752, Barcode.opponentIndex("123456"))
    }

    @Test
    fun shortCodesBecomeZero() {
        assertEquals(0, Barcode.opponentIndex("12345"))
        assertEquals(0, Barcode.opponentIndex(""))
        assertEquals(0, Barcode.opponentIndex("ab"))
    }

    @Test
    fun alnumUsesConcatenatedCharCodes() {
        // "m/abc" → 109 47 97 98 99 → 10947979899
        assertEquals((10947979899L % 752).toInt(), Barcode.opponentIndex("https://example.com/abc"))
        // Letters mixed with digits: "A1234" fails parseInt → 65 49 50 51 52
        assertEquals((6549505152L % 752).toInt(), Barcode.opponentIndex("XYZA1234"))
        // Hangul: 25-digit number → must match the original (Java Double.parseDouble) down to the Double precision loss
        val s = "\uAC00\uB098\uB2E4\uB77C\uB9C8\uBC14"
        val last5 = s.substring(1)
        val expected = (java.lang.Double.parseDouble(last5.map { it.code.toString() }.joinToString("")) % 752.0).toInt()
        assertEquals(expected, Barcode.opponentIndex(s))
        assertTrue(expected in 0 until 752)
    }

    @Test
    fun signedNumbers() {
        // Java Integer.parseInt accepts a sign
        assertEquals(1234 % 752, Barcode.opponentIndex("xx+1234"))
        assertEquals(-1, Barcode.opponentIndex("xx-1234")) // the original fails loading the DB with a negative number → treated as search failure
    }

    // ── Formulas ─────────────────────────────────────

    @Test
    fun cpByStage() {
        assertEquals(listOf(15000, 15000, 15000, 1000, 2500, 3500, 5500, 15000), (0..7).map { Battle.opponentCp(it) })
    }

    @Test
    fun typeTable() {
        // (my attribute, opponent attribute) → (me ×0.8, opponent ×0.8)
        val t = Battle::typeDisadvantage
        assertEquals(true to false, t(1, 2))
        assertEquals(false to true, t(1, 3))
        assertEquals(false to true, t(2, 1))
        assertEquals(true to false, t(2, 3))
        assertEquals(true to false, t(3, 1))
        assertEquals(false to true, t(3, 2))
        for (a in 0..3) {
            assertEquals(false to false, t(a, a))
            assertEquals(false to false, t(0, a))
            assertEquals(false to false, t(a, 0))
        }
        assertEquals(2800L, Battle.reduce(3500))
        assertEquals(800L, Battle.reduce(1001))
    }

    @Test
    fun winChanceIsFloatDivision() {
        assertEquals(33, Battle.winChance(1, 2))
        assertEquals(49, Battle.winChance(3500, 3501))
        assertEquals(0, Battle.winChance(1, 15001))
        assertEquals(99, Battle.winChance(1_000_000, 1001))
        // If up + cp overflows Long it becomes negative → 0 (as in the original)
        assertEquals(0, Battle.winChance(Long.MAX_VALUE - 5, 15001))
    }

    @Test
    fun roundsUseRngInOriginalOrder() {
        // Per round nextInt(100) → nextBoolean()
        val rng = ScriptRngC(10, false, 10, true, 10, false)
        assertEquals(listOf(1, 5, 1), Battle.simulateRounds(49, 0, 4, rng))
        assertEquals(0, rng.remaining)
        // Losing case: miss + nextBoolean true → 2 damage
        assertEquals(listOf(4, 3), Battle.simulateRounds(49, 0, 4, ScriptRngC(49, true, 60, false)))
        // clicks % megahit == 0 → always mega hit, 2 damage
        assertEquals(listOf(2, 6), Battle.simulateRounds(50, 8, 4, ScriptRngC(0, false, 0, true)))
        // clicks=3, mh=4: (3*4*turn)%23 → turn1 12 (normal), turn2 1 (mega), turn3 13 (normal)
        assertEquals(listOf(1, 2), Battle.simulateRounds(50, 3, 4, ScriptRngC(0, false, 0, false)))
        assertEquals(listOf(4, 2, 3), Battle.simulateRounds(50, 3, 4, ScriptRngC(99, true, 0, false, 99, false)))
        assertTrue(Battle.won(listOf(1, 2, 7)))
        assertFalse(Battle.won(listOf(4, 3)))
    }

    // ── Full barcode battle ─────────────────────────

    @Test
    fun barcodeWin() {
        val save = SaveGame()
        val p = greymon()
        // 144: Ultimate (stage 5, CP 3500), Vaccine → no type advantage. up=3500, cp=3501 → 49%
        val rng = ScriptRngC(0, 0, 10, false, 10, true, 10, false)
        val out = Battle.barcodeBattle(save, p, data, "123456", now, 0, rng)
        val r = assertIs<BattleOutcome.Fought>(out).report
        assertEquals(144, r.opponent)
        assertEquals(49, r.winChance)
        assertEquals(3501, r.opponentCp)
        assertEquals(listOf(1, 5, 1), r.rounds)
        assertTrue(r.won)
        assertNull(r.specialEncounter)
        assertEquals(0, rng.remaining)
        assertEquals(8, p.dp)
        assertEquals(36, p.weight)
        assertEquals(1, p.battleWin)
        assertEquals(1, p.battleTotal)
        assertEquals(2, p.money)
        assertEquals(now, save.barcodeCooldowns["123456"])
    }

    @Test
    fun barcodeLossInjury() {
        val save = SaveGame()
        val p = greymon().apply { weight = 32; life = 999_999 }
        val rng = ScriptRngC(0, 0, 99, true, 99, true, 0)
        val r = assertIs<BattleOutcome.Fought>(Battle.barcodeBattle(save, p, data, "123456", now, 0, rng)).report
        assertFalse(r.won)
        assertTrue(r.injured)
        assertTrue(p.injured)
        assertEquals(1, p.deathCount) // injured after evolution time has passed
        assertEquals(30, p.weight) // minGiga
        assertEquals(0, p.battleWin)
        assertEquals(1, p.battleTotal)
        assertEquals(1, p.money)
    }

    @Test
    fun typeAdvantageAppliedToBarcode() {
        // Greymon (Vaccine 1) vs 683 (Virus 3, Champion 2500): opponent cp ×0.8 → (int)(2501*0.8f) = 2000
        assertEquals(683, Barcode.opponentIndex("x00683"))
        val p = greymon() // up = 3500
        val rng = ScriptRngC(0, 0, 0, false, 0, false, 0, false)
        val r = assertIs<BattleOutcome.Fought>(Battle.barcodeBattle(SaveGame(), p, data, "x00683", now, 0, rng)).report
        assertEquals(2000, r.opponentCp)
        assertEquals(3500, r.myUp)
        assertEquals(63, r.winChance) // 3500/5500
    }

    @Test
    fun cooldownThreeHoursPerCode() {
        val save = SaveGame()
        val p = greymon().apply { dp = 50 }
        fun fight(t: Long) = Battle.barcodeBattle(save, p, data, "123456", t, 0, ScriptRngC(0, 0, 0, false, 0, false, 0, false))
        assertIs<BattleOutcome.Fought>(fight(now))
        val again = fight(now + 10_800) // exactly 3 hours: the original requires "more than"
        assertEquals(BattleOutcome.SearchFailed(onCooldown = true, opponent = null), again)
        assertEquals(now, save.barcodeCooldowns["123456"])
        assertIs<BattleOutcome.Fought>(fight(now + 10_801))
    }

    @Test
    fun failedSearchStillStoresCooldown() {
        val save = SaveGame()
        val p = greymon()
        val rng = ScriptRngC()
        // Length 5 → species 0 (egg, can't battle)
        assertEquals(BattleOutcome.SearchFailed(false, 0), Battle.barcodeBattle(save, p, data, "12345", now, 0, rng))
        assertEquals(now, save.barcodeCooldowns["12345"])
        assertEquals(10, p.dp) // no change
        // Excluded species 233: 233 + 752*k → "x00985" (985 % 752 = 233)
        assertEquals(BattleOutcome.SearchFailed(false, 233), Battle.barcodeBattle(save, p, data, "x00985", now, 0, rng))
        assertEquals(0, rng.remaining)
    }

    @Test
    fun lucemonEncounter() {
        val save = SaveGame()
        val baby = data.species(2)
        val p = Pet(number = 2, stage = 2, weight = 10, dp = 5, power = 1_000_000)
        val rng = ScriptRngC(50, 0, false, 0, false, 0, false)
        val r = assertIs<BattleOutcome.Fought>(Battle.barcodeBattle(save, p, data, "123456", now, 0, rng)).report
        assertEquals(233, r.specialEncounter)
        assertEquals(233, r.opponent)
        assertEquals(3500, r.opponentCp) // no +1
        assertTrue(r.won)
        assertTrue(r.forcedEvolution)
        assertTrue(p.lucemonRoute)
        assertEquals(baby.life.toLong(), p.life)
    }

    @Test
    fun impmonEncounterUsesSecondRoll() {
        val save = SaveGame()
        val p = greymon()
        // If the first nextInt(149) isn't 50, the second is checked for 53. Winning at Champion clears the flag
        val rng = ScriptRngC(0, 53, 0, false, 0, false, 0, false)
        val r = assertIs<BattleOutcome.Fought>(Battle.barcodeBattle(save, p.apply { power = 1_000_000 }, data, "123456", now, 0, rng)).report
        assertEquals(194, r.specialEncounter)
        assertEquals(800, r.opponentCp) // cp2 = 1000, Greymon (Vaccine) vs Impmon (Virus) → opponent ×0.8
        assertFalse(p.impmonRoute)
        assertFalse(r.forcedEvolution)
    }

    @Test
    fun championClicksForceMegahit() {
        val save = SaveGame()
        val p = greymon().apply { battleWin = 999; battleTotal = 999; power = 1_000_000 }
        val rng = ScriptRngC(0, 0, 0, false, 0, true)
        val r = assertIs<BattleOutcome.Fought>(Battle.barcodeBattle(save, p, data, "123456", now, 1, rng)).report
        assertEquals(listOf(2, 6), r.rounds)
        assertEquals(999, p.battleWin)
        assertEquals(999, p.battleTotal)
    }

    @Test
    fun notReady() {
        assertIs<BattleOutcome.NotReady>(Battle.barcodeBattle(SaveGame(), greymon().apply { dp = 0 }, data, "123456", now, 0, ScriptRngC()))
        assertIs<BattleOutcome.NotReady>(Battle.barcodeBattle(SaveGame(), greymon().apply { injured = true }, data, "123456", now, 0, ScriptRngC()))
    }

    // ── Digi-Memories ─────────────────────────────

    @Test
    fun memoryBattle() {
        val save = SaveGame()
        save.memories[214] = DigiMemory(cooldownUntilEpoch = 0, power = 1_000_000)
        val p = greymon()
        // Memory species 214 has megahit 7 → 7 clicks is a mega hit
        val rng = ScriptRngC(0, 0, 0, false, 0, false)
        val r = assertIs<BattleOutcome.Fought>(Battle.memoryBattle(save, p, 214, data, "123456", now, 7, rng)).report
        assertEquals(listOf(2, 2), r.rounds)
        assertEquals(10, p.dp) // no DP/weight change
        assertEquals(40, p.weight)
        assertEquals(1, p.battleWin) // win/loss recorded on the current Digimon (as in the original)
        assertEquals(now + 43_200, save.memories[214]!!.cooldownUntilEpoch)
        assertEquals(1_000_000, save.memories[214]!!.power)

        assertEquals(BattleOutcome.MemoryCooldown(now + 43_200),
            Battle.memoryBattle(save, p, 214, data, "654321", now + 43_200, 0, ScriptRngC()))
        assertIs<BattleOutcome.Fought>(
            Battle.memoryBattle(save, p, 214, data, "123456", now + 43_201, 7, ScriptRngC(0, 0, 0, false, 0, false)))
    }

    @Test
    fun memorySearchFailDoesNotConsumeMemoryCooldown() {
        val save = SaveGame()
        save.memories[214] = DigiMemory(0, 100)
        Battle.memoryBattle(save, greymon(), 214, data, "12345", now, 0, ScriptRngC())
        assertEquals(0, save.memories[214]!!.cooldownUntilEpoch)
        assertEquals(now, save.barcodeCooldowns["12345"])
    }

    // ── My Digimon vs my Digimon ────────────────────────────

    @Test
    fun petVsPet() {
        val a = greymon().apply { power = 100 } // Vaccine
        val b = Pet(number = 205, stage = 4, weight = 40, dp = 10, power = 300) // ExVeemon, Free
        // up=101, cp=301 → 101/402 = 25%
        val rng = ScriptRngC(99, true, 99, true, 5) // a loses → a's injury check (5: none), b won so no check
        val r = assertIs<BattleOutcome.Fought>(Battle.petBattle(a, b, data, 0, rng)).report
        assertEquals(25, r.winChance)
        assertFalse(r.won)
        assertEquals(0, rng.remaining)
        assertEquals(8, a.dp); assertEquals(8, b.dp)
        assertEquals(36, a.weight); assertEquals(36, b.weight)
        assertEquals(0, a.battleWin); assertEquals(1, a.battleTotal); assertEquals(1, a.money)
        assertEquals(1, b.battleWin); assertEquals(1, b.battleTotal); assertEquals(2, b.money)
    }

    @Test
    fun petVsPetRequiresBothReady() {
        val a = greymon()
        assertIs<BattleOutcome.NotReady>(Battle.petBattle(a, a, data, 0, ScriptRngC()))
        assertIs<BattleOutcome.NotReady>(Battle.petBattle(a, greymon().apply { asleep = true; lightOn = false }, data, 0, ScriptRngC()))
        assertIs<BattleOutcome.NotReady>(Battle.petBattle(a, Pet(number = 2, stage = 2, dp = 5), data, 0, ScriptRngC()))
    }

    @Test
    fun petVsPetWakesSleepingPetWithPenalty() {
        // Like the original battle menu, if asleep with lights on, wake up and care mistake +1
        val a = greymon()
        val b = greymon().apply { asleep = true }
        assertIs<BattleOutcome.Fought>(Battle.petBattle(a, b, data, 0, Rng.of(kotlin.random.Random(1))))
        assertFalse(b.asleep)
        assertEquals(1, b.penalty)
        assertEquals(0, a.penalty)
    }

    @Test
    fun deathXmonSpecialCase() {
        val a = Pet(number = 333, stage = 6, weight = 50, dp = 10, battleTotal = 100, power = 0)
        val b = Pet(number = 214, stage = 6, weight = 50, dp = 10, power = 1_000_000)
        val rng = ScriptRngC(50, true, 50, true, 5)
        val r = assertIs<BattleOutcome.Fought>(Battle.petBattle(a, b, data, 0, rng)).report
        assertFalse(r.won)
        assertTrue(r.forcedEvolution)
        assertEquals(data.species(333).life.toLong(), a.life)
        assertFalse(r.opponentForcedEvolution)
    }
}
