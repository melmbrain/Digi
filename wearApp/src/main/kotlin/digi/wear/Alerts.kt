package digi.wear

import android.Manifest
import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import digi.core.Digivice
import digi.core.Rng
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** The save as the app would see it now (advanced in memory only; only the app writes the save) */
fun loadDevice(context: Context): Digivice {
    val save = SaveStore(context.filesDir).loadOrNew(System.currentTimeMillis() / 1000)
    val start = save.pets.firstOrNull { it.id == save.currentSlotId } ?: save.pets.first()
    return Digivice(save, start.id, context.loadGameData(), systemClock, Rng.of()).also { it.tick(System.currentTimeMillis()) }
}

/**
 * Call notifications while the app is closed (original rules: day or night).
 * One alarm at a time: at the next predicted call / near death / poop / sickness of any pet, [AlertReceiver] posts a
 * notification and schedules the following one. Rescheduled whenever the app goes away and on every complication update.
 */
object AlertScheduler {
    private const val REQUEST = 1

    /** A call only lasts 10 minutes: without exact alarms, still within a few minutes */
    private const val WINDOW_MS = 3 * 60_000L

    private fun pending(context: Context): PendingIntent =
        PendingIntent.getBroadcast(
            context, REQUEST, Intent(context, AlertReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

    fun schedule(context: Context, device: Digivice) {
        val alarms = context.getSystemService(AlarmManager::class.java)
        alarms.cancel(pending(context))
        if (!device.save.settings.alarms) return
        val at = device.nextAlertAtMillis(System.currentTimeMillis()) ?: return
        if (alarms.canScheduleExactAlarms()) {
            alarms.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending(context))
        } else {
            alarms.setWindow(AlarmManager.RTC_WAKEUP, at, WINDOW_MS, pending(context))
        }
    }

    /** The app is on screen: it shows everything itself */
    fun cancel(context: Context) {
        context.getSystemService(AlarmManager::class.java).cancel(pending(context))
        context.getSystemService(NotificationManager::class.java).cancel(AlertReceiver.NOTIFICATION_ID)
    }
}

/** Alarm went off: notify what needs attention now, then schedule the next one */
class AlertReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val done = goAsync()
        CoroutineScope(Dispatchers.Default).launch {
            try {
                if (MainActivity.visible) return@launch
                val device = loadDevice(context)
                if (!device.save.settings.alarms) return@launch
                val lines = device.alertLines()
                if (lines.isNotEmpty()) notify(context, lines)
                AlertScheduler.schedule(context, device)
            } finally {
                done.finish()
            }
        }
    }

    private fun notify(context: Context, lines: List<String>) {
        if (context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return
        val manager = context.getSystemService(NotificationManager::class.java)
        if (manager.getNotificationChannel(CHANNEL) == null) {
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL, "Digimon calls", NotificationManager.IMPORTANCE_HIGH).apply {
                    enableVibration(true)
                    vibrationPattern = longArrayOf(0, 200, 120, 200)
                },
            )
        }
        val open = PendingIntent.getActivity(
            context, 0, Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_IMMUTABLE,
        )
        val text = lines.joinToString("\n")
        val notification = Notification.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_launcher)
            .setContentTitle(if (lines.size == 1) "Your Digimon calls" else "${lines.size} Digimon call")
            .setContentText(text)
            .setStyle(Notification.BigTextStyle().bigText(text))
            .setCategory(Notification.CATEGORY_REMINDER)
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        manager.notify(NOTIFICATION_ID, notification)
    }

    companion object {
        const val NOTIFICATION_ID = 1
        private const val CHANNEL = "calls"
    }
}

/** Alarms don't survive a reboot: schedule again */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val done = goAsync()
        CoroutineScope(Dispatchers.Default).launch {
            try {
                AlertScheduler.schedule(context, loadDevice(context))
            } finally {
                done.finish()
            }
        }
    }
}
