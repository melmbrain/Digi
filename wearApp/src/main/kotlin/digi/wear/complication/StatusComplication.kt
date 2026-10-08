package digi.wear.complication

import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.drawable.Icon
import androidx.wear.watchface.complications.data.ComplicationData
import androidx.wear.watchface.complications.data.ComplicationType
import androidx.wear.watchface.complications.data.PlainComplicationText
import androidx.wear.watchface.complications.data.SmallImage
import androidx.wear.watchface.complications.data.SmallImageComplicationData
import androidx.wear.watchface.complications.data.SmallImageType
import androidx.wear.watchface.complications.datasource.ComplicationDataSourceUpdateRequester
import androidx.wear.watchface.complications.datasource.ComplicationRequest
import androidx.wear.watchface.complications.datasource.SuspendingComplicationDataSourceService
import digi.core.CareNeed
import digi.core.Digivice
import digi.core.Rng
import digi.core.SlotSummary
import digi.core.Sprite
import digi.wear.MainActivity
import digi.wear.face.FacePush
import kotlinx.coroutines.withTimeoutOrNull
import digi.wear.SaveStore
import digi.wear.loadGameData
import digi.wear.systemClock

/**
  * Status complication for the watch face: dots for pets being raised (current pet larger, orange when calling) + current pet status icons (original pixel art).
  * Tap opens the app. Reads the app save file and advances time in memory only to draw (only the app saves).
 */
class StatusComplicationService : SuspendingComplicationDataSourceService() {

    override fun getPreviewData(type: ComplicationType): ComplicationData? =
        if (type == ComplicationType.SMALL_IMAGE) image(this, StatusArt.preview(), StatusArt.preview(dim = true), "Digi") else null

    override suspend fun onComplicationRequest(request: ComplicationRequest): ComplicationData? {
        if (request.complicationType != ComplicationType.SMALL_IMAGE) return null
        val device = loadDevice(this)
        val slots = device.slots()
        val result = image(
            this,
            StatusArt.render(slots, device::needIcon, dim = false),
            StatusArt.render(slots, device::needIcon, dim = true),
            describe(slots),
        )
        syncFace(device)
        return result
    }

    /**
     * While the app is closed, pets still fall asleep and wake up on their own: this runs every few minutes,
     * so swap the watch face look here (usually prebuilt by the app, so it's just a push)
     */
    private suspend fun syncFace(device: Digivice) {
        if (MainActivity.visible) return
        val key = FacePush.keyFor(device.slot.pet, device.save.settings.theme) ?: return
        val push = FacePush(this, device.data)
        if (!push.supported || key.id == push.pushed) return
        withTimeoutOrNull(FACE_SYNC_TIMEOUT_MS) { push.sync(key) }
    }

    private fun describe(slots: List<SlotSummary>): String {
        val calling = slots.count { it.calling }
        return if (calling > 0) "$calling Digimon calling" else "${slots.size} Digimon"
    }

    companion object {
        private const val FACE_SYNC_TIMEOUT_MS = 20_000L

        /** Request a watch face update when status changes in the app */
        fun requestUpdate(context: Context) {
            ComplicationDataSourceUpdateRequester
                .create(context, ComponentName(context, StatusComplicationService::class.java))
                .requestUpdateAll()
        }
    }
}

/**
  * Transparent complication over the LCD: tapping the Digimon opens the app.
  * (A WFF watch face has no code and cannot open the app directly, so it borrows the complication tap action)
 */
class OpenAppComplicationService : SuspendingComplicationDataSourceService() {
    private val clear by lazy { Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888) }

    override fun getPreviewData(type: ComplicationType): ComplicationData? =
        if (type == ComplicationType.SMALL_IMAGE) image(this, clear, clear, "Open Digi") else null

    override suspend fun onComplicationRequest(request: ComplicationRequest): ComplicationData? =
        if (request.complicationType == ComplicationType.SMALL_IMAGE) image(this, clear, clear, "Open Digi") else null
}

private fun loadDevice(context: Context): Digivice {
    val save = SaveStore(context.filesDir).loadOrNew(System.currentTimeMillis() / 1000)
    val start = save.pets.firstOrNull { it.id == save.currentSlotId } ?: save.pets.first()
    return Digivice(save, start.id, context.loadGameData(), systemClock, Rng.of()).also { it.tick(System.currentTimeMillis()) }
}

private fun image(context: Context, bitmap: Bitmap, ambient: Bitmap, description: String): ComplicationData {
    val tap = PendingIntent.getActivity(
        context, 0,
        Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        PendingIntent.FLAG_IMMUTABLE,
    )
    val small = SmallImage.Builder(Icon.createWithBitmap(bitmap), SmallImageType.PHOTO)
        .setAmbientImage(Icon.createWithBitmap(ambient))
        .build()
    return SmallImageComplicationData.Builder(small, PlainComplicationText.Builder(description).build())
        .setTapAction(tap)
        .build()
}

/** Status strip image (240×40): pet dots on the left, current pet status icons on the right */
internal object StatusArt {
    const val W = 240
    const val H = 40
    private val ON = Color.rgb(0xC6, 0xE3, 0xA0)
    private val OFF = Color.rgb(0x4A, 0x56, 0x42)
    private val ALERT = Color.rgb(0xFF, 0xB4, 0x54)
    private val DIM_ON = Color.rgb(0x7A, 0x8C, 0x66)
    private val DIM_ALERT = Color.rgb(0x99, 0x6C, 0x32)

    fun render(slots: List<SlotSummary>, icon: (CareNeed) -> Sprite?, dim: Boolean): Bitmap {
        val bmp = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val p = Paint().apply { isAntiAlias = true }
        val on = if (dim) DIM_ON else ON
        val alert = if (dim) DIM_ALERT else ALERT
        // Pet dots
        var x = 14f
        slots.forEach { s ->
            p.color = when {
                s.calling -> alert
                s.current -> on
                else -> OFF
            }
            c.drawCircle(x, H / 2f, if (s.current) 8f else 5.5f, p)
            x += 22f
        }
        // Current pet status icons (original pixel art, 2.5px cells)
        val needs = slots.firstOrNull { it.current }?.needs.orEmpty()
        var ix = 84f
        p.isAntiAlias = false
        needs.take(5).forEach { b ->
            val sprite = icon(b.need)
            p.color = if (b.urgent) alert else on
            if (sprite == null) {
                // Near death: orange square warning instead of an exclamation mark
                p.color = alert
                c.drawRect(ix + 6, 8f, ix + 22, 32f, p)
            } else {
                drawSprite(c, p, sprite, ix, 6f, maxW = 27f, maxH = 28f)
            }
            ix += 31f
        }
        return bmp
    }

    /** Preview: 3 pets, the middle one calling */
    fun preview(dim: Boolean = false): Bitmap {
        val bmp = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val p = Paint().apply { isAntiAlias = true }
        listOf(ON to 8f, ALERT to 5.5f, OFF to 5.5f).forEachIndexed { i, (color, r) ->
            p.color = if (dim) DIM_ON else color
            c.drawCircle(14f + 22f * i, H / 2f, r, p)
        }
        return bmp
    }

    /** Crops the sprite to its bounds and draws it at (x, y) with a cell size that fits within [maxW]×[maxH] (max 2.5px) */
    private fun drawSprite(c: Canvas, p: Paint, s: Sprite, x: Float, y: Float, maxW: Float, maxH: Float) {
        var top = 16; var left = 32; var bottom = -1; var right = -1
        for (r in 0 until 16) for (col in 0 until 32) if (s.isOn(r, col)) {
            if (r < top) top = r
            if (col < left) left = col
            if (r > bottom) bottom = r
            if (col > right) right = col
        }
        if (bottom < 0) return
        val dot = minOf(2.5f, maxW / (right - left + 1), maxH / (bottom - top + 1))
        for (r in 0 until 16) for (col in 0 until 32) if (s.isOn(r, col)) {
            val px = x + (col - left) * dot
            val py = y + (r - top) * dot
            c.drawRect(px, py, px + dot, py + dot, p)
        }
    }
}
