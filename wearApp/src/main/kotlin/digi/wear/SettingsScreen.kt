package digi.wear

import androidx.compose.foundation.Image
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.runtime.LaunchedEffect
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

/**
  * Watch settings (replaces the original Preference). Saved immediately on change.
  * Many items, so it scrolls vertically; crown rotation is passed in from outside ([scroll]).
  * Hidden: the list stops at the end like a rubber band, but keep pulling past the bottom ([PULLS_TO_COVER] times in a row,
  * by finger or crown — [crownPulls] counts crown turns at the end) and you drop into the Digivice's back cover.
 */
@Composable
fun SettingsScreen(settings: Settings, scroll: ScrollState, crownPulls: Int, onChanged: () -> Unit, onBack: () -> Unit) {
    var timeout by remember { mutableIntStateOf(settings.menuTimeoutSeconds) }
    var theme by remember { mutableIntStateOf(settings.theme) }
    var haptics by remember { mutableStateOf(settings.haptics) }
    var alarms by remember { mutableStateOf(settings.alarms) }
    var hack by remember { mutableStateOf(settings.speedHack) }
    val buzz = rememberHaptics()
    var coverOpen by remember { mutableStateOf(false) }
    val pulls = remember { ArrayDeque<Long>() }

    // One pull past the bottom; enough of them in quick succession opens the back cover
    fun pulledPastEnd() {
        val now = System.currentTimeMillis()
        while (pulls.isNotEmpty() && now - pulls.first() > PULL_WINDOW_MS) pulls.removeFirst()
        pulls.addLast(now)
        if (pulls.size >= PULLS_TO_COVER) {
            pulls.clear()
            coverOpen = true
            buzz.play(listOf(Cue.BUTTON))
        }
    }
    LaunchedEffect(crownPulls) { if (crownPulls > 0 && !coverOpen) pulledPastEnd() }

    if (coverOpen) {
        // The back cover "space": classic Pendulum trick (open the back, pencil the contact → C fast-forwards time)
        Column(
            Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        ) {
            BackCover(hack, buzz) { on -> settings.speedHack = on; hack = on; onChanged() }
            RoundKey("back", content = { BackIcon(Fg) }, onClick = { coverOpen = false })
        }
        return
    }

    // Finger drags that keep going after the list hits the bottom (the stretch/rubber band): one pull per drag
    val endPull = remember(scroll) {
        object : NestedScrollConnection {
            var pulled = 0f
            var counted = false

            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                if (source == NestedScrollSource.UserInput && available.y < 0f && scroll.value == scroll.maxValue) {
                    pulled -= available.y
                    if (!counted && pulled > PULL_PX) {
                        counted = true
                        pulledPastEnd()
                    }
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                pulled = 0f
                counted = false
                return Velocity.Zero
            }
        }
    }

    Column(
        Modifier.fillMaxSize().nestedScroll(endPull).verticalScroll(scroll).padding(horizontal = 30.dp),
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
        Item("VIBRATION") { Toggle(haptics) { settings.haptics = !haptics; haptics = settings.haptics; onChanged() } }
        Item("ALERTS") { Toggle(alarms) { settings.alarms = !alarms; alarms = settings.alarms; onChanged() } }

        RoundKey("back", content = { BackIcon(Fg) }, onClick = onBack)
        Spacer(Modifier.height(36.dp))
    }
}

/** Pulls past the bottom of the settings, within [PULL_WINDOW_MS] of each other, that open the back cover */
private const val PULLS_TO_COVER = 3
private const val PULL_WINDOW_MS = 2_500L
/** How far a finger drag must go past the bottom to count as one pull */
private const val PULL_PX = 40f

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
