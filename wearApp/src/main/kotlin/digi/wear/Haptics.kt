package digi.wear

import android.content.Context
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import digi.core.Cue

/** Maps original vibrations (10ms per button, etc.) and sound-effect cues to watch vibration */
class Haptics(context: Context) {
    private val vibrator: Vibrator =
        (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator

    fun play(cues: List<Cue>) {
        val cue = cues.maxByOrNull { it.priority } ?: return
        val effect = when (cue) {
            Cue.BUTTON -> VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK)
            Cue.ALARM, Cue.DEATH -> VibrationEffect.createWaveform(longArrayOf(0, 200, 120, 200), -1)
            Cue.EVOLUTION -> VibrationEffect.createWaveform(longArrayOf(0, 80, 80, 80, 80, 300), -1)
            Cue.HIT, Cue.ATTACK -> VibrationEffect.createPredefined(VibrationEffect.EFFECT_HEAVY_CLICK)
            else -> VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK)
        }
        vibrator.vibrate(effect)
    }

    private val Cue.priority: Int
        get() = when (this) {
            Cue.BUTTON -> 0
            Cue.ALARM, Cue.DEATH, Cue.EVOLUTION -> 2
            else -> 1
        }
}

@Composable
fun rememberHaptics(): Haptics {
    val context = LocalContext.current
    return remember { Haptics(context) }
}
