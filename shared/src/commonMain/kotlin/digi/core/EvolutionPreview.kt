package digi.core

/**
 * Evolution route preview (new feature).
 *
 * Follows the decision tree in [EvolutionTable] to extract every reachable evolution and its conditions.
 * Unlike the actual check ([OriginalEvolution.decide]), it changes no state and rolls no RNG:
 * chance checks like advanceEvo are shown as [Status.CHANCE] with a probability (%).
 */
object EvolutionPreview {

    enum class Status { MET, UNMET, CHANCE }

    /** Human-readable evolution condition (the UI turns it into text) */
    sealed interface Req {
        /** Training count in the current form (D_tranningCount) */
        data class Training(val min: Int? = null, val max: Int? = null) : Req
        /** Care mistakes (D_penalty) */
        data class Penalty(val min: Int? = null, val max: Int? = null) : Req
        /** Cumulative battle count */
        data class Battles(val min: Int? = null, val max: Int? = null) : Req
        /** A previous stage was a specific species */
        data class PastForm(val stage: Int, val number: Int, val negated: Boolean = false) : Req
        /** advanceEvo chance check. 30+ battles, once per form. success=false is the "if the check fails" path */
        data class Roll(val percent: Int, val success: Boolean) : Req
        /** ultEvo: 100+ battles + care mistakes ≤ 1 (once per form). passed=false is the not-met path */
        data class UltCheck(val passed: Boolean) : Req
        /** Barcode battle special encounter (Lucemon/Impmon route) */
        data class SpecialRoute(val number: Int) : Req
        data class AnyOf(val options: List<Req>) : Req
        data class AllOf(val parts: List<Req>) : Req
    }

    data class Branch(
        val to: Int,
        /** Conditions for this evolution (all must be met) */
        val requirements: List<Req>,
        /** Whether this evolution happens if evolution time arrives in the current state */
        val status: Status,
        /** Probability (%) when status is CHANCE */
        val chancePercent: Int? = null,
        /** Whether the species is discovered in the Digidex. If false, the UI hides the name as "???" and the image with [Dex.silhouette] */
        val discovered: Boolean = true,
    )

    data class Preview(
        val from: Int,
        val branches: List<Branch>,
        /** Seconds until evolution. null if there's no evolution rule (final form, etc.) */
        val secondsUntilEvolution: Long?,
    )

    fun of(pet: Pet, save: SaveGame, data: GameData): Preview {
        val node = OriginalEvolution.rule(pet.number)
            ?: return Preview(pet.number, emptyList(), null)
        val ev = Evaluator(pet, save)
        val raw = mutableListOf<Branch>()
        walk(node, emptyList(), ev, raw)

        // If a special encounter flag is set, rookieEvo unconditionally goes that way (original :5758)
        val forced = when {
            node is EvoNode.Rookie && pet.lucemonRoute -> OriginalEvolution.LUCEMON
            node is EvoNode.Rookie && pet.impmonRoute -> OriginalEvolution.IMPMON
            else -> null
        }
        val branches = if (forced != null) {
            raw.map { it.copy(status = Status.UNMET, chancePercent = null) } +
                Branch(forced, listOf(Req.SpecialRoute(forced)), Status.MET)
        } else {
            mergeSameTarget(raw)
        }.map { it.copy(discovered = Dex.isDiscovered(save, it.to)) }

        val evoTime = if (pet.stage == 1) STAGE1_EVOLUTION_SECONDS else data.species(pet.number).life.toLong()
        val remaining = if (pet.isEgg) null else (evoTime - pet.life).coerceAtLeast(0)
        return Preview(pet.number, branches, remaining)
    }

    /** Original stage 1 evolution time (DigimonService:929) */
    private const val STAGE1_EVOLUTION_SECONDS = 3600L

    // ── Tree traversal ────────────────────────────────

    private fun walk(node: EvoNode, path: List<Pair<Req, Tri>>, ev: Evaluator, out: MutableList<Branch>) {
        fun leaf(to: Int, extra: List<Pair<Req, Tri>> = emptyList()) {
            val all = path + extra
            out += Branch(to, all.map { it.first }, combine(all.map { it.second }), chanceOf(all.map { it.second }))
        }
        when (node) {
            EvoNode.Stay -> Unit
            is EvoNode.Go -> leaf(node.to)
            is EvoNode.Hatch -> leaf(node.to)
            is EvoNode.If -> {
                val (req, tri) = ev.describe(node.cond)
                walk(node.then, path + (req to tri), ev, out)
                val (nreq, ntri) = ev.describe(EvoCond.Not(node.cond))
                walk(node.otherwise, path + (nreq to ntri), ev, out)
            }
            is EvoNode.Rookie -> {
                // Original rookieEvo: care mistakes 0~2 / 3~5 / 6+
                val p = ev.pet.penalty
                leaf(node.a, listOf(Req.Penalty(max = 2) to Tri.of(p <= 2)))
                leaf(node.b, listOf(Req.Penalty(min = 3, max = 5) to Tri.of(p in 3..5)))
                leaf(node.c, listOf(Req.Penalty(min = 6) to Tri.of(p >= 6)))
            }
            is EvoNode.Champ -> fourWay(node.a, node.b, node.c, node.d, ::leaf,
                first = Req.Training(min = 25) to Tri.of(24 < ev.pet.trainingCount),
                firstNot = Req.Training(max = 24) to Tri.of(24 >= ev.pet.trainingCount),
                penaltyLimit = 3, penalty = ev.pet.penalty)
            is EvoNode.Perfect -> fourWay(node.a, node.b, node.c, node.d, ::leaf,
                first = Req.Battles(min = 40) to Tri.of(39 < ev.pet.battleTotal),
                firstNot = Req.Battles(max = 39) to Tri.of(39 >= ev.pet.battleTotal),
                penaltyLimit = 3, penalty = ev.pet.penalty)
            is EvoNode.Ulti -> fourWay(node.a, node.b, node.c, node.d, ::leaf,
                first = Req.Battles(min = 80) to Tri.of(79 < ev.pet.battleTotal),
                firstNot = Req.Battles(max = 79) to Tri.of(79 >= ev.pet.battleTotal),
                penaltyLimit = 2, penalty = ev.pet.penalty)
        }
    }

    /** Shared by champEvo/perfectEvo/ultiEvo: (first condition × care mistakes ≤ limit) 4 branches */
    private fun fourWay(
        a: Int, b: Int, c: Int, d: Int,
        leaf: (Int, List<Pair<Req, Tri>>) -> Unit,
        first: Pair<Req, Tri>, firstNot: Pair<Req, Tri>,
        penaltyLimit: Int, penalty: Int,
    ) {
        val good = Req.Penalty(max = penaltyLimit) to Tri.of(penalty <= penaltyLimit)
        val bad = Req.Penalty(min = penaltyLimit + 1) to Tri.of(penalty > penaltyLimit)
        leaf(a, listOf(first, good))
        leaf(b, listOf(first, bad))
        leaf(c, listOf(firstNot, good))
        leaf(d, listOf(firstNot, bad))
    }

    /** Multiple paths leading to the same result are merged into one (conditions become AnyOf) */
    private fun mergeSameTarget(raw: List<Branch>): List<Branch> =
        raw.groupBy { it.to }.map { (to, list) ->
            if (list.size == 1) return@map list[0]
            val status = when {
                list.any { it.status == Status.MET } -> Status.MET
                list.any { it.status == Status.CHANCE } -> Status.CHANCE
                else -> Status.UNMET
            }
            val chance = if (status == Status.CHANCE) list.mapNotNull { it.chancePercent }.maxOrNull() else null
            val options = list.map { b -> b.requirements.singleOrNull() ?: Req.AllOf(b.requirements) }
            Branch(to, listOf(Req.AnyOf(options)), status, chance)
        }

    // ── Three-valued logic (met / not met / chance) ─────────

    private sealed interface Tri {
        data object True : Tri
        data object False : Tri
        data class Chance(val p: Int) : Tri

        companion object {
            fun of(b: Boolean): Tri = if (b) True else False
        }
    }

    private fun combine(parts: List<Tri>): Status = when {
        parts.any { it == Tri.False } -> Status.UNMET
        parts.any { it is Tri.Chance } -> Status.CHANCE
        else -> Status.MET
    }

    private fun chanceOf(parts: List<Tri>): Int? {
        if (parts.any { it == Tri.False }) return null
        val chances = parts.filterIsInstance<Tri.Chance>()
        if (chances.isEmpty()) return null
        // The original checks once per form → effectively one chance condition per path
        return chances.fold(100) { acc, c -> acc * c.p / 100 }
    }

    private fun and(a: Tri, b: Tri): Tri = when {
        a == Tri.False || b == Tri.False -> Tri.False
        a is Tri.Chance && b is Tri.Chance -> Tri.Chance(a.p * b.p / 100)
        a is Tri.Chance -> a
        b is Tri.Chance -> b
        else -> Tri.True
    }

    private fun or(a: Tri, b: Tri): Tri = when {
        a == Tri.True || b == Tri.True -> Tri.True
        a is Tri.Chance && b is Tri.Chance -> Tri.Chance(100 - (100 - a.p) * (100 - b.p) / 100)
        a is Tri.Chance -> a
        b is Tri.Chance -> b
        else -> Tri.False
    }

    private fun not(a: Tri): Tri = when (a) {
        Tri.True -> Tri.False
        Tri.False -> Tri.True
        is Tri.Chance -> Tri.Chance(100 - a.p)
    }

    private class Evaluator(val pet: Pet, val save: SaveGame) {

        /** Success probability if advanceEvo checked now. null if the check is unavailable (under 30 battles/already used) */
        fun advancePercent(): Int? {
            if (30 > pet.battleTotal.toShort() || pet.cantEvolve) return null
            val pendulum = if (pet.pendulum) 10 else 0
            return (OriginalEvolution.digitamaRate(save) + OriginalEvolution.battleRate(pet) + pendulum).coerceIn(0, 100)
        }

        fun describe(c: EvoCond): Pair<Req, Tri> = when (c) {
            is EvoCond.Past -> Req.PastForm(c.stage, c.number) to Tri.of(pet.pastEvo[c.stage] == c.number)
            is EvoCond.TrainGt -> Req.Training(min = c.n + 1) to Tri.of(c.n < pet.trainingCount)
            is EvoCond.PenaltyLt -> Req.Penalty(max = c.n - 1) to Tri.of(c.n > pet.penalty)
            EvoCond.Advance -> {
                val p = advancePercent()
                Req.Roll(p ?: 0, success = true) to (if (p == null) Tri.False else Tri.Chance(p))
            }
            EvoCond.UltEvo -> {
                val ok = !pet.cantEvolve && 100 <= pet.battleTotal.toShort() && 1 >= pet.penalty
                Req.UltCheck(passed = true) to Tri.of(ok)
            }
            is EvoCond.Not -> negate(c.c)
            is EvoCond.And -> {
                val (ra, ta) = describe(c.a)
                val (rb, tb) = describe(c.b)
                Req.AllOf(flatAll(ra) + flatAll(rb)) to and(ta, tb)
            }
            is EvoCond.Or -> {
                val (ra, ta) = describe(c.a)
                val (rb, tb) = describe(c.b)
                Req.AnyOf(flatAny(ra) + flatAny(rb)) to or(ta, tb)
            }
        }

        private fun negate(c: EvoCond): Pair<Req, Tri> = when (c) {
            is EvoCond.Past -> Req.PastForm(c.stage, c.number, negated = true) to Tri.of(pet.pastEvo[c.stage] != c.number)
            is EvoCond.TrainGt -> Req.Training(max = c.n) to Tri.of(c.n >= pet.trainingCount)
            is EvoCond.PenaltyLt -> Req.Penalty(min = c.n) to Tri.of(c.n <= pet.penalty)
            EvoCond.Advance -> {
                // Check unavailable (under 30 battles etc.) also goes to the "fail" path (original advanceEvo returns false)
                val p = advancePercent()
                Req.Roll(p ?: 0, success = false) to (if (p == null) Tri.True else Tri.Chance(100 - p))
            }
            EvoCond.UltEvo -> {
                val ok = !pet.cantEvolve && 100 <= pet.battleTotal.toShort() && 1 >= pet.penalty
                Req.UltCheck(passed = false) to Tri.of(!ok)
            }
            is EvoCond.Not -> describe(c.c)
            // De Morgan
            is EvoCond.And -> describe(EvoCond.Or(EvoCond.Not(c.a), EvoCond.Not(c.b)))
            is EvoCond.Or -> describe(EvoCond.And(EvoCond.Not(c.a), EvoCond.Not(c.b)))
        }

        private fun flatAll(r: Req) = if (r is Req.AllOf) r.parts else listOf(r)
        private fun flatAny(r: Req) = if (r is Req.AnyOf) r.options else listOf(r)
    }
}
