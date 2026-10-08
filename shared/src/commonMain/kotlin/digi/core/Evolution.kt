package digi.core

import kotlin.math.floor

/**
 * Original evolution rules (DigimonService.evolution(short number), :3239~5756).
 *
 * The original is 2,500 lines of if statements per species number. analysis/tools/extract_evolution.py
 * extracts this into species number → decision tree ([EvoNode]) generated in EvolutionTable.kt; here we only interpret the tree.
 * Human-readable table: analysis/evolution_table.md
 *
 * Differences from the original
 * - Removed advanceEvo's AndroGochi install bonus (+10) (PORTING_PLAN ch. 7 decision).
 * - No saving (saveOrload "system"/"backup") right after advanceEvo/ultEvo checks. Saving is the engine's job.
 * - The original pastEvo.get(k) crashed with NullPointerException when missing; here it's treated as "no match".
 * - Eggs (numbers 24/25/227/228/736) are hatched inside evolution() in the original too (setDigimon, :3251~3338).
 *   In this case [EvolutionDecision.Evolve] is returned, but it's hatching, not the evolution2 animation,
 *   so the engine must distinguish via [hatchTarget] and do hatch initialization (care mistakes/death count 0, penaltySleep −1, full DP,
 *   hunger timer 0, strength timer = callCycle, alarms cleared, life = 1 + lifeCarry).
 */
object OriginalEvolution : EvolutionRule {

    override fun decide(pet: Pet, save: SaveGame, rng: Rng): EvolutionDecision {
        val node = EVOLUTION_TABLE[pet.number] ?: return EvolutionDecision.Stay
        return Interpreter(pet, save, rng).eval(node)
    }

    /** Species number to hatch if this is an egg number, otherwise null (original DigimonService:3251~3338) */
    fun hatchTarget(egg: Int): Int? = (EVOLUTION_TABLE[egg] as? EvoNode.Hatch)?.to

    /** Species numbers with rules in the table (subject to evolution checks) */
    val speciesWithRules: Set<Int> get() = EVOLUTION_TABLE.keys

    internal fun rule(number: Int): EvoNode? = EVOLUTION_TABLE[number]

    // ── Helpers (original DigimonService:5757~5980) ───────────────

    /** Original battleRate (:5911). Per bytecode: float division → floor → (int) → (byte) */
    fun battleRate(pet: Pet): Int {
        val win = pet.battleWin.toShort().toFloat()
        val total = pet.battleTotal.toShort().toFloat()
        val temp = floor((win / total * 100.0f).toDouble()).toInt().toByte().toInt()
        return when {
            99 < temp -> 60
            79 < temp -> 50
            69 < temp -> 40
            39 < temp -> 20
            else -> 0
        }
    }

    /** Original digitamaRate (:5928) */
    fun digitamaRate(save: SaveGame): Int = when {
        9 < save.digitama -> 30
        4 < save.digitama -> 20
        save.digitama > 0 -> 10
        else -> 0
    }

    /**
     * Original advanceEvo (:5945). Chance check for higher evolutions such as Ultimate/Mega.
     * Under 30 battles or check already used (cantEvo): simply fails — nothing is changed in that case.
     * Otherwise sets death count 15, cantEvo = true, then rolls once (same even on success).
     */
    fun advanceEvo(pet: Pet, save: SaveGame, rng: Rng): Boolean {
        if (30 > pet.battleTotal.toShort() || pet.cantEvolve) return false
        pet.deathCount = 15
        val pendulum = if (pet.pendulum) 10 else 0
        // Original: digitamaRate() + (battleRate() + evoRate) + (AndroGochi ? 10 : 0) ← AndroGochi removed
        val rate = digitamaRate(save) + battleRate(pet) + pendulum
        pet.cantEvolve = true
        return rate > rng.nextInt(100)
    }

    /** Original ultEvo (:5973). Using the check sets cantEvo/death count 15. 100+ battles + care mistakes ≤ 1 */
    fun ultEvo(pet: Pet): Boolean {
        if (pet.cantEvolve) return false
        pet.cantEvolve = true
        pet.deathCount = 15
        return 100 <= pet.battleTotal.toShort() && 1 >= pet.penalty
    }

    private class Interpreter(val pet: Pet, val save: SaveGame, val rng: Rng) {

        fun eval(node: EvoNode): EvolutionDecision = when (node) {
            EvoNode.Stay -> EvolutionDecision.Stay
            is EvoNode.Go -> EvolutionDecision.Evolve(node.to)
            is EvoNode.Hatch -> EvolutionDecision.Evolve(node.to)
            is EvoNode.If -> eval(if (test(node.cond)) node.then else node.otherwise)
            is EvoNode.Rookie -> EvolutionDecision.Evolve(rookie(node))
            is EvoNode.Champ -> EvolutionDecision.Evolve(
                // Original champEvo (:5780): 24 < training, 4 > care mistakes
                pick(24 < pet.trainingCount, 4 > pet.penalty, node.a, node.b, node.c, node.d),
            )
            is EvoNode.Perfect -> EvolutionDecision.Evolve(
                // Original perfectEvo (:5797): 39 < battles, 4 > care mistakes
                pick(39 < pet.battleTotal, 4 > pet.penalty, node.a, node.b, node.c, node.d),
            )
            is EvoNode.Ulti -> EvolutionDecision.Evolve(
                // Original ultiEvo (:5814): 79 < battles, 3 > care mistakes
                pick(79 < pet.battleTotal, 3 > pet.penalty, node.a, node.b, node.c, node.d),
            )
        }

        /** Original rookieEvo (:5757). Special encounter flags take priority and are cleared when used. */
        private fun rookie(n: EvoNode.Rookie): Int {
            if (pet.lucemonRoute) {
                pet.lucemonRoute = false
                return LUCEMON
            }
            if (pet.impmonRoute) {
                pet.impmonRoute = false
                return IMPMON
            }
            return when {
                pet.penalty < 3 -> n.a
                pet.penalty < 6 -> n.b
                else -> n.c
            }
        }

        private fun pick(first: Boolean, good: Boolean, a: Int, b: Int, c: Int, d: Int): Int =
            if (first) (if (good) a else b) else (if (good) c else d)

        /** As in the original, && and || short-circuit (advanceEvo/ultEvo have side effects) */
        fun test(c: EvoCond): Boolean = when (c) {
            is EvoCond.Past -> pet.pastEvo[c.stage] == c.number
            is EvoCond.TrainGt -> c.n < pet.trainingCount
            is EvoCond.PenaltyLt -> c.n > pet.penalty
            EvoCond.Advance -> advanceEvo(pet, save, rng)
            EvoCond.UltEvo -> ultEvo(pet)
            is EvoCond.Not -> !test(c.c)
            is EvoCond.And -> test(c.a) && test(c.b)
            is EvoCond.Or -> test(c.a) || test(c.b)
        }
    }

    /** Result of rookieEvo's lucemon flag (original :5760) */
    const val LUCEMON = 233
    /** Result of rookieEvo's impmon flag (original :5765) */
    const val IMPMON = 194
}

/** Node of the evolution decision tree. Generated by EvolutionTable.kt. */
sealed interface EvoNode {
    /** Nothing happens (original return) */
    data object Stay : EvoNode
    /** evolution2(to) */
    data class Go(val to: Int) : EvoNode
    /** Egg hatching setDigimon(to) */
    data class Hatch(val to: Int) : EvoNode
    /** rookieEvo(a, b, c): care mistakes 0~2 / 3~5 / 6+ */
    data class Rookie(val a: Int, val b: Int, val c: Int) : EvoNode
    /** champEvo(a, b, c, d) */
    data class Champ(val a: Int, val b: Int, val c: Int, val d: Int) : EvoNode
    /** perfectEvo(a, b, c, d) */
    data class Perfect(val a: Int, val b: Int, val c: Int, val d: Int) : EvoNode
    /** ultiEvo(a, b, c, d) */
    data class Ulti(val a: Int, val b: Int, val c: Int, val d: Int) : EvoNode
    data class If(val cond: EvoCond, val then: EvoNode, val otherwise: EvoNode) : EvoNode
}

/** Evolution condition expression */
sealed interface EvoCond {
    /** pastEvo[stage] == number */
    data class Past(val stage: Int, val number: Int) : EvoCond
    /** n < D_tranningCount */
    data class TrainGt(val n: Int) : EvoCond
    /** n > D_penalty */
    data class PenaltyLt(val n: Int) : EvoCond
    /** advanceEvo() — has side effects */
    data object Advance : EvoCond
    /** ultEvo() — has side effects */
    data object UltEvo : EvoCond
    data class Not(val c: EvoCond) : EvoCond
    data class And(val a: EvoCond, val b: EvoCond) : EvoCond
    data class Or(val a: EvoCond, val b: EvoCond) : EvoCond
}
