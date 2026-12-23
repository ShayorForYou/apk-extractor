package com.shayor.apkextractor.ui.theme

import androidx.compose.foundation.LocalIndication
import androidx.compose.material.ripple.RippleAlpha
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RippleConfiguration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import com.shayor.apkextractor.ui.components.IosHighlight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApkExtractorTheme(
    darkTheme: Boolean,
    pureBlack: Boolean = false,
    accent: Color? = null,
    accentSecond: Color? = null,
    content: @Composable () -> Unit,
) {
    val frosted = remember(darkTheme, pureBlack, accent, accentSecond) { frostPalette(darkTheme, pureBlack, accent, accentSecond) }
    val scheme = remember(frosted) { (if (darkTheme) DarkColors else LightColors).frosted(frosted) }
    val lists = remember(frosted) { iosPalette(frosted) }

    MaterialTheme(colorScheme = scheme, typography = Typography, shapes = Shapes) {
        CompositionLocalProvider(
            LocalFrost provides frosted,
            LocalIosPalette provides lists,
            // Text without a colour of its own: Material falls back to black, also in the dark.
            LocalContentColor provides frosted.ink,
            // Pressed rows light up softly (no ripples). Overscroll stays the platform's own: it is
            // drawn on the GPU and never fights the list's own flings.
            LocalIndication provides IosHighlight,
            // For the few Material components that still ripple: keep it a faint highlight.
            LocalRippleConfiguration provides RippleConfiguration(
                color = frosted.ink,
                rippleAlpha = RippleAlpha(0.06f, 0.06f, 0.04f, 0.08f),
            ),
            content = content,
        )
    }
}
