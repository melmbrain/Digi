package digi.wear

import android.content.Context
import digi.core.GameData
import digi.core.LocalClock
import java.time.Instant
import java.time.ZoneId

/** Game data in assets/ (shared by the app and the watch face) */
fun Context.loadGameData(): GameData = GameData.load(
    assets.open("species.json").bufferedReader().use { it.readText() },
    assets.open("sprites.bin").use { it.readBytes() },
    assets.open("system_sprites.json").bufferedReader().use { it.readText() },
)

/** Time zone rules (including DST) are handled by java.time */
val systemClock = LocalClock { epoch -> Instant.ofEpochSecond(epoch).atZone(ZoneId.systemDefault()).hour }
