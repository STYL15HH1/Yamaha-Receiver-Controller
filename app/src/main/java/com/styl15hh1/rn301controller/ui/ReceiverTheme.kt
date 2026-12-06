package com.styl15hh1.rn301controller.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** App appearance is always dark. The legacy parameter remains source-compatible with previews. */
@Suppress("UNUSED_PARAMETER")
@Composable
internal fun ReceiverTheme(dark: Boolean, content: @Composable () -> Unit) {
    val colors = darkColorScheme(
        primary = Color(0xFF8DE8D0), onPrimary = Color(0xFF06382D),
        primaryContainer = Color(0xFF204039), onPrimaryContainer = Color(0xFFB4F3DF),
        secondary = Color(0xFFA7C7BE), onSecondary = Color(0xFF17372F),
        secondaryContainer = Color(0xFF2A403A), onSecondaryContainer = Color(0xFFD0E9E1),
        tertiary = Color(0xFF89CEC8), tertiaryContainer = Color(0xFF244340),
        background = Color(0xFF0B1215), onBackground = Color(0xFFEDF3F3),
        surface = Color(0xFF172325), onSurface = Color(0xFFEDF3F3),
        surfaceVariant = Color(0xFF303A39), onSurfaceVariant = Color(0xFFA3AEAD),
        surfaceContainerLowest = Color(0xFF0C1010), surfaceContainerLow = Color(0xFF151C1E),
        surfaceContainer = Color(0xFF202726), surfaceContainerHigh = Color(0xFF28302F),
        surfaceContainerHighest = Color(0xFF323C39),
        outline = Color(0xFF64756E), outlineVariant = Color(0xFF304746)
    )
    val base = Typography()
    MaterialTheme(colorScheme = colors,
        shapes = Shapes(extraSmall = RoundedCornerShape(8.dp), small = RoundedCornerShape(16.dp),
            medium = RoundedCornerShape(18.dp), large = RoundedCornerShape(20.dp),
            extraLarge = RoundedCornerShape(20.dp)),
        typography = base.copy(
            headlineSmall = base.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
            titleLarge = base.titleLarge.copy(fontWeight = FontWeight.SemiBold),
            titleMedium = base.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            displayLarge = base.displayLarge.copy(fontWeight = FontWeight.Light)
        ), content = content)
}
