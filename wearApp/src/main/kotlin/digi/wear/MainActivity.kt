package digi.wear

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.zIndex
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.rotary.onRotaryScrollEvent
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import digi.core.Button as DigiButton
import digi.core.CareNeed
import digi.core.NeedBadge
import digi.core.Sprite
import digi.core.Digivice
import digi.core.LcdFrame
import digi.core.Prompt
import digi.core.Rng
import digi.core.SaveGame
import digi.core.Screen
import digi.core.SlotSummary
import digi.wear.complication.StatusComplicationService
import digi.core.FaceArt
import digi.wear.face.FaceKey
import digi.wear.face.FacePush
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    private lateinit var store: SaveStore
    private lateinit var device: Digivice
    private lateinit var facePush: FacePush
    private lateinit var steps: StepCounter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val data = loadGameData()
        store = SaveStore(filesDir)
        val save = store.loadOrNew(System.currentTimeMillis() / 1000)
        // Start from the last viewed pet (or the first pet if none)
        val start = save.pets.firstOrNull { it.id == save.currentSlotId } ?: save.pets.first()
        device = Digivice(save, start.id, data, systemClock, Rng.of())

        facePush = FacePush(this, data)
        steps = StepCounter(this, { device.save }) { walked -> device.addSteps(walked, System.currentTimeMillis()) }
        // Permissions, asked together on first launch:
        // - setting the watch face as active (Wear OS 6+). If denied, it can still be picked from the watch face list
        // - the step counter for random encounters. If denied, there are simply no encounters
        val ask = buildList {
            if (facePush.supported && !facePush.canActivate()) add(FacePush.PERMISSION_SET_ACTIVE)
            if (steps.available && !steps.permitted()) add(android.Manifest.permission.ACTIVITY_RECOGNITION)
            // - notifications for calls while the app is closed
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                add(android.Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        if (ask.isNotEmpty()) {
            registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { granted ->
                if (granted[FacePush.PERMISSION_SET_ACTIVE] == true) lifecycleScope.launch { facePush.activateOnce() }
                if (granted[android.Manifest.permission.ACTIVITY_RECOGNITION] == true) steps.start()
            }.launch(ask.toTypedArray())
        }
        setContent { DigiviceApp(device, persist = { store.save(device.save) }, facePush = facePush) }
    }

    override fun onResume() {
        super.onResume()
        visible = true
        steps.start()
        AlertScheduler.cancel(this)
    }

    override fun onPause() {
        super.onPause()
        visible = false
        steps.stop()
        store.save(device.save)
        AlertScheduler.schedule(this, device)
    }

    companion object {
        /** The app is on screen (then it keeps the watch face in sync itself; the complication service leaves it alone) */
        @Volatile
        var visible = false
            private set
    }
}

/** Default dark theme colors (to be switchable to original themes in settings) */
private object Palette {
    val background = Color(0xFF000000)
    val lcd = Color(0xFF151A13)
    val dotOff = Color(0xFF232A20)
    val dotOn = Color(0xFFC6E3A0)
    val icon = Color(0xFFC6E3A0)
    val alert = Color(0xFFFFB454)
}

/**
  * Menu icons: status, feed, train, battle, clean, settings, DigiMemories, switch (original menu1-8).
  * #6: original save icon "coming soon" -> watch settings (gear, user decision)
  * #8: original call indicator (non-selectable icon) -> multi-pet switch (⇄, user decision). Orange when any pet is calling
 */
private val MENU_ICONS = listOf(
    R.drawable.menu1, R.drawable.menu2, R.drawable.menu3, R.drawable.menu4,
    R.drawable.menu5, R.drawable.ic_settings, R.drawable.menu7, R.drawable.ic_switch,
)

/** String of only the values that affect the watch face status complication (for change detection) */
private fun statusSignature(device: Digivice): String =
    device.slots().joinToString("|") { s -> "${s.id}:${s.current}:${s.calling}:${s.needs.joinToString(",") { "${it.need}${it.urgent}" }}" }

/** Delay before swapping the watch face species */
private const val FACE_DEBOUNCE_MS = 30_000L
private const val FACE_RETRY_MAX_MS = 600_000L

/** Autosave interval */
private const val AUTOSAVE_MS = 30_000L

/** The original #6 icon (save icon, "coming soon") is used for the settings screen on the watch */
private const val SETTINGS_ICON = 5

/** Scroll amount per crown detent (one emulator crown detent = 128px) */
private const val ROTARY_STEP_PX = 64f

/** The original #8 slot (call indicator) is the Digimon switch */
private const val SWITCH_ICON = 7

@Composable
private fun DigiviceApp(device: Digivice, persist: () -> Unit, facePush: FacePush) {
    var screen by remember { mutableStateOf(device.screen) }
    var gridOpen by remember { mutableStateOf(false) }
    var settingsOpen by remember { mutableStateOf(false) }
    var pickerOpen by remember { mutableStateOf(false) }
    var themeId by remember { mutableStateOf(device.save.settings.theme) }
    var releaseTarget by remember { mutableStateOf<String?>(null) }
    var pickerFocus by remember { mutableStateOf(0) }
    // Crown rotation accumulator: real watches send many small rotation events, so step once per fixed amount
    var rotaryAccum by remember { mutableStateOf(0f) }

    fun openPicker() {
        pickerFocus = device.slots().indexOfFirst { it.current }.coerceAtLeast(0)
        pickerOpen = true
    }
    val focus = remember { FocusRequester() }
    val haptics = rememberHaptics()
    val sounds = rememberSoundFx()
    // Vibration and sound each follow their setting; cues are dropped when off
    fun buzz(cues: List<digi.core.Cue>) {
        if (cues.isEmpty()) return
        if (device.save.settings.haptics) haptics.play(cues)
        if (device.save.settings.sound) sounds.play(cues)
    }
    val settingsScroll = rememberScrollState()
    val settingsCrown = remember { CrownRelay() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    // Refresh screen + save after input. Watch apps are easily killed without notice, so do not rely on onPause alone
    fun after() {
        screen = device.screen
        buzz(device.drainCues())
        persist()
    }

    fun press(b: DigiButton) {
        device.press(b, System.currentTimeMillis())
        after()
    }

    // Screen refresh loop: advance game time and animations every 100ms
    LaunchedEffect(Unit) {
        focus.requestFocus()
        var lastSave = System.currentTimeMillis()
        var lastStatus = ""
        // Watch face swap: when what it should show (species / awake-asleep-light / theme) has stayed changed for 30s
        // (avoid building multiple times during evolution animations, rapid switching or flicking the light)
        var faceWanted: FaceKey? = null
        var faceWantedSince = 0L
        // Retry interval on swap failure (e.g. transient watch service connection failure): from 30s, doubling, up to 10 min
        var faceRetryMs = FACE_DEBOUNCE_MS
        while (true) {
            val now = System.currentTimeMillis()
            if (device.tick(now)) screen = device.screen
            buzz(device.drainCues())
            // Request an update only when the watch face status (pet dots, calls, status icons) changed (no polling)
            val status = statusSignature(device)
            if (status != lastStatus) {
                lastStatus = status
                StatusComplicationService.requestUpdate(context)
            }
            val wanted = FacePush.keyFor(device.slot.pet, device.save.settings.theme)
            if (wanted != faceWanted) {
                faceWanted = wanted
                faceWantedSince = now
            } else if (wanted != null && wanted.id != facePush.pushed && now - faceWantedSince >= faceRetryMs) {
                faceWantedSince = Long.MAX_VALUE / 2 // don't retry while in progress
                launch {
                    val error = facePush.sync(wanted)
                    if (error == null) {
                        faceRetryMs = FACE_DEBOUNCE_MS
                        // Have the other looks of this pet ready, so bedtime/light swaps (often from the background) are quick
                        facePush.prebuild(FaceArt.Look.entries.filter { it != wanted.look }.map { wanted.copy(look = it) })
                    } else {
                        android.util.Log.w("DigiFacePush", "$error (retry in ${faceRetryMs / 1000}s)")
                        faceWantedSince = System.currentTimeMillis()
                        faceRetryMs = (faceRetryMs * 2).coerceAtMost(FACE_RETRY_MAX_MS)
                    }
                }
            }
            // Also save every 30s for changes over time (hunger, poop, evolution, etc.)
            if (now - lastSave >= AUTOSAVE_MS) {
                persist()
                lastSave = now
            }
            delay(100)
        }
    }

    val theme = lcdTheme(themeId)
    MaterialTheme {
        CompositionLocalProvider(LocalLcdTheme provides theme) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Palette.background)
                // Digital crown/bezel rotation = A button (moves icon/item like the original)
                .onRotaryScrollEvent { e ->
                    // Settings: raw crown pixels for smooth scrolling (and the rubber band at the ends)
                    if (settingsOpen && releaseTarget == null) {
                        settingsCrown.send(e.verticalScrollPixels)
                        return@onRotaryScrollEvent true
                    }
                    // Direction changed: start accumulating again
                    if (rotaryAccum * e.verticalScrollPixels < 0) rotaryAccum = 0f
                    rotaryAccum += e.verticalScrollPixels
                    if (kotlin.math.abs(rotaryAccum) >= ROTARY_STEP_PX) {
                        val dir = if (rotaryAccum > 0) 1 else -1
                        // Advance only one step at a time and drop the remainder (avoid skipping several steps on crowns/bezels with large detents)
                        rotaryAccum = 0f
                        when {
                            releaseTarget != null -> Unit
                            // Settings: crown scrolls up/down
                            pickerOpen -> {
                                // Switch screen: cycle the carousel
                                val n = pickItems(device.slots(), device.save.pets.size < SaveGame.MAX_PETS).size
                                pickerFocus = ((pickerFocus + dir) % n + n) % n
                            }
                            screen.prompt == Prompt.TAP -> {
                                // Mash phase: spinning the crown fast also counts as mashing
                                device.shake(System.currentTimeMillis())
                                after()
                            }
                            else -> {
                                gridOpen = false
                                press(DigiButton.A)
                            }
                        }
                    }
                    true
                }
                .focusRequester(focus)
                .focusable(),
            contentAlignment = Alignment.Center,
        ) {
            val target = releaseTarget
            if (target != null) {
                ReleaseConfirm(
                    onYes = {
                        releaseTarget = null
                        device.releasePet(target, System.currentTimeMillis())
                        after()
                    },
                    onNo = { releaseTarget = null },
                )
            } else if (pickerOpen) {
                PetCarousel(
                    items = pickItems(device.slots(), device.save.pets.size < SaveGame.MAX_PETS),
                    needIcon = device::needIcon,
                    focus = pickerFocus,
                    onFocus = { pickerFocus = it },
                    onPick = { id ->
                        pickerOpen = false
                        device.switchTo(id, System.currentTimeMillis())
                        after()
                    },
                    onAdd = {
                        pickerOpen = false
                        device.addPet(System.currentTimeMillis())
                        after()
                    },
                    onRelease = { id -> releaseTarget = id },
                    onBack = { pickerOpen = false },
                )
            } else if (settingsOpen) {
                SettingsScreen(device.save.settings, settingsScroll, settingsCrown, onChanged = { themeId = device.save.settings.theme; persist() }, onBack = { settingsOpen = false })
            } else if (gridOpen) {
                MenuGrid(
                    attention = screen.anyCalling,
                    onSelect = { i ->
                        gridOpen = false
                        if (i == SETTINGS_ICON) {
                            settingsOpen = true
                        } else if (i == SWITCH_ICON) {
                            openPicker()
                        } else {
                            device.selectMenu(i, System.currentTimeMillis())
                            after()
                        }
                    },
                    onBack = { gridOpen = false },
                )
            } else if (screen.prompt == Prompt.BARCODE) {
                // Training menu SEARCH (barcode battle) / DigiMemories search: barcode digit entry
                BarcodePad(
                    onSubmit = { code ->
                        device.submitBarcode(code, System.currentTimeMillis())
                        after()
                    },
                    // Cancel: back to the home screen like ◀ (so no icon stays selected)
                    onCancel = {
                        device.back(System.currentTimeMillis())
                        after()
                    },
                )
            } else {
                PetScreen(
                    screen,
                    // On the home screen tap = open 3×3 menu, mash phase (original shake) = mash,
                    // on-LCD choices (food etc.) = select that item directly, elsewhere in a menu = B (confirm)
                    onTap = { row, col ->
                        val now = System.currentTimeMillis()
                        val zone = screen.lcd.zoneAt(row, col)
                        when {
                            screen.prompt == Prompt.TAP -> { device.shake(now); after() }
                            screen.idle -> gridOpen = true
                            zone != null -> { device.choose(zone.choice, now); after() }
                            // On screens with picture choices, tapping outside the pictures does nothing (prevents confirming the wrong item)
                            screen.lcd.zones.isNotEmpty() -> Unit
                            else -> press(DigiButton.B)
                        }
                    },
                    onBack = {
                        device.back(System.currentTimeMillis())
                        after()
                    },
                    onSlots = { openPicker() },
                    onHack = if (device.save.settings.speedHack) ({ down ->
                        device.holdSpeedHack(down, System.currentTimeMillis())
                        after()
                    }) else null,
                )
            }
        }
        }
    }
}

/** Home screen: large LCD + call indicator + back (when inside a menu) */
@Composable
private fun PetScreen(
    screen: Screen,
    onTap: (row: Int, col: Int) -> Unit,
    onBack: () -> Unit,
    onSlots: () -> Unit,
    onHack: ((down: Boolean) -> Unit)? = null,
) {
    Column(
        Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        val title = screen.title
        if (title != null) {
            Box(Modifier.height(24.dp), contentAlignment = Alignment.Center) { DotText(title, Palette.dotOn, dot = 2.5.dp) }
        } else {
            SlotDots(screen, onSlots)
        }
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            // Inset so it doesn't touch the round screen edge or bezel
            Lcd(screen.lcd, Modifier.fillMaxWidth().padding(horizontal = 28.dp, vertical = 6.dp), onTap = onTap)
            // Mash phase: left = count, right = seconds left (margins beside the LCD)
            screen.tap?.let { tap ->
                SideLabel(tap.count.toString(), Modifier.align(Alignment.CenterStart))
                SideLabel("${(tap.remainingMs + 999) / 1000}s", Modifier.align(Alignment.CenterEnd))
            }
        }
        if (screen.idle) {
            // Speed hack on: a C key in the empty spot under the LCD (mash it to fast-forward)
            if (onHack != null) HackKey(onHack) else Box(Modifier.size(28.dp))
        } else {
            BackKey(onBack)
        }
    }
}

/**
  * One dot per pet being raised: the pet in view is bright, a calling pet is orange.
  * Tap opens the switch screen, so you can go to another pet even when LCD taps are used for mashing (before hatching, near death)
 */
@Composable
private fun SlotDots(screen: Screen, onTap: () -> Unit) {
    Row(
        Modifier
            .size(width = 96.dp, height = 24.dp)
            .pointerInput(Unit) { detectTapGestures { onTap() } },
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        screen.slots.forEach { b ->
            val color = when {
                b.calling -> Palette.alert
                b.current -> Palette.dotOn
                else -> Palette.dotOff
            }
            Box(Modifier.padding(horizontal = 3.dp).size(if (b.current) 8.dp else 6.dp).background(color, CircleShape))
        }
        // Wild opponents collected while walking (Battle menu → WILD)
        if (screen.encounters > 0) {
            DotText("!${screen.encounters}", Palette.alert, dot = 1.5.dp, modifier = Modifier.padding(start = 6.dp))
        }
    }
}

/** Release confirmation: Release? + Yes / No */
@Composable
private fun ReleaseConfirm(onYes: () -> Unit, onNo: () -> Unit) {
    Column(
        Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically),
    ) {
        DotText("Release?", Palette.dotOn, dot = 3.dp)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ConfirmPanel("Yes", Palette.alert, onYes)
            ConfirmPanel("No", Palette.dotOn, onNo)
        }
    }
}

@Composable
private fun ConfirmPanel(label: String, color: Color, onClick: () -> Unit) {
    Box(
        Modifier
            .size(width = 64.dp, height = 48.dp)
            .border(2.dp, color, RoundedCornerShape(8.dp))
            .background(Palette.lcd, RoundedCornerShape(8.dp))
            .pointerInput(label) { detectTapGestures { onClick() } },
        contentAlignment = Alignment.Center,
    ) { DotText(label, color, dot = 2.5.dp) }
}

/** Call icon slot beside a switch screen card */
private val ALARM_SLOT = 24.dp

/** Switch screen entry: a pet being raised, or a new egg in an empty slot */
private sealed interface PickItem {
    val key: String

    data class PetItem(val slot: SlotSummary) : PickItem {
        override val key get() = slot.id
    }

    data object AddItem : PickItem {
        override val key get() = "+add"
    }
}

private fun pickItems(slots: List<SlotSummary>, canAdd: Boolean): List<PickItem> =
    slots.map { PickItem.PetItem(it) } + if (canAdd) listOf(PickItem.AddItem) else emptyList()

/**
  * Digimon switch: a carousel that cycles when the crown is turned (user decision).
  * The center (focused) card is full size; the cards before/after are smaller, darker and behind. When focus moves they rotate around to the back.
  * Tap center = switch/new egg, long-press center = release, tap a small card = focus that card.
 */
@Composable
private fun PetCarousel(
    items: List<PickItem>,
    needIcon: (CareNeed) -> Sprite?,
    focus: Int,
    onFocus: (Int) -> Unit,
    onPick: (String) -> Unit,
    onAdd: () -> Unit,
    onRelease: (String) -> Unit,
    onBack: () -> Unit,
) {
    val n = items.size
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        items.forEachIndexed { i, item ->
            // Cyclic distance from focus: 0 = center, -1 = above, +1 = below
            var d = ((i - focus) % n + n) % n
            if (d > n / 2) d -= n
            if (n == 2 && d == -1) d = 1
            val visible = d in -1..1
            val y by animateDpAsState(if (visible) CAROUSEL_GAP * d else 0.dp, label = "y")
            val scale by animateFloatAsState(if (d == 0) 1f else if (visible) 0.62f else 0.3f, label = "scale")
            val alpha by animateFloatAsState(if (d == 0) 1f else if (visible) 0.45f else 0f, label = "alpha")
            key(item.key) {
                Box(
                    Modifier
                        .zIndex(if (d == 0) 2f else if (visible) 1f else 0f)
                        .offset(y = y - CAROUSEL_LIFT)
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            this.alpha = alpha
                        },
                ) {
                    val focused = d == 0
                    when (item) {
                        is PickItem.PetItem -> PetCard(
                            item.slot,
                            icon = needIcon,
                            onTap = { if (focused) onPick(item.slot.id) else onFocus(i) },
                            onLongPress = if (focused) ({ onRelease(item.slot.id) }) else null,
                        )
                        PickItem.AddItem -> AddCard(onTap = { if (focused) onAdd() else onFocus(i) })
                    }
                }
            }
        }
        Box(Modifier.align(Alignment.BottomCenter).padding(bottom = 14.dp).zIndex(3f)) { BackKey(onBack) }
    }
}

/** Spacing between front and back cards */
private val CAROUSEL_GAP = 52.dp

/** Shift the whole list up slightly so it doesn't overlap the back button below */
private val CAROUSEL_LIFT = 10.dp

/**
  * Pet card: mini LCD + status icons on both sides (original pixel art).
  * Left = conditions (sleep, sick, injured), right = to-dos (near death, hunger, strength, lights off, poop). Calling/danger in orange
 */
@Composable
private fun PetCard(s: SlotSummary, icon: (CareNeed) -> Sprite?, onTap: () -> Unit, onLongPress: (() -> Unit)?) {
    val border = when {
        s.calling -> Palette.alert
        s.current -> Palette.dotOn
        else -> Palette.dotOff
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        NeedColumn(s.needs.filter { it.need.side == CareNeed.Side.LEFT }, icon)
        Box(
            Modifier
                // Inner 84×47 = mini LCD aspect ratio (32:18)
                .size(width = 90.dp, height = 53.dp)
                .background(Color.Black, RoundedCornerShape(6.dp))
                .border(2.dp, border, RoundedCornerShape(6.dp))
                .padding(3.dp),
            contentAlignment = Alignment.Center,
        ) {
            Lcd(s.thumbnail, Modifier.fillMaxWidth(), onLongPress = onLongPress) { _, _ -> onTap() }
        }
        NeedColumn(s.needs.filter { it.need.side == CareNeed.Side.RIGHT }, icon)
    }
}

/** Vertical column of status icons beside a card (max 4) */
@Composable
private fun NeedColumn(needs: List<NeedBadge>, icon: (CareNeed) -> Sprite?) {
    Column(
        Modifier.size(width = ALARM_SLOT, height = 53.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        needs.take(4).forEach { b ->
            val color = if (b.urgent) Palette.alert else Palette.dotOn
            val sprite = icon(b.need)
            if (sprite == null) {
                Image(
                    painterResource(R.drawable.ic_call),
                    contentDescription = b.need.name,
                    modifier = Modifier.size(12.dp),
                    colorFilter = ColorFilter.tint(Palette.alert),
                )
            } else {
                // Slightly smaller icon cells so even the 9-cell speech bubble doesn't touch the neighboring card or screen edge
                DotIcon(sprite, color, Modifier.size(width = 16.dp, height = 13.dp))
            }
        }
    }
}

/** Crops original pixel art to its bounds as a small icon */
@Composable
private fun DotIcon(sprite: Sprite, color: Color, modifier: Modifier) {
    Canvas(modifier) {
        var top = 16; var bottom = -1; var left = 32; var right = -1
        for (r in 0 until 16) for (c in 0 until 32) if (sprite.isOn(r, c)) {
            if (r < top) top = r
            if (r > bottom) bottom = r
            if (c < left) left = c
            if (c > right) right = c
        }
        if (bottom < 0) return@Canvas
        val w = right - left + 1
        val h = bottom - top + 1
        val cell = minOf(size.width / w, size.height / h)
        val ox = (size.width - cell * w) / 2
        val oy = (size.height - cell * h) / 2
        for (r in top..bottom) for (c in left..right) if (sprite.isOn(r, c)) {
            drawRect(color, Offset(ox + (c - left) * cell, oy + (r - top) * cell), Size(cell, cell))
        }
    }
}

@Composable
private fun AddCard(onTap: () -> Unit) {
    Box(
        Modifier
            .size(width = 90.dp, height = 53.dp)
            .background(Color.Black, RoundedCornerShape(6.dp))
            .border(2.dp, Palette.dotOff, RoundedCornerShape(6.dp))
            .pointerInput(Unit) { detectTapGestures { onTap() } },
        contentAlignment = Alignment.Center,
    ) { DotText("+ NEW EGG", Palette.dotOn, dot = 1.6.dp) }
}

@Composable
private fun SideLabel(text: String, modifier: Modifier) {
    Box(modifier.size(width = 28.dp, height = 28.dp), contentAlignment = Alignment.Center) {
        // Small dots so up to 3 digits fit
        DotText(text, Palette.dotOn, dot = if (text.length > 2) 1.2.dp else 1.6.dp)
    }
}

/** 3×3 menu: 8 original icons + back in the bottom right */
@Composable
private fun MenuGrid(attention: Boolean, onSelect: (Int) -> Unit, onBack: () -> Unit) {
    Column(
        Modifier.fillMaxSize(0.78f),
        verticalArrangement = Arrangement.SpaceEvenly,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        for (row in 0 until 3) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                for (col in 0 until 3) {
                    val i = row * 3 + col
                    Box(
                        Modifier
                            .size(44.dp)
                            .background(Palette.lcd, CircleShape)
                            .pointerInput(i) { detectTapGestures { if (i == 8) onBack() else onSelect(i) } },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (i == 8) {
                            BackIcon(Palette.icon, 24.dp)
                        } else {
                            Image(
                                painterResource(MENU_ICONS[i]),
                                contentDescription = null,
                                modifier = Modifier.size(26.dp),
                                colorFilter = ColorFilter.tint(if (i == 7 && attention) Palette.alert else Palette.icon),
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
  * Pixel LCD. Like the original, off cells are drawn faintly for an LCD look.
  * If the frame is wider than the original width (32 cells) (menu screens), cells are shrunk so everything fits.
  * One extra blank row is drawn above and below so the top/bottom rows don't look clipped at the edge (user suggestion).
  * These margin rows carry the correction dots from [LcdFrame.above]/[LcdFrame.below] (e.g. the top edge of the medicine speech bubble).
  * Tapping passes the (row, column) cell coordinate, so touch choices match the dot area exactly.
 */
@Composable
private fun Lcd(
    frame: LcdFrame,
    modifier: Modifier,
    onLongPress: (() -> Unit)? = null,
    onTap: (row: Int, col: Int) -> Unit,
) {
    val current by rememberUpdatedState(frame)
    val theme = LocalLcdTheme.current
    Canvas(
        modifier
            .aspectRatio(LcdFrame.WIDTH / LcdGeometry.ROWS.toFloat())
            .background(theme.panel)
            .pointerInput(onLongPress != null) {
                detectTapGestures(
                    onLongPress = onLongPress?.let { f -> { _ -> f() } },
                ) { pos ->
                    val g = LcdGeometry(current.width, size.width.toFloat(), size.height.toFloat())
                    onTap(((pos.y - g.top) / g.cell).toInt() - LcdGeometry.MARGIN_ROWS, ((pos.x - g.left) / g.cell).toInt())
                }
            },
    ) {
        val g = LcdGeometry(frame.width, size.width, size.height)
        val gap = g.cell * 0.12f
        // Original theme: scenery image under the LCD with semi-transparent black dots on top (photo-like image, so scale smoothly)
        theme.background?.let { bg ->
            drawImage(
                bg,
                dstOffset = IntOffset(g.left.toInt(), g.top.toInt()),
                dstSize = IntSize((g.cell * frame.width).toInt(), (g.cell * LcdGeometry.ROWS).toInt()),
                filterQuality = FilterQuality.Low,
            )
        }
        for (r in 0 until LcdGeometry.ROWS) for (c in 0 until frame.width) {
            drawRect(
                color = if (frame.isOn(r - LcdGeometry.MARGIN_ROWS, c)) theme.dotOn else theme.dotOff,
                topLeft = Offset(g.left + c * g.cell + gap / 2, g.top + r * g.cell + gap / 2),
                size = Size(g.cell - gap, g.cell - gap),
            )
        }
    }
}

/** Cell size and centering margins */
private class LcdGeometry(columns: Int, width: Float, height: Float) {
    val cell = minOf(width / columns, height / ROWS)
    val left = (width - cell * columns) / 2
    val top = (height - cell * ROWS) / 2

    companion object {
        /** Blank rows above and below */
        const val MARGIN_ROWS = 1
        /** Rows drawn: 16 game rows + blank rows above and below */
        const val ROWS = LcdFrame.HEIGHT + 2 * MARGIN_ROWS
    }
}

@Composable
/** Speed hack C key: time flies while it is held down (lit while pressed) */
private fun HackKey(onHold: (down: Boolean) -> Unit) {
    var held by remember { mutableStateOf(false) }
    Box(
        Modifier
            .size(width = 44.dp, height = 28.dp)
            .pixelPill(if (held) Palette.dotOn else Palette.dotOff, outline = Palette.dotOn)
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown()
                    held = true
                    onHold(true)
                    waitForUpOrCancellation()
                    held = false
                    onHold(false)
                }
            },
        contentAlignment = Alignment.Center,
    ) { DotText("C", if (held) Palette.dotOff else Palette.dotOn, dot = 2.dp) }
}

@Composable
private fun BackKey(onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.size(width = 44.dp, height = 28.dp),
        colors = ButtonDefaults.filledTonalButtonColors(),
    ) { BackIcon(Palette.dotOn, 16.dp) }
}
