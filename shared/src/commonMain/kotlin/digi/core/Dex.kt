package digi.core

/**
 * Digidex (new feature). The original had a digidex layout too, but it was unused.
 *
 * Species raised ([SaveGame.raised]), species met in battle ([SaveGame.seen]), and Digi-Memories records combined
 * count as "discovered species". Whether to hide undiscovered species in the evolution preview is decided by the UI via [isDiscovered].
 */
object Dex {

    enum class Entry { UNKNOWN, SEEN, RAISED }

    /** Record every form the pet went through (excluding egg) as raised species. Dead pets are recorded up to their last form */
    fun recordRaised(save: SaveGame, pet: Pet) {
        pet.pastEvo.forEach { (stage, number) -> if (stage > 0) save.raised += number }
        if (!pet.isEgg) save.raised += pet.number
    }

    fun entry(save: SaveGame, number: Int): Entry = when {
        number in save.raised || number in save.memories -> Entry.RAISED
        number in save.seen -> Entry.SEEN
        else -> Entry.UNKNOWN
    }

    fun isDiscovered(save: SaveGame, number: Int): Boolean = entry(save, number) != Entry.UNKNOWN

    /**
     * Silhouette to hide undiscovered species: every cell not reachable from outside the outline is filled.
     * Dot art is line art, so showing only the dots would reveal the identity; fill the inside to make a blob.
     */
    fun silhouette(sprite: Sprite): Sprite {
        val w = 32
        val outside = Array(16) { BooleanArray(w) }
        val stack = ArrayDeque<Int>()
        fun push(r: Int, c: Int) {
            if (r !in 0 until 16 || c !in 0 until w || outside[r][c] || sprite.isOn(r, c)) return
            outside[r][c] = true
            stack.addLast(r * w + c)
        }
        for (c in 0 until w) { push(0, c); push(15, c) }
        for (r in 0 until 16) { push(r, 0); push(r, w - 1) }
        while (stack.isNotEmpty()) {
            val p = stack.removeLast()
            val r = p / w
            val c = p % w
            push(r - 1, c); push(r + 1, c); push(r, c - 1); push(r, c + 1)
        }
        return Sprite(LongArray(16) { r ->
            var row = 0L
            for (c in 0 until w) if (!outside[r][c]) row = row or (1L shl c)
            row
        })
    }

    /** (discovered count, total count). Total includes eggs and non-battle special species: 752 */
    fun progress(save: SaveGame, data: GameData): Pair<Int, Int> =
        (0 until data.speciesCount).count { isDiscovered(save, it) } to data.speciesCount
}
