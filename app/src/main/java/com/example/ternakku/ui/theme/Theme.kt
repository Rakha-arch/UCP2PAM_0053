package com.example.ternakku.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * Tema TernakKU: hijau gelap dengan aksen lime.
 *
 * Skema gelap dipakai tetap (tidak mengikuti mode perangkat) supaya
 * tampilan aplikasi sama di semua HP dan sesuai desain yang dipakai.
 * Dynamic color tidak dipakai agar warna lime tetap muncul.
 */
private val TernakKUColors = darkColorScheme(
    primary = Lime,
    onPrimary = Color(0xFF10230F),
    primaryContainer = Color(0xFF1F3D24),
    onPrimaryContainer = Lime,

    secondary = TextMuted,
    onSecondary = BgDark,
    secondaryContainer = SurfaceVariantDark,
    onSecondaryContainer = TextPrimary,

    tertiary = StatusTerjual,
    onTertiary = BgDark,

    background = BgDark,
    onBackground = TextPrimary,

    surface = SurfaceDark,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = TextMuted,

    outline = BorderDark,
    outlineVariant = BorderDark,

    error = ErrorRed,
    onError = Color.White
)

@Composable
fun TernakKUTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = TernakKUColors,
        typography = TernakKUTypography,
        content = content
    )
}
