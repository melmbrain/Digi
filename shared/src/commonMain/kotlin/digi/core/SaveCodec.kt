package digi.core

import kotlinx.serialization.json.Json

/** Save data ↔ JSON. The platform only writes/reads the string to/from a file. */
object SaveCodec {
    private val json = Json {
        ignoreUnknownKeys = true // so it still reads if fields are removed in later versions
        encodeDefaults = true
    }

    fun encode(save: SaveGame): String = json.encodeToString(SaveGame.serializer(), save)

    fun decode(text: String): SaveGame = json.decodeFromString(SaveGame.serializer(), text)
}
