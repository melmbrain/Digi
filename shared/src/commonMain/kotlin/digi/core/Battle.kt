package digi.core

/**
 * Barcode → opponent species number (original DigimonActivity.onActivityResult:1131~1207).
 */
object Barcode {
    /** Cooldown before reusing the same code: 3 hours (original 10800000ms) */
    const val COOLDOWN_SECONDS = 10_800L

    /** Species that never appear in barcode battles (original :1199~1210): Lucemon, Impmon, 723, 724 */
    val EXCLUDED = setOf(233, 194, 723, 724)

    /**
     * Same calculation as the original:
     * - length 5 or less → d = 0
     * - Integer.parseInt on the last 5 chars; on failure, concatenate the 5 chars' char codes (UTF-16) in decimal and Double.parseDouble
     * - (int)(d % 752.0)
     *
     * In the original, if the last 5 chars parse as negative like "-1234", it fails reading the DB with a negative number.
     * Here we return -1 and the caller treats it as "search failed".
     */
    fun opponentIndex(code: String): Int {
        var d = 0.0
        if (5 < code.length) {
            val last5 = code.substring(code.length - 5)
            d = last5.toIntOrNull()?.toDouble()
                ?: last5.map { it.code.toString() }.joinToString("").toDouble()
        }
        val r = d % 752.0
        return if (r < 0.0) -1 else r.toInt()
    }
}

/** Result of one battle. For UI presentation and records. */
data class BattleReport(
    /** Opponent species number (original DigimonService.other) */
    val opponent: Int,
    /** Opponent power (+1, after type-advantage adjustment). In my-Digimon-vs-my-Digimon battles, opponent's training points+1 */
    val opponentCp: Long,
    /** My power (+1, after type-advantage adjustment) */
    val myUp: Long,
    /** Round hit chance % */
    val winChance: Int,
    /**
     * Per-round codes (original battleResult):
     * 1/5 I deal 1 damage, 2/6 mega hit deals 2 damage, 3/7 I take 1 damage, 4/8 I take 2 damage.
     * 5~8 are alternate animations of the same result (see the original DigimonService.battle animation code).
     */
    val rounds: List<Int>,
    val won: Boolean,
    /** 10% injury after a loss */
    val injured: Boolean,
    /** 1/149 special encounter (233 Lucemon / 194 Impmon). null if none */
    val specialEncounter: Int?,
    /** Evolution time pulled to now (Lucemon/Impmon route confirmed, or deathXmon) */
    val forcedEvolution: Boolean,
    /** Side b's result in my-Digimon-vs-my-Digimon battles. Always false in barcode battles */
    val opponentInjured: Boolean = false,
    val opponentForcedEvolution: Boolean = false,
)

sealed interface BattleOutcome {
    /** Pre-battle conditions not met (DP/injury/sickness/lights/non-battle species, etc.). Nothing changes */
    data class NotReady(val reason: String) : BattleOutcome

    /** Digi-Memories 12-hour cooldown in effect */
    data class MemoryCooldown(val availableAtEpoch: Long) : BattleOutcome

    /**
     * Opponent search failed (original searchFailed). Barcode on cooldown, or a non-battle/excluded species came up.
     * As in the original, when not on cooldown, this code's cooldown time is already saved even on failure.
     */
    data class SearchFailed(val onCooldown: Boolean, val opponent: Int?) : BattleOutcome

    data class Fought(val report: BattleReport) : BattleOutcome
}

object Battle {
    const val MAX_RECORD = 999
    const val MAX_MONEY = 99_999

    /** Digi-Memories cooldown 12 hours (original 43200000ms, DigimonActivity:4051) */
    const val MEMORY_COOLDOWN_SECONDS = 43_200L

    /** Barcode opponent power (original :1226~1236): Rookie 1000, Champion 2500, Ultimate 3500, Mega 5500, otherwise 15000 */
    fun opponentCp(stage: Int): Int = when (stage) {
        3 -> 1000
        4 -> 2500
        5 -> 3500
        6 -> 5500
        else -> 15000
    }

    /**
     * Type advantage (original :1250~1267). Disadvantaged side's power ×0.8 (float multiply, then truncate to integer).
     * Relations in code: Data(2) > Vaccine(1) > Virus(3) > Data(2). Free(0) is neutral.
     * @return (I'm disadvantaged, opponent is disadvantaged)
     */
    fun typeDisadvantage(myType: Int, oppType: Int): Pair<Boolean, Boolean> = when {
        myType == 1 && oppType == 2 -> true to false
        myType == 1 && oppType == 3 -> false to true
        myType == 2 && oppType == 1 -> false to true
        myType == 2 && oppType == 3 -> true to false
        myType == 3 && oppType == 1 -> true to false
        myType == 3 && oppType == 2 -> false to true
        else -> false to false
    }

    /** (long)(x * 0.8f) — original bytecode near fb:5000: float multiply, then long/int truncation */
    internal fun reduce(x: Long): Long = (x.toFloat() * 0.8f).toLong()

    /**
     * Round hit chance % = (int)((float)up / (float)(cp + up) * 100f), 0 if negative.
     * Confirmed float division from bytecode (fb DigimonActivity:5017~5030).
     */
    fun winChance(up: Long, cp: Long): Int {
        val p = (up.toFloat() / (cp + up).toFloat() * 100.0f).toInt()
        return if (p < 0) 0 else p
    }

    /**
     * Round progression (original :1272~1328). 3 HP each; RNG order: per round nextInt(100) then one nextBoolean().
     * Mega hit check: always if clicks != 0 && clicks % megahit == 0, never if clicks == 0,
     * otherwise (clicks * megahit * turn) % 23 < 11.
     */
    fun simulateRounds(winChance: Int, clicks: Long, megahit: Int, rng: Rng): List<Int> {
        val mh = megahit.coerceAtLeast(1).toLong() // only eggs have 0 (can't battle). Prevents division by 0
        fun mega(turn: Int): Boolean = when {
            clicks != 0L && clicks % mh == 0L -> true
            clicks == 0L -> false
            else -> 11 > (clicks * mh * turn) % 23
        }
        var uHp = 3
        var cHp = 3
        var turn = 0
        val out = ArrayList<Int>()
        while (uHp > 0 && cHp > 0) {
            turn++
            if (rng.nextInt(100) < winChance) {
                val m = mega(turn)
                cHp -= if (m) 2 else 1
                out += if (rng.nextBoolean()) (if (m) 6 else 5) else (if (m) 2 else 1)
            } else if (rng.nextBoolean()) {
                uHp -= 2
                out += if (mega(turn)) 8 else 4
            } else {
                uHp -= 1
                out += if (mega(turn)) 7 else 3
            }
        }
        return out
    }

    /** myHp calculation from the original battle() (DigimonService:2911~2918) */
    fun won(rounds: List<Int>): Boolean {
        var hp = 3
        for (c in rounds) {
            if (c == 3 || c == 7) hp -= 1 else if (c == 4 || c == 8) hp -= 2
        }
        return hp > 0
    }

    /** Code from the opponent's perspective (for side b's animation in my-Digimon-vs-my-Digimon battles) */
    fun mirrorCode(code: Int): Int = when (code) {
        1 -> 3; 2 -> 4; 3 -> 1; 4 -> 2; 5 -> 7; 6 -> 8; 7 -> 5; 8 -> 6
        else -> code
    }

    /**
     * Apply battle result (original DigimonService.battle():2906~2950, 3194~3222).
     * - Unless a Digi-Memories battle, DP-2, weight-4 (min minGiga).
     * - Win: wins+1, battles+1, money+2. Loss: battles+1, money+1, injury if nextInt(10)==0 (+ death count+1 if past evolution time).
     * - Caps: money 99999, record 999.
     * - deathXmon: not Digi-Memories, a loss, 100+ battles, I'm 333 and opponent is 214 → evolution time immediately.
     * - Lucemon/Impmon route: flag set and won, In-Training II (stage 2) → evolution time immediately (flag kept). Otherwise both cleared.
     * The original records win/loss/money/injury on the "current Digimon" even in Digi-Memories battles — kept as is.
     *
     * @return (injured, evolution time forced)
     */
    internal fun applyResult(
        pet: Pet, species: Species, won: Boolean, opponent: Int, memoryMode: Boolean, rng: Rng,
    ): Pair<Boolean, Boolean> {
        if (!memoryMode) {
            // The original allowed negative DP (a bug bypassing the dp==0 check), but we stop at 0.
            pet.dp = (pet.dp - 2).coerceAtLeast(0)
            pet.weight -= 4
            if (pet.weight < species.minGiga) pet.weight = species.minGiga
        }
        var injured = false
        if (won) {
            pet.battleWin += 1
            pet.battleTotal += 1
            pet.money += 2
        } else {
            pet.battleTotal += 1
            pet.money += 1
            if (rng.nextInt(10) == 0) {
                pet.injured = true
                injured = true
                if (pet.life > species.life) pet.deathCount += 1
            }
        }
        if (MAX_MONEY < pet.money) pet.money = MAX_MONEY
        if (MAX_RECORD < pet.battleTotal) pet.battleTotal = MAX_RECORD
        if (MAX_RECORD < pet.battleWin) pet.battleWin = MAX_RECORD

        var forced = false
        if (!won && !memoryMode && 99 < pet.battleTotal && pet.number == 333 && opponent == 214) {
            pet.life = species.life.toLong() // M_life = M_EVOTIME
            forced = true
        }
        if ((pet.lucemonRoute || pet.impmonRoute) && won && pet.stage == 2) {
            pet.life = species.life.toLong()
            forced = true
        } else {
            pet.lucemonRoute = false
            pet.impmonRoute = false
        }
        return injured to forced
    }

    /** Shared handling for barcode/Digi-Memories (whole original onActivityResult) */
    private fun fightBarcode(
        save: SaveGame, pet: Pet, petSpecies: Species, data: GameData, code: String, nowEpoch: Long,
        up: Long, megahit: Int, clicks: Long, memoryMode: Boolean, rng: Rng,
    ): BattleOutcome {
        val last = save.barcodeCooldowns[code] ?: 0L
        if (!(Barcode.COOLDOWN_SECONDS < nowEpoch - last)) {
            return BattleOutcome.SearchFailed(onCooldown = true, opponent = null)
        }
        // The original saves first, regardless of whether the search succeeds (:1176)
        save.barcodeCooldowns[code] = nowEpoch
        val idx = Barcode.opponentIndex(code)
        if (idx !in 0 until data.speciesCount) return BattleOutcome.SearchFailed(false, null)
        val opp = data.species(idx)
        if (!opp.battle || opp.number in Barcode.EXCLUDED) return BattleOutcome.SearchFailed(false, idx)

        var oppType = opp.type
        var up2 = up + 1
        var cp2 = (opponentCp(opp.stage) + 1).toLong()
        var other = idx
        var special: Int? = null
        // Original :1240~1252 — new Random().nextInt(149) up to twice
        if (50 == rng.nextInt(149)) {
            cp2 = 3500; oppType = 1; other = 233; special = 233
            pet.lucemonRoute = true
        } else if (53 == rng.nextInt(149)) {
            cp2 = 1000; oppType = 3; other = 194; special = 194
            pet.impmonRoute = true
        }
        // The original uses the "current Digimon"'s attribute (M_Type) for type advantage even in Digi-Memories battles
        val (meDown, oppDown) = typeDisadvantage(petSpecies.type, oppType)
        if (meDown) up2 = reduce(up2)
        if (oppDown) cp2 = reduce(cp2)
        val chance = winChance(up2, cp2)
        val rounds = simulateRounds(chance, clicks, megahit, rng)
        val won = won(rounds)
        save.seen += other
        val (injured, forced) = applyResult(pet, petSpecies, won, other, memoryMode, rng)
        return BattleOutcome.Fought(BattleReport(other, cp2, up2, chance, rounds, won, injured, special, forced))
    }

    /**
     * Barcode battle (3rd item in the training menu, original :3145~3200 + onActivityResult).
     * Call after entering the menu via [Training.enter] (wake-up, DP/sickness/injury checks).
     *
     * @param clickCount shakes during the 4 seconds before battle (original M_click). TODO(watch-pedometer): replace with step count.
     */
    fun barcodeBattle(
        save: SaveGame, pet: Pet, data: GameData, code: String, nowEpoch: Long, clickCount: Long, rng: Rng,
    ): BattleOutcome {
        if (pet.isEgg || pet.isDead) return BattleOutcome.NotReady("not available")
        // Original :3146 D_kega || dp < 1 (sickness/lights/sleep are filtered at menu entry)
        if (pet.injured || pet.dp < 1) return BattleOutcome.NotReady("injured or no DP")
        if (pet.sick) return BattleOutcome.NotReady("sick")
        val species = data.species(pet.number)
        // At 999 wins, shake count = megahit (original :3166)
        val clicks = if (pet.battleWin == 999) species.megahit.toLong() else clickCount
        return fightBarcode(save, pet, species, data, code, nowEpoch, pet.power, species.megahit, clicks, false, rng)
    }

    /**
     * Digi-Memories battle (original searchDM:3620 + f21dm branch).
     * Barcode battle using a past species' recorded training points and that species' megahit. DP/weight don't decrease, but
     * win/loss/money/injury are recorded on the current Digimon (as in the original). Once per 12 hours.
     * On search failure, the memory cooldown is not written (the original only updates it in battle()).
     */
    fun memoryBattle(
        save: SaveGame, pet: Pet, memorySpecies: Int, data: GameData, code: String, nowEpoch: Long,
        clickCount: Long, rng: Rng,
    ): BattleOutcome {
        if (pet.isEgg || pet.isDead) return BattleOutcome.NotReady("not available")
        val mem = save.memories[memorySpecies] ?: return BattleOutcome.NotReady("no such memory")
        if (!memoryAvailable(mem, nowEpoch)) return BattleOutcome.MemoryCooldown(mem.cooldownUntilEpoch)
        val species = data.species(pet.number)
        val memMegahit = data.species(memorySpecies).megahit
        val out = fightBarcode(save, pet, species, data, code, nowEpoch, mem.power, memMegahit, clickCount, true, rng)
        if (out is BattleOutcome.Fought) markMemoryUsed(mem, nowEpoch)
        return out
    }

    /**
     * New: pedometer random encounter. A wild opponent of the same stage (battle-capable, not one of the special
     * barcode exclusions); null if there is none for this stage.
     */
    fun encounterOpponent(data: GameData, stage: Int, rng: Rng): Int? {
        val pool = data.species.filter { it.battle && it.stage == stage && it.number !in Barcode.EXCLUDED }
        return if (pool.isEmpty()) null else pool[rng.nextInt(pool.size)].number
    }

    /**
     * New: battle against a random encounter. Same formula and results as a barcode battle against that species
     * (no barcode cooldown, no Lucemon/Impmon specials).
     */
    fun encounterBattle(save: SaveGame, pet: Pet, data: GameData, opponent: Int, clickCount: Long, rng: Rng): BattleOutcome {
        if (pet.isEgg || pet.isDead) return BattleOutcome.NotReady("not available")
        if (pet.injured || pet.dp < 1) return BattleOutcome.NotReady("injured or no DP")
        if (pet.sick) return BattleOutcome.NotReady("sick")
        val species = data.species(pet.number)
        val opp = data.species(opponent)
        val clicks = if (pet.battleWin == 999) species.megahit.toLong() else clickCount
        var up = pet.power + 1
        var cp = (opponentCp(opp.stage) + 1).toLong()
        val (meDown, oppDown) = typeDisadvantage(species.type, opp.type)
        if (meDown) up = reduce(up)
        if (oppDown) cp = reduce(cp)
        val chance = winChance(up, cp)
        val rounds = simulateRounds(chance, clicks, species.megahit, rng)
        val won = won(rounds)
        save.seen += opponent
        val (injured, forced) = applyResult(pet, species, won, opponent, false, rng)
        return BattleOutcome.Fought(BattleReport(opponent, cp, up, chance, rounds, won, injured, null, forced))
    }

    /** Original: 43200000 < now - countDown. Here cooldownUntil = countDown + 12h */
    fun memoryAvailable(mem: DigiMemory, nowEpoch: Long): Boolean = nowEpoch > mem.cooldownUntilEpoch

    /** Original battle():3207 — only entered when available, so always countDown = now */
    fun markMemoryUsed(mem: DigiMemory, nowEpoch: Long) {
        mem.cooldownUntilEpoch = nowEpoch + MEMORY_COOLDOWN_SECONDS
    }

    /** Whether the pet can battle (for my-Digimon-vs-my-Digimon, original callNetwork:3448 + training menu conditions) */
    fun readyForPetBattle(pet: Pet, species: Species): String? = when {
        pet.isEgg || pet.isDead -> "not available"
        !species.battle -> "species cannot battle"
        !pet.lightOn -> "lights off"
        pet.dp < 1 -> "no DP"
        pet.sick -> "sick"
        pet.injured -> "injured"
        else -> null
    }

    /**
     * New: my-Digimon-vs-my-Digimon battle (PORTING_PLAN chapter 7).
     * Uses the barcode battle formula from a's perspective. Opponent CP = b's training points + 1 (symmetric with the original's up+1).
     * Type advantage applied to both sides per the original table. Mega hit check uses a's shake count/megahit
     * (at 999 wins a always mega-hits). No special encounters (Lucemon/Impmon).
     * Original battle() result applied to both (DP-2, weight-4, win/loss, 10% injury for the loser) — DP cost limits how often.
     * Injury RNG order: a → b. If asleep, wake up like the original battle menu (if lights on, care mistake +1 each).
     */
    fun petBattle(a: Pet, b: Pet, data: GameData, clickCountA: Long, rng: Rng): BattleOutcome {
        if (a === b) return BattleOutcome.NotReady("same pet")
        val sa = data.species(a.number)
        val sb = data.species(b.number)
        if (a.lightOn) Care.wakeIfAsleep(a)
        if (b.lightOn) Care.wakeIfAsleep(b)
        readyForPetBattle(a, sa)?.let { return BattleOutcome.NotReady("A: $it") }
        readyForPetBattle(b, sb)?.let { return BattleOutcome.NotReady("B: $it") }
        var up = a.power + 1
        var cp = b.power + 1
        val (aDown, bDown) = typeDisadvantage(sa.type, sb.type)
        if (aDown) up = reduce(up)
        if (bDown) cp = reduce(cp)
        val chance = winChance(up, cp)
        val clicks = if (a.battleWin == 999) sa.megahit.toLong() else clickCountA
        val rounds = simulateRounds(chance, clicks, sa.megahit, rng)
        val aWon = won(rounds)
        val (aInj, aForced) = applyResult(a, sa, aWon, b.number, false, rng)
        val (bInj, bForced) = applyResult(b, sb, !aWon, a.number, false, rng)
        return BattleOutcome.Fought(
            BattleReport(b.number, cp, up, chance, rounds, aWon, aInj, null, aForced, bInj, bForced),
        )
    }
}
