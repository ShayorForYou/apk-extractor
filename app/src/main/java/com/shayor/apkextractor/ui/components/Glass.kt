package com.shayor.apkextractor.ui.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeState

/*
 * Glass: floating bars blur whatever scrolls beneath them. Each page's scrolling content is the
 * source ([frostSource]); the bars above it blur it ([frostBar]). On Android 12+ the backdrop is
 * really blurred (RenderEffect); older versions get an almost opaque tint instead.
 */

/** The app-wide backdrop that glass surfaces blur. Null in previews / isolated sheets. */
val LocalGlassState = staticCompositionLocalOf<HazeState?> { null }

/**
 * Identifies the page a glass source / effect belongs to. Glass inside a page blurs only that
 * page's content, so a swipe between tabs doesn't make every bar draw every page.
 */
val LocalGlassKey = staticCompositionLocalOf<Any?> { null }

/** Layout of the app chrome, shared by the bars and the pages that scroll beneath them. */
object Chrome {
    /** The floating tab bar, and the gap between it and the bottom edge / gesture bar. */
    val TabBarHeight = 66.dp
    val TabBarGap = 8.dp

    /** Side margin of the floating capsules. */
    val FloatingMargin = 14.dp
}

/** Distance from the bottom of the window to the top of the floating tab bar. */
@Composable
fun tabBarClearance(): Dp = with(LocalDensity.current) {
    WindowInsets.navigationBars.getBottom(this).toDp()
} + Chrome.TabBarGap + Chrome.TabBarHeight

/**
 * Content padding for a page whose bottom follows the keyboard: [bottom] is measured from the bottom
 * of the window, and the keyboard's height (less the navigation bar) is added while it is up. The
 * insets are read when the padding is used, during layout, so the page never recomposes while the
 * keyboard slides.
 */
@Composable
fun rememberKeyboardPadding(top: Dp, bottom: Dp, horizontal: Dp = 0.dp): PaddingValues {
    val ime = WindowInsets.ime
    val nav = WindowInsets.navigationBars
    val density = LocalDensity.current
    return remember(ime, nav, density, top, bottom, horizontal) {
        object : PaddingValues {
            override fun calculateLeftPadding(layoutDirection: LayoutDirection) = horizontal
            override fun calculateRightPadding(layoutDirection: LayoutDirection) = horizontal
            override fun calculateTopPadding() = top
            override fun calculateBottomPadding() = bottom + with(density) {
                (ime.getBottom(this) - nav.getBottom(this)).coerceAtLeast(0).toDp()
            }
        }
    }
}
