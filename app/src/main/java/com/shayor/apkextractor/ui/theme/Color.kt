package com.shayor.apkextractor.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver

// Material's base schemes; [frosted] lays the app's own palette over them.

val Ink = Color(0xFF0A84FF)
val InkLight = Color(0xFF6DB6FF)

val LightColors = lightColorScheme(
    primary = Ink,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE3F0FF),
    onPrimaryContainer = Color(0xFF00336B),
    secondary = Color(0xFF5F6472),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFECEEF3),
    onSecondaryContainer = Color(0xFF1B1E26),
    tertiary = Ink,
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFE3F0FF),
    onTertiaryContainer = Color(0xFF00336B),
    error = Color(0xFFF0443A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFE6E4),
    onErrorContainer = Color(0xFF8A1A13),
    background = Color(0xFFF5F6F9),
    onBackground = Color(0xFF1B1E26),
    surface = Color(0xFFF5F6F9),
    onSurface = Color(0xFF1B1E26),
    surfaceVariant = Color(0xFFECEEF3),
    onSurfaceVariant = Color(0xFF5F6472),
    outline = Color(0xFFC9CCD6),
    outlineVariant = Color(0xFFE2E4EA),
    inverseSurface = Color(0xFF1B1E26),
    inverseOnSurface = Color(0xFFEDEFF4),
    inversePrimary = InkLight,
    surfaceTint = Color.Transparent,
    surfaceBright = Color(0xFFFFFFFF),
    surfaceDim = Color(0xFFE6E8EE),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF5F6F9),
    surfaceContainer = Color(0xFFEFF1F5),
    surfaceContainerHigh = Color(0xFFECEEF3),
    surfaceContainerHighest = Color(0xFFDDE0E7),
    scrim = Color(0xFF000000),
)

val DarkColors = darkColorScheme(
    primary = Color(0xFF3D9BFF),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF132A47),
    onPrimaryContainer = Color(0xFFD6E8FF),
    secondary = Color(0xFF9EA4B2),
    onSecondary = Color(0xFF0B0D12),
    secondaryContainer = Color(0xFF1E222B),
    onSecondaryContainer = Color(0xFFEDEFF4),
    tertiary = InkLight,
    onTertiary = Color(0xFF0B2240),
    tertiaryContainer = Color(0xFF132A47),
    onTertiaryContainer = Color(0xFFD6E8FF),
    error = Color(0xFFFF5B50),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFF3B1513),
    onErrorContainer = Color(0xFFFFB4AE),
    background = Color(0xFF0B0D12),
    onBackground = Color(0xFFEDEFF4),
    surface = Color(0xFF0B0D12),
    onSurface = Color(0xFFEDEFF4),
    surfaceVariant = Color(0xFF1E222B),
    onSurfaceVariant = Color(0xFF9EA4B2),
    outline = Color(0xFF353A47),
    outlineVariant = Color(0xFF262A33),
    inverseSurface = Color(0xFFEDEFF4),
    inverseOnSurface = Color(0xFF1B1E26),
    inversePrimary = Ink,
    surfaceTint = Color.Transparent,
    surfaceBright = Color(0xFF353A47),
    surfaceDim = Color(0xFF0B0D12),
    surfaceContainerLowest = Color(0xFF15181F),
    surfaceContainerLow = Color(0xFF15181F),
    surfaceContainer = Color(0xFF1A1E26),
    surfaceContainerHigh = Color(0xFF1E222B),
    surfaceContainerHighest = Color(0xFF2A2F3A),
    scrim = Color(0xFF000000),
)

/** Window background colors used before Compose draws its first frame. */
val LightWindowBackground = Color(0xFFE6E8EB)
val DarkWindowBackground = Color(0xFF12161D)

/**
 * The frosted palette by what a colour is for in lists and sheets. Read with [iosColors].
 *
 * @property cell a row or a group on glass: translucent.
 * @property elevatedCell a solid surface that floats by itself, such as a menu.
 */
@Immutable
data class IosPalette(
    val dark: Boolean,
    val groupedBackground: Color,
    val cell: Color,
    val elevatedCell: Color,
    val sheet: Color,
    val label: Color,
    val secondaryLabel: Color,
    val tertiaryLabel: Color,
    val separator: Color,
    val fill: Color,
    val tertiaryFill: Color,
    /** Done, and take care: both in the accent, so a sheet never mixes hues. Only [red] stands apart. */
    val good: Color,
    val caution: Color,
    val red: Color,
)

fun iosPalette(p: FrostPalette) = IosPalette(
    dark = p.dark,
    groupedBackground = p.base[1],
    cell = p.chip,
    elevatedCell = p.tile.compositeOver(p.base[1]),
    sheet = p.base[1],
    label = p.ink,
    secondaryLabel = p.muted,
    tertiaryLabel = p.muted.copy(alpha = 0.85f),
    separator = p.ink.copy(alpha = 0.08f),
    fill = p.ink.copy(alpha = 0.18f),
    tertiaryFill = p.ink.copy(alpha = 0.07f),
    good = p.accentLine,
    caution = p.accentLine,
    red = p.red,
)

val LocalIosPalette = staticCompositionLocalOf { iosPalette(frostPalette(dark = false, pureBlack = false, accent = null)) }

val iosColors: IosPalette
    @Composable @ReadOnlyComposable get() = LocalIosPalette.current

/** Material's scheme from the frosted palette, for the few Material components in use. */
fun ColorScheme.frosted(p: FrostPalette): ColorScheme {
    val solid = p.tile.compositeOver(p.base[1])
    val onLink = if (p.dark) p.onInk else Color.White
    return copy(
        primary = p.link, onPrimary = onLink, primaryContainer = p.accent, onPrimaryContainer = p.onAccent,
        secondary = p.muted, onSecondary = onLink,
        tertiary = p.accentLine, onTertiary = p.onAccent, tertiaryContainer = p.accent, onTertiaryContainer = p.onAccent,
        error = p.red,
        background = p.base[1], onBackground = p.ink, surface = p.base[1], onSurface = p.ink, onSurfaceVariant = p.muted,
        surfaceContainerLowest = solid, surfaceContainerLow = solid, surfaceContainer = solid,
        surfaceContainerHigh = p.ink.copy(alpha = 0.07f).compositeOver(solid),
        surfaceContainerHighest = p.ink.copy(alpha = 0.12f).compositeOver(solid),
        inverseSurface = p.ink, inverseOnSurface = p.onInk, inversePrimary = p.accentOnInk,
    )
}

// -------------------------------------------------------------------------------------------------
// User accent
// -------------------------------------------------------------------------------------------------

/** Two accents that sit well together: [first] for the main glow and small text, [second] for chips, switches and icons. */
data class AccentPair(val name: String, val first: Color, val second: Color)

/** The first one is the app's own look, which has its own finely tuned palettes. */
val AccentPairs = listOf(
    AccentPair("Blue and gold", Color(0xFF5F93D0), Color(0xFFE3AC49)),
    AccentPair("Teal and coral", Color(0xFF2F8F8A), Color(0xFFE0775C)),
    AccentPair("Violet and peach", Color(0xFF7D66BE), Color(0xFFE8A07A)),
    AccentPair("Green and sand", Color(0xFF5A8F68), Color(0xFFCFA765)),
    AccentPair("Rose and blue", Color(0xFFB85880), Color(0xFF5E93CF)),
)
