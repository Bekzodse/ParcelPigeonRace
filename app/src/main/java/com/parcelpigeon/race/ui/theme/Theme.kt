package com.parcelpigeon.race.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val BackgroundGray = Color(0xFFF5F6F8)
val CardSurface = Color.White
val PrimaryGreen = Color(0xFF3FB480)
val DisabledButtonBackground = Color(0xFFE2E5E9)
val DisabledButtonContent = Color(0xFFA0A8B0)
val TextPrimary = Color(0xFF212B36)
val TextSecondary = Color(0xFF637381)
val PlaceholderSurface = Color(0xFFE7EAEE)
val ErrorSurface = Color(0xFFFEE2E2)
val ErrorText = Color(0xFFDC2626)

private val LightColorScheme = lightColorScheme(
    primary = PrimaryGreen,
    onPrimary = Color.White,
    background = BackgroundGray,
    onBackground = TextPrimary,
    surface = CardSurface,
    onSurface = TextPrimary,
    surfaceVariant = PlaceholderSurface,
    onSurfaceVariant = TextSecondary
)

@Composable
fun ParcelPigeonRaceTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        content = content
    )
}
