package digi.wear.face

import android.content.Context
import android.graphics.BitmapFactory
import android.os.ParcelFileDescriptor
import android.util.Log
import androidx.wear.watchfacepush.WatchFacePushManagerFactory
import com.google.android.wearable.watchface.validator.client.DwfValidatorFactory
import digi.core.FaceArt
import digi.core.GameData
import digi.core.Pet
import digi.wear.LcdTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File

/**
  * Replaces the watch face with the current Digimon (Watch Face Push, Wear OS 6+).
 *
  * What it shows is a [FaceKey]: species + look (awake / asleep / light off, so it follows bedtime and the light switch) + LCD theme.
  * Synced from the app while it runs and from the status complication every few minutes when it doesn't (pets fall asleep and
  * wake on their own).
  *
  * Lightweight:
  * - Does nothing when the key is unchanged
  * - Built APKs and validation tokens are cached per key (faces/<key>.apk + .token) -> never rebuilt or revalidated
  *   (the same APK needs no revalidation; tokens do not expire). [prebuild] fills the cache ahead of time so later swaps are quick
  * - Activation (setWatchFaceAsActive) is rate-limited, so only once on first install
 */
class FacePush(private val context: Context, private val data: GameData) {
    private val dir = File(context.filesDir, "faces").apply { mkdirs() }
    private val prefs = context.getSharedPreferences("face_push", Context.MODE_PRIVATE)

    val supported: Boolean get() = WatchFacePushManagerFactory.isSupported()

    /** Template APK (if it changes with an app update, old caches and watch faces must be rebuilt) */
    private val template: ByteArray by lazy { context.assets.open(TEMPLATE).use { it.readBytes() } }
    private val templateStamp: String by lazy { java.util.zip.CRC32().apply { update(template) }.value.toString(16) + ":" + template.size }

    /** Key currently on the watch face (null if none). null if the template changed -> rebuilt even for the same key */
    val pushed: String?
        get() {
            if (prefs.getString(KEY_TEMPLATE, null) != templateStamp) return null
            return prefs.getString(KEY_FACE, null)
        }

    /**
      * Sets the watch face to [key]. Returns immediately if already showing it.
      * @return failure reason (null on success)
     */
    suspend fun sync(key: FaceKey): String? = lock.withLock {
        if (!supported) return "Watch Face Push not supported (needs Wear OS 6+)"
        if (key.id == pushed) return null
        withContext(Dispatchers.IO) {
            dropStaleCache()
            runCatching {
                val (apk, token) = prepare(key)
                val manager = WatchFacePushManagerFactory.createWatchFacePushManager(context)
                val installed = manager.listWatchFaces().installedWatchFaceDetails.firstOrNull()
                ParcelFileDescriptor.open(apk, ParcelFileDescriptor.MODE_READ_ONLY).use { fd ->
                    if (installed != null) {
                        manager.updateWatchFace(installed.slotId, fd, token)
                    } else {
                        manager.addWatchFace(fd, token)
                    }
                }
                prefs.edit().putString(KEY_FACE, key.id).putString(KEY_TEMPLATE, templateStamp).apply()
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

    /** Builds (and validates) the faces for [keys] ahead of time, so a later [sync] to one of them only has to push */
    suspend fun prebuild(keys: List<FaceKey>) = lock.withLock {
        if (!supported) return
        withContext(Dispatchers.IO) {
            dropStaleCache()
            for (k in keys) runCatching { prepare(k) }.onFailure { Log.w(TAG, "Prebuild ${k.id} failed: ${it.message}") }
        }
    }

    /** Template changed (app update): drop caches built from the old template */
    private fun dropStaleCache() {
        if (prefs.getString(KEY_TEMPLATE, null) != templateStamp && prefs.getString(KEY_CACHE_TEMPLATE, null) != templateStamp) {
            dir.listFiles()?.forEach { it.delete() }
            prefs.edit().putString(KEY_CACHE_TEMPLATE, templateStamp).apply()
        }
    }

    /** Per-key APK + token (reuses the cache if present) */
    private fun prepare(key: FaceKey): Pair<File, String> {
        val apk = File(dir, "${key.id}.apk")
        val tokenFile = File(dir, "${key.id}.token")
        if (apk.exists() && tokenFile.exists()) {
            apk.setLastModified(System.currentTimeMillis())
            return apk to tokenFile.readText()
        }
        val scenery = if (key.theme in 1 until LcdTheme.COUNT) {
            BitmapFactory.decodeResource(context.resources, LcdTheme.BACKGROUNDS[key.theme - 1])
        } else {
            null
        }
        FaceBuilder(template, data).build(key, scenery, apk)
        val result = DwfValidatorFactory.create().validate(apk, context.packageName)
        if (result.failures().isNotEmpty()) {
            apk.delete()
            error("Validation failed: " + result.failures().joinToString { "${it.name()}: ${it.failureMessage()}" })
        }
        val token = result.validationToken()
        tokenFile.writeText(token)
        trimCache(keep = key.id)
        return apk to token
    }

    /** Keep caches for only the last few species (oldest deleted first) */
    private fun trimCache(keep: String) {
        val apks = dir.listFiles { f -> f.name.endsWith(".apk") }?.sortedByDescending { it.lastModified() } ?: return
        apks.drop(CACHE_SIZE).forEach { f ->
            if (f.nameWithoutExtension != keep) {
                f.delete()
                File(dir, f.nameWithoutExtension + ".token").delete()
            }
        }
    }

    companion object {
        private const val TAG = "DigiFacePush"
        private const val TEMPLATE = "face_template.apk"
        private const val KEY_FACE = "face"
        private const val KEY_CACHE_TEMPLATE = "cache_template"
        private const val KEY_ACTIVATED = "activated"
        private const val KEY_TEMPLATE = "template"
        const val PERMISSION_SET_ACTIVE = "com.google.wear.permission.SET_PUSHED_WATCH_FACE_AS_ACTIVE"
        /** 3 pets × 4 looks, plus a few spare (e.g. the previous evolution stage) */
        private const val CACHE_SIZE = 16

        /** One lock for the whole process: the app and the complication service may both sync */
        private val lock = Mutex()

        /** The face for [pet] right now (null while there's nothing to show: dead, or an egg not chosen yet) */
        fun keyFor(pet: Pet, theme: Int): FaceKey? =
            if (pet.isDead || (pet.isEgg && pet.life == 0L)) null else FaceKey(pet.number, FaceArt.Look.of(pet), theme)
    }
}
