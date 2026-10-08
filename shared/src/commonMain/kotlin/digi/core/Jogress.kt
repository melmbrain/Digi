package digi.core

/**
 * Jogress (DNA digivolution) — solo version (PORTING_PLAN ch. 6 combination table, ch. 7 decisions).
 *
 * In the original, the server decided the result species (RoomActivity:281 → DigimonService.jogEvo:2852).
 * Here we use only the 7 combinations restored from the strategy chart that are feasible with the v1.28 DB. Combinations are symmetric (A+B = B+A).
 * If not in the table, same result as the original "mismatch" screen (no change).
 *
 * Partner:
 * - Another Digimon being raised → merged and removed on success ([JogressResult.Success.consumePartnerSlotId])
 * - Digi-Memories record → the record remains, but a 12-hour cooldown is used instead (new decision, a path not in the original)
 *
 * Evolution itself (species replacement, setDefault) is handled by Lifecycle. The original setDefault (DigimonService:1882)
 * gives DP=0 for Jogress, and training point bonus Ultimate +250 / Mega +1000 (normal evolution: +1000 / +2000).
 */
object Jogress {

    data class Recipe(val a: Int, val b: Set<Int>, val result: Int)

    /** The 7 feasible entries from the PORTING_PLAN ch. 6 table (numbers are the table's #) */
    val RECIPES: List<Recipe> = listOf(
        Recipe(205, setOf(675, 135), 206),      // #1 ExVeemon + Snimon/Tyrannomon → Paildramon
        Recipe(69, setOf(70), 88),              // #3 WarGreymon + MetalGarurumon → Omegamon
        Recipe(360, setOf(65), 361),            // #5 BlackMegaloGrowmon + Knightmon → ChaosDukemon
        Recipe(56, setOf(340, 167, 205), 143),  // #6 Greymon + Coredramon (Blue)/Devidramon/ExVeemon → SkullGreymon
        Recipe(360, setOf(67), 184),            // #9 BlackMegaloGrowmon + Megadramon → BlackWarGreymon
        Recipe(658, setOf(303), 427),           // #10 Gigadramon + Cerberumon → BlackMetalGarurumon
        Recipe(184, setOf(427), 434),           // #11 BlackWarGreymon + BlackMetalGarurumon → Omegamon Zwart
    )

    /** Jogress result of two species. null if none (= mismatch) */
    fun resultOf(x: Int, y: Int): Int? = RECIPES.firstOrNull {
        (it.a == x && y in it.b) || (it.a == y && x in it.b)
    }?.result

    sealed interface Partner {
        /** Another Digimon raised on the same device */
        data class Slot(val slotId: String) : Partner
        /** Digi-Memories record (species number) */
        data class Memory(val species: Int) : Partner
    }

    sealed interface JogressResult {
        /** Conditions not met (original deny). Nothing changes */
        data class Denied(val reason: String) : JogressResult
        /** Not in the combination table (original SystemPix2.mismatch). Nothing changes */
        data object Mismatch : JogressResult
        /**
         * Success. What the caller (engine/Lifecycle) must do:
         * 1) Evolve the initiating pet to [resultSpecies] (Jogress setDefault: DP=0, power bonus 250/1000, life=1)
         * 2) Delete the slot [consumePartnerSlotId] if present
         */
        data class Success(val resultSpecies: Int, val consumePartnerSlotId: String?) : JogressResult
    }

    /**
     * Whether Jogress is possible (original callNetwork, DigimonActivity:3445~3462 + battle menu entry conditions).
     * Not injured, DP ≥ 1, battle-capable species, Jogress-capable species, DP > MaxDP - 2 (i.e. DP ≥ MaxDP-1).
     * The battle menu opens only with lights on, and confirming wakes the pet if asleep (care mistake +1, handled by [attempt]).
     * The original doesn't check sickness.
     */
    fun readiness(pet: Pet, species: Species): String? = when {
        pet.isEgg || pet.isDead -> "not available"
        !pet.lightOn -> "lights off"
        pet.injured || 1 > pet.dp || !species.battle -> "injured, no DP or cannot battle"
        !species.jogress -> "species cannot jogress"
        !(species.maxDp - 2 < pet.dp) -> "DP not full"
        else -> null
    }

    /**
     * Apply a success result (original jogEvo:2890~2895): evolution2(result) → M_life = 1, delete partner slot.
     * Lifecycle.evolve(jogress = true) handles setDefault's Jogress branch (DP 0, bonus 250/1000).
     * @return the evolved pet. If the result isn't Success, does nothing and returns null
     */
    fun apply(save: SaveGame, slotId: String, result: JogressResult, data: GameData): Pet? {
        if (result !is JogressResult.Success) return null
        val slot = save.pets.firstOrNull { it.id == slotId } ?: return null
        Lifecycle.evolve(slot.pet, result.resultSpecies, data, jogress = true)
        slot.pet.life = 1 // original jogEvo: M_life.SetValue(1) after evolution2
        result.consumePartnerSlotId?.let { id -> save.pets.removeAll { it.id == id } }
        return slot.pet
    }

    /**
     * Attempt Jogress.
     * @param slotId slot of the initiating pet
     */
    fun attempt(save: SaveGame, slotId: String, partner: Partner, data: GameData, nowEpoch: Long): JogressResult {
        val slot = save.pets.firstOrNull { it.id == slotId } ?: return JogressResult.Denied("no such pet")
        val pet = slot.pet
        // Original: confirming in the battle menu wakes the pet if asleep (care mistake +1). With lights off the menu doesn't open at all
        if (pet.lightOn) Care.wakeIfAsleep(pet)
        readiness(pet, data.species(pet.number))?.let { return JogressResult.Denied(it) }

        when (partner) {
            is Partner.Slot -> {
                if (partner.slotId == slotId) return JogressResult.Denied("same pet")
                val other = save.pets.firstOrNull { it.id == partner.slotId }
                    ?: return JogressResult.Denied("no such partner")
                if (other.pet.lightOn) Care.wakeIfAsleep(other.pet)
                readiness(other.pet, data.species(other.pet.number))?.let { return JogressResult.Denied("partner: $it") }
                val result = resultOf(pet.number, other.pet.number) ?: return JogressResult.Mismatch
                return JogressResult.Success(result, other.id)
            }
            is Partner.Memory -> {
                val mem = save.memories[partner.species] ?: return JogressResult.Denied("no such memory")
                val ms = data.species(partner.species)
                if (!ms.battle || !ms.jogress) return JogressResult.Denied("partner: species cannot jogress")
                val result = resultOf(pet.number, partner.species) ?: return JogressResult.Mismatch
                return JogressResult.Success(result, null)
            }
        }
    }
}
