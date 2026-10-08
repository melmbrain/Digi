package digi.wear.face

import android.content.Context
import android.os.ParcelFileDescriptor
import android.util.Log
import androidx.wear.watchfacepush.WatchFacePushManagerFactory
import com.google.android.wearable.watchface.validator.client.DwfValidatorFactory
import digi.core.GameData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File

/**
  * Replaces the watch face with the current Digimon (Watch Face Push, Wear OS 6+).
 *
  * Lightweight:
  * - Called only when the species changes (hatch, evolution, switch, death). Does nothing for the same species
  * - Built APKs and validation tokens are cached per species (faces/<species>.apk + .token) -> the same species is never rebuilt or revalidated
  *   (the same APK needs no revalidation; tokens do not expire)
  * - Activation (setWatchFaceAsActive) is rate-limited, so only once on first install
 */
class FacePush(private val context: Context, private val data: GameData) {
    private val dir = File(context.filesDir, "faces").apply { mkdirs() }
    private val prefs = context.getSharedPreferences("face_push", Context.MODE_PRIVATE)
    private val lock = Mutex()

    val supported: Boolean get() = WatchFacePushManagerFactory.isSupported()

    /** Template APK (if it changes with an app update, old caches and watch faces must be rebuilt) */
    private val template: ByteArray by lazy { context.assets.open(TEMPLATE).use { it.readBytes() } }
    private val templateStamp: String by lazy { java.util.zip.CRC32().apply { update(template) }.value.toString(16) + ":" + template.size }

    /** Species currently on the watch face (-1 if none). -1 if the template changed -> rebuilt even for the same species */
    val pushedSpecies: Int
        get() {
            if (prefs.getString(KEY_TEMPLATE, null) != templateStamp) return -1
            return prefs.getInt(KEY_SPECIES, -1)
        }

    /**
      * Sets the watch face to species [number]. Returns immediately if already that species.
      * @return failure reason (null on success)
     */
    suspend fun sync(number: Int): String? = lock.withLock {
        if (!supported) return "Watch Face Push not supported (needs Wear OS 6+)"
        if (number == pushedSpecies) return null
        withContext(Dispatchers.IO) {
            if (prefs.getString(KEY_TEMPLATE, null) != templateStamp) {
                // Template changed (app update): drop caches built from the old template
                dir.listFiles()?.forEach { it.delete() }
            }
            runCatching {
                val (apk, token) = prepare(number)
                val manager = WatchFacePushManagerFactory.createWatchFacePushManager(context)
                val installed = manager.listWatchFaces().installedWatchFaceDetails.firstOrNull()
                ParcelFileDescriptor.open(apk, ParcelFileDescriptor.MODE_READ_ONLY).use { fd ->
                    if (installed != null) {
                        manager.updateWatchFace(installed.slotId, fd, token)
                    } else {
                        manager.addWatchFace(fd, token)
                    }
                }
                prefs.edit().putInt(KEY_SPECIES, number).putString(KEY_TEMPLATE, templateStamp).apply()
                activateOnce()
            }.exceptionOrNull()?.let { e ->
                Log.w(TAG, "Watch face update failed", e)
                e.message ?: e.javaClass.simpleName
            }
        }
    }

    /** Whether we have permission to set the active watch face (requires user approval) */
    fun canActivate(): Boolean =
        context.checkSelfPermission(PERMISSION_SET_ACTIVE) == android.content.pm.PackageManager.PERMISSION_GRANTED

    /**
      * Sets our watch face as the active watch face **only once** (rate-limited, so only tried with permission, and never again after one success).
      * Respects the user later switching to another watch face.
     */
    suspend fun activateOnce() {
        if (!supported || !canActivate() || prefs.getBoolean(KEY_ACTIVATED, false)) return
        withContext(Dispatchers.IO) {
            runCatching {
                val manager = WatchFacePushManagerFactory.createWatchFacePushManager(context)
                val slot = manager.listWatchFaces().installedWatchFaceDetails.firstOrNull() ?: return@runCatching
                manager.setWatchFaceAsActive(slot.slotId)
                prefs.edit().putBoolean(KEY_ACTIVATED, true).apply()
            }.onFailure { Log.w(TAG, "Activation failed: ${it.message}") }
        }
    }

    /** Per-species APK + token (reuses the cache if present) */
    private fun prepare(number: Int): Pair<File, String> {
        val apk = File(dir, "$number.apk")
        val tokenFile = File(dir, "$number.token")
        if (apk.exists() && tokenFile.exists()) return apk to tokenFile.readText()
        FaceBuilder(template, data).build(number, apk)
        val result = DwfValidatorFactory.create().validate(apk, context.packageName)
        if (result.failures().isNotEmpty()) {
            apk.delete()
            error("Validation failed: " + result.failures().joinToString { "${it.name()}: ${it.failureMessage()}" })
        }
        val token = result.validationToken()
        tokenFile.writeText(token)
        trimCache(keep = number)
        return apk to token
    }

    /** Keep caches for only the last few species (oldest deleted first) */
    private fun trimCache(keep: Int) {
        val apks = dir.listFiles { f -> f.name.endsWith(".apk") }?.sortedByDescending { it.lastModified() } ?: return
        apks.drop(CACHE_SIZE).forEach { f ->
            if (f.nameWithoutExtension != keep.toString()) {
                f.delete()
                File(dir, f.nameWithoutExtension + ".token").delete()
            }
        }
    }

    companion object {
        private const val TAG = "DigiFacePush"
        private const val TEMPLATE = "face_template.apk"
        private const val KEY_SPECIES = "species"
        private const val KEY_ACTIVATED = "activated"
        private const val KEY_TEMPLATE = "template"
        const val PERMISSION_SET_ACTIVE = "com.google.wear.permission.SET_PUSHED_WATCH_FACE_AS_ACTIVE"
        /** 3 pets + roughly the previous evolution stage */
        private const val CACHE_SIZE = 6
    }
}
