package digi.wear

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import digi.core.Chiptune
import digi.core.Cue
import kotlin.math.PI
import kotlin.math.sin

/**
 * Plays [Chiptune] effects: each cue is rendered once into a square-wave buffer (piezo-buzzer feel) and kept as a
 * static AudioTrack, so playing is instant. Only one sound at a time; a new one cuts the previous.
 */
class SoundFx {
    private val tracks = HashMap<Cue, AudioTrack>()
    private var playing: AudioTrack? = null

    fun play(cues: List<Cue>) {
        val cue = cues.maxByOrNull { Chiptune.priority(it) } ?: return
        val track = tracks.getOrPut(cue) { render(Chiptune.notes(cue)) }
        runCatching {
            playing?.let { if (it !== track) it.stop() }
            if (track.playState == AudioTrack.PLAYSTATE_PLAYING) track.stop()
            track.reloadStaticData()
            track.play()
            playing = track
        }
    }

    fun release() {
        tracks.values.forEach { it.release() }
        tracks.clear()
        playing = null
    }

    private fun render(notes: List<Chiptune.Note>): AudioTrack {
        val total = notes.sumOf { it.ms } * RATE / 1000
        val pcm = ShortArray(total.coerceAtLeast(1))
        var i = 0
        for (note in notes) {
            val count = note.ms * RATE / 1000
            for (k in 0 until count) {
                if (i >= pcm.size) break
                // Square wave with a few ms of fade at the edges (no clicks)
                val edge = minOf(k, count - k).coerceAtMost(FADE) / FADE.toFloat()
                val square = if (note.hz == 0) 0.0 else if (sin(2 * PI * note.hz * k / RATE) >= 0) 1.0 else -1.0
                pcm[i++] = (square * VOLUME * edge).toInt().toShort()
            }
        }
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build(),
            )
            .setAudioFormat(
                AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_16BIT).setSampleRate(RATE)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build(),
            )
            .setTransferMode(AudioTrack.MODE_STATIC)
            .setBufferSizeInBytes(pcm.size * 2)
            .build()
        track.write(pcm, 0, pcm.size)
        return track
    }

    private companion object {
        const val RATE = 22_050
        const val FADE = 40
        /** Piezo beeps are loud: keep it at ~25% */
        const val VOLUME = 8_000.0
    }
}

@Composable
fun rememberSoundFx(): SoundFx {
    val fx = remember { SoundFx() }
    DisposableEffect(fx) { onDispose { fx.release() } }
    return fx
}
