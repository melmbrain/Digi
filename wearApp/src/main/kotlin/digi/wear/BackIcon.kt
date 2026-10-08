package digi.wear

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Pixel back icon (Pixelarticons "undo" shape, res/drawable/ic_back.xml) */
@Composable
fun BackIcon(color: Color, size: Dp = 22.dp) {
    Image(
        painterResource(R.drawable.ic_back),
        contentDescription = "Back",
        modifier = Modifier.size(width = size, height = size * 8 / 9),
        colorFilter = ColorFilter.tint(color),
    )
}
