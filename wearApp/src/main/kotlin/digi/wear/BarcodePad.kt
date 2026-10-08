package digi.wear

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

private val PadFg = Color(0xFFC6E3A0)
private val PadDim = Color(0xFF4A5642)
private val PadPanel = Color(0xFF151A13)
private val PadAccent = Color(0xFFFFB454)

/**
  * Barcode digit entry (the original scans with the camera; the watch version enters the digits under a product barcode directly).
  * Under the original rules an opponent only appears with 6+ digits, so OK turns on from 6 digits. Max 14 digits (EAN-13, ITF-14).
 */
@Composable
fun BarcodePad(onSubmit: (String) -> Unit, onCancel: () -> Unit) {
    var code by remember { mutableStateOf("") }
    val ready = code.length >= MIN_DIGITS

    Column(
        Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
    ) {
        // Entered digits (placeholder underline when empty)
        Box(Modifier.size(width = 130.dp, height = 18.dp), contentAlignment = Alignment.Center) {
            if (code.isEmpty()) {
                DotText("-".repeat(MIN_DIGITS), PadDim, dot = 1.5.dp)
            } else {
                // Many digits: shrink the text to fit on one line
                DotText(code, PadFg, dot = if (code.length > 10) 1.3.dp else 1.6.dp)
            }
        }
        val rows = listOf("123", "456", "789")
        rows.forEach { keys ->
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                keys.forEach { k ->
                    PadKey(enabled = code.length < MAX_DIGITS, onClick = { code += k }) { DotText(k.toString(), PadFg, dot = 2.dp) }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            // Nothing to delete: cancel; otherwise delete one digit
            PadKey(onClick = { if (code.isEmpty()) onCancel() else code = code.dropLast(1) }) {
                if (code.isEmpty()) {
                    BackIcon(PadFg, 16.dp)
                } else {
                    Image(
                        painterResource(R.drawable.ic_backspace),
                        contentDescription = "Delete",
                        modifier = Modifier.size(width = 20.dp, height = 14.dp),
                        colorFilter = ColorFilter.tint(PadFg),
                    )
                }
            }
            PadKey(enabled = code.length < MAX_DIGITS, onClick = { code += '0' }) { DotText("0", PadFg, dot = 2.dp) }
            PadKey(enabled = ready, accent = true, onClick = { onSubmit(code) }) {
                DotText("OK", if (ready) PadAccent else PadDim, dot = 2.dp)
            }
        }
    }
}

private const val MIN_DIGITS = 6
private const val MAX_DIGITS = 14

@Composable
private fun PadKey(
    enabled: Boolean = true,
    accent: Boolean = false,
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    Box(
        Modifier
            .size(width = 40.dp, height = 30.dp)
            .background(PadPanel, RoundedCornerShape(6.dp))
            .border(1.dp, if (accent && enabled) PadAccent else PadDim, RoundedCornerShape(6.dp))
            .pointerInput(enabled, onClick) { detectTapGestures { if (enabled) onClick() } },
        contentAlignment = Alignment.Center,
    ) { content() }
}
