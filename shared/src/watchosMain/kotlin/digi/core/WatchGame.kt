package digi.core

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.Foundation.NSCalendar
import platform.Foundation.NSCalendarUnitHour
import platform.Foundation.NSData
import platform.Foundation.NSDate
import platform.Foundation.NSUUID
import platform.Foundation.dateWithTimeIntervalSince1970
import platform.posix.memcpy

/**
 * Entry point for the Apple Watch (SwiftUI) app: the same game core as Wear OS.
 * Swift hands over the bundled assets and the saved game (or null on first launch) and drives [device]
 * (tick / press / choose / selectMenu …), then stores [saveJson] when it goes to the background.
 */
class WatchGame(speciesJson: String, sprites: NSData, systemSpritesJson: String, saveJson: String?, nowMillis: Long) {
    val data: GameData = GameData.load(speciesJson, sprites.toByteArray(), systemSpritesJson)
    val device: Digivice

    init {
        val save = saveJson?.let { runCatching { SaveCodec.decode(it) }.getOrNull() } ?: SaveGame()
        if (save.pets.isEmpty()) {
            // Egg not chosen yet (life 0) → Digivice shows the egg selection screen
            save.pets += PetSlot(NSUUID().UUIDString, Pet(), nowMillis / 1000)
        }
        val start = save.pets.firstOrNull { it.id == save.currentSlotId } ?: save.pets.first()
        device = Digivice(save, start.id, data, appleClock, Rng.of())
        device.tick(nowMillis)
    }

    fun saveJson(): String = SaveCodec.encode(device.save)

    /** Cue names since the last call (BUTTON, ALARM, …) for haptics/sound on the Swift side */
    fun drainCueNames(): List<String> = device.drainCues().map { it.name }

    /** Pixel-font rows for [text] ('#' = dot), same 5×7 font as Wear OS, for SwiftUI to draw */
    fun dotRows(text: String): List<String> = (0 until DotFont.H).map { r ->
        text.map { ch -> DotFont.glyph(ch)[r] }.joinToString(".")
    }

    /** Next notification time in epoch ms, or 0 if nothing is coming (avoids optional boxing in Swift) */
    fun nextAlertMillis(nowMillis: Long): Long = device.nextAlertAtMillis(nowMillis) ?: 0L

    /** Notes of the sound for a cue name: flat [hz, ms, hz, ms, …] */
    fun toneFor(cueName: String): List<Int> =
        Cue.entries.firstOrNull { it.name == cueName }?.let { cue -> Chiptune.notes(cue).flatMap { listOf(it.hz, it.ms) } } ?: emptyList()

    /** The most important of several cue names (same order as vibration) */
    fun topCue(names: List<String>): String? =
        names.mapNotNull { n -> Cue.entries.firstOrNull { it.name == n } }.maxByOrNull { Chiptune.priority(it) }?.name
}

/** Local hour on the watch, for bedtime rules */
val appleClock = LocalClock { epoch ->
    NSCalendar.currentCalendar.component(NSCalendarUnitHour, fromDate = NSDate.dateWithTimeIntervalSince1970(epoch.toDouble())).toInt()
}

@OptIn(ExperimentalForeignApi::class)
private fun NSData.toByteArray(): ByteArray {
    val out = ByteArray(length.toInt())
    if (out.isNotEmpty()) out.usePinned { memcpy(it.addressOf(0), bytes, length) }
    return out
}
