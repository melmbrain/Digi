package digi.wear

import androidx.compose.foundation.Image
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import digi.core.Cue
import digi.core.Settings

private val Fg = Color(0xFFC6E3A0)
private val Dim = Color(0xFF6E7F62)
private val Panel = Color(0xFF151A13)
private val Off = Color(0xFF4A5642)

/** Crown input for the settings screen: MainActivity forwards raw crown pixels here (positive = scroll down) */
class CrownRelay {
    internal var listener: ((Float) -> Unit)? = null
    fun send(px: Float) { listener?.invoke(px) }
}

/**
  * Watch settings (replaces the original Preference). Saved immediately on change.
  * Scrolls smoothly by finger or crown (raw crown pixels via [crown]); at either end it gives like a rubber band and springs back.
  * Hidden: stretch past the bottom beyond [FLICK_AT] and it flicks over to the Digivice's back cover, which springs into the
  * center; stretching the cover downward the same way flicks back to the settings.
 */
@Composable
fun SettingsScreen(settings: Settings, scroll: ScrollState, crown: CrownRelay, onChanged: () -> Unit, onBack: () -> Unit) {
    var timeout by remember { mutableIntStateOf(settings.menuTimeoutSeconds) }
    var theme by remember { mutableIntStateOf(settings.theme) }
    var haptics by remember { mutableStateOf(settings.haptics) }
    var sound by remember { mutableStateOf(settings.sound) }
    var alarms by remember { mutableStateOf(settings.alarms) }
    var hack by remember { mutableStateOf(settings.speedHack) }
    val buzz = rememberHaptics()
    val scope = rememberCoroutineScope()
    // Two stacked pages: settings (0) and the back cover (1) right below it. [page] slides between them
    var onCover by remember { mutableStateOf(false) }
    val page = remember { Animatable(0f) }
    var height by remember { mutableIntStateOf(1) }
    // Rubber band: how far the current page is pulled past an end (px; negative = past the bottom)
    val rubber = remember { Animatable(0f) }
    val maxStretch = with(LocalDensity.current) { MAX_STRETCH.toPx() }
    var springBack by remember { mutableStateOf<Job?>(null) }

    /** Flick to the other page; the stretch carries over so it moves on from where your finger left it, then springs to center */
    fun flick(toCover: Boolean) {
        springBack?.cancel()
        onCover = toCover
        val carried = page.value - rubber.value / height
        scope.launch {
            rubber.snapTo(0f)
            page.snapTo(carried)
            page.animateTo(if (toCover) 1f else 0f, PAGE_SPRING)
        }
        buzz.play(listOf(Cue.BUTTON))
    }

    /** Stretch further past an end (the further it goes, the harder it pulls back); beyond [FLICK_AT] it flicks over */
    fun stretchBy(delta: Float) {
        springBack?.cancel()
        val give = (RUBBER_GIVE * (1f - abs(rubber.value) / maxStretch)).coerceAtLeast(0.05f)
        val next = (rubber.value + delta * give).coerceIn(-maxStretch, maxStretch)
        scope.launch { rubber.snapTo(next) }
        when {
            !onCover && next <= -maxStretch * FLICK_AT -> flick(toCover = true)
            onCover && next >= maxStretch * FLICK_AT -> flick(toCover = false)
        }
    }

    fun release(velocity: Float = 0f, after: Long = 0L) {
        springBack?.cancel()
        springBack = scope.launch {
            delay(after)
            rubber.animateTo(0f, RUBBER_SPRING, initialVelocity = velocity)
        }
    }

    // Crown: smooth pixel scrolling; past an end (or anywhere on the cover) it stretches, springing back once the crown stops
    DisposableEffect(crown) {
        crown.listener = { px ->
            val canMove = !onCover && (if (px > 0) scroll.value < scroll.maxValue else scroll.value > 0)
            if (rubber.value == 0f && canMove && !page.isRunning) {
                scroll.dispatchRawDelta(px)
            } else {
                stretchBy(-px * CROWN_STRETCH)
                release(after = CROWN_IDLE_MS)
            }
        }
        onDispose { crown.listener = null }
    }

    // Finger on the settings list: leftover drag at either end stretches it; flinging into an end bounces
    val rubberBand = remember(scroll) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                // Dragging back while stretched: undo the stretch first
                val r = rubber.value
                if (source == NestedScrollSource.UserInput && r != 0f && available.y != 0f && (r > 0) != (available.y > 0)) {
                    val next = if (r > 0) (r + available.y).coerceAtLeast(0f) else (r + available.y).coerceAtMost(0f)
                    springBack?.cancel()
                    scope.launch { rubber.snapTo(next) }
                    return Offset(0f, available.y)
                }
                return Offset.Zero
            }

            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                if (source != NestedScrollSource.UserInput || available.y == 0f || onCover) return Offset.Zero
                stretchBy(available.y)
                return Offset(0f, available.y)
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (rubber.value != 0f) {
                    release()
                    return available
                }
                return Velocity.Zero
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                // A fling that runs into an end: bounce off it
                if (available.y != 0f && !onCover) release(available.y * FLING_BOUNCE)
                return available
            }
        }
    }

    Box(Modifier.fillMaxSize().onSizeChanged { height = it.height.coerceAtLeast(1) }) {
        // Back cover page (the classic Pendulum trick: open the back, pencil the contact -> C fast-forwards time).
        // Drag it like a rubber sheet; pulled down far enough it flicks back up to the settings
        if (onCover || page.value > 0f) {
            Column(
                Modifier
                    .fillMaxSize()
                    .graphicsLayer { translationY = rubber.value + (1f - page.value) * height }
                    .pointerInput(Unit) {
                        detectVerticalDragGestures(
                            onDragEnd = { release() },
                            onDragCancel = { release() },
                        ) { change, dy ->
                            if (onCover) {
                                stretchBy(dy)
                                change.consume()
                            }
                        }
                    },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
            ) {
                BackCover(hack, buzz) { on -> settings.speedHack = on; hack = on; onChanged() }
                RoundKey("back", content = { BackIcon(Fg) }, onClick = { flick(toCover = false) })
            }
        }

    Column(
        Modifier
            .fillMaxSize()
            .graphicsLayer { translationY = rubber.value - page.value * height }
            .nestedScroll(rubberBand)
            .verticalScroll(scroll, enabled = !onCover, overscrollEffect = null)
            .padding(horizontal = 30.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Spacer(Modifier.height(36.dp))
        DotText("SETTINGS", Fg, dot = 2.dp)

        // Menu auto-return
        Item("MENU TIMEOUT") {
            RoundKey("-", onClick = { settings.menuTimeoutSeconds = settings.previousMenuTimeout(); timeout = settings.menuTimeoutSeconds; onChanged() })
            DotText(if (timeout == 0) "OFF" else "${timeout}S", Fg, dot = 2.5.dp)
            RoundKey("+", onClick = { settings.menuTimeoutSeconds = settings.nextMenuTimeout(); timeout = settings.menuTimeoutSeconds; onChanged() })
        }

        // Theme: left/right while viewing the preview
        Item("THEME") {
            RoundKey("<", onClick = { settings.theme = (theme + LcdTheme.COUNT - 1) % LcdTheme.COUNT; theme = settings.theme; onChanged() })
            ThemePreview(theme)
            RoundKey(">", onClick = { settings.theme = (theme + 1) % LcdTheme.COUNT; theme = settings.theme; onChanged() })
        }

        // Vibration / notifications
        Item("SOUND") { Toggle(sound) { settings.sound = !sound; sound = settings.sound; onChanged() } }
        Item("VIBRATION") { Toggle(haptics) { settings.haptics = !haptics; haptics = settings.haptics; onChanged() } }
        Item("ALERTS") { Toggle(alarms) { settings.alarms = !alarms; alarms = settings.alarms; onChanged() } }

        RoundKey("back", content = { BackIcon(Fg) }, onClick = onBack)
        Spacer(Modifier.height(36.dp))
    }
    }
}

/** Stretch past the bottom beyond this fraction of [MAX_STRETCH] flicks over to the back cover (and back) */
private const val FLICK_AT = 0.45f
/** Crown past an end stretches less per pixel than a finger, so one quick turn doesn't flick straight over */
private const val CROWN_STRETCH = 0.35f
/** Crown stopped this long -> spring back */
private const val CROWN_IDLE_MS = 150L
/** Page flick: slides over and settles in the center with a little bounce */
private val PAGE_SPRING = spring<Float>(dampingRatio = 0.6f, stiffness = Spring.StiffnessLow)

/** Rubber band: furthest stretch, how much of the pull it follows at first, the spring back, and fling bounce strength */
private val MAX_STRETCH = 96.dp
private const val RUBBER_GIVE = 0.6f
private val RUBBER_SPRING = spring<Float>(dampingRatio = 0.55f, stiffness = Spring.StiffnessMediumLow)
private const val FLING_BOUNCE = 0.15f

/** Item: name + control row */
@Composable
private fun Item(label: String, content: @Composable () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        DotText(label, Dim, dot = 1.5.dp)
        Row(
            Modifier.padding(top = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) { content() }
    }
}

/** Theme preview: background + a few dots */
@Composable
private fun ThemePreview(id: Int) {
    val t = lcdTheme(id)
    Box(
        Modifier.size(width = 64.dp, height = 36.dp).clip(RoundedCornerShape(4.dp)).background(t.panel),
        contentAlignment = Alignment.Center,
    ) {
        t.background?.let {
            Image(it, null, Modifier.fillMaxSize(), contentScale = ContentScale.FillBounds, filterQuality = FilterQuality.Low)
        }
        DotText(if (id == 0) "DARK" else id.toString(), t.dotOn, dot = 2.dp)
    }
}

/** On/off */
@Composable
private fun Toggle(on: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .size(width = 72.dp, height = 34.dp)
            .pixelPill(Panel, outline = if (on) Fg else Off)
            .pointerInput(on) { detectTapGestures { onClick() } },
        contentAlignment = Alignment.Center,
    ) { DotText(if (on) "ON" else "OFF", if (on) Fg else Off, dot = 2.dp) }
}

@Composable
private fun RoundKey(
    label: String,
    content: @Composable () -> Unit = { DotText(label, Fg, dot = 2.5.dp) },
    onClick: () -> Unit,
) {
    Box(
        Modifier
            .size(40.dp)
            .pixelPill(Panel)
            .pointerInput(label, onClick) { detectTapGestures { onClick() } },
        contentAlignment = Alignment.Center,
    ) { content() }
}
