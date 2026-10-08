package digi.wear

import digi.core.Pet
import digi.core.PetSlot
import digi.core.SaveCodec
import digi.core.SaveGame
import java.io.File
import java.util.UUID

/** Save file (filesDir/save.json). Writes go to a temp file then rename, atomically. */
class SaveStore(dir: File) {
    private val file = File(dir, "save.json")
    private val temp = File(dir, "save.json.tmp")

    /** Last modified time of the save file (used by the watch face to notice app changes) */
    fun lastModified(): Long = file.lastModified()

    fun loadOrNew(nowEpoch: Long): SaveGame {
        val save = runCatching { SaveCodec.decode(file.readText()) }.getOrNull() ?: SaveGame()
        if (save.pets.isEmpty()) {
            // Egg not chosen yet (life 0) -> Digivice shows the egg selection screen (A to pick, B to confirm)
            save.pets += PetSlot(UUID.randomUUID().toString(), Pet(), nowEpoch)
        }
        return save
    }

    fun save(save: SaveGame) {
        temp.writeText(SaveCodec.encode(save))
        if (!temp.renameTo(file)) {
            file.delete()
            temp.renameTo(file)
        }
    }
}
