package digi.wear

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import digi.core.SaveGame

/**
 * Pedometer for random encounters: the hardware step counter (counts since boot, keeps counting while the app is closed).
 * While the app is on screen it listens; the first reading after opening brings in everything walked meanwhile.
 * Needs the ACTIVITY_RECOGNITION permission; without it (or without the sensor) it simply does nothing.
 */
class StepCounter(private val context: Context, private val save: () -> SaveGame, private val onSteps: (Long) -> Unit) :
    SensorEventListener {
    private val sensors = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val sensor: Sensor? = sensors.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)

    val available: Boolean get() = sensor != null

    fun permitted(): Boolean =
        context.checkSelfPermission(Manifest.permission.ACTIVITY_RECOGNITION) == PackageManager.PERMISSION_GRANTED

    fun start() {
        if (sensor != null && permitted()) sensors.registerListener(this, sensor, SensorManager.SENSOR_DELAY_NORMAL)
    }

    fun stop() {
        sensors.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        val reading = event.values[0].toLong()
        val s = save()
        val last = s.stepCounterLast
        s.stepCounterLast = reading
        val walked = when {
            last < 0 -> 0L // first reading ever: just remember where the counter is
            reading < last -> reading // the counter restarted (reboot): everything since then
            else -> reading - last
        }
        if (walked > 0) onSteps(walked)
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
