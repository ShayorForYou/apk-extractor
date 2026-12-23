package com.shayor.apkextractor.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.shayor.apkextractor.R

/*
 * The frosted look: soft lights behind translucent panels with a bright rim, solid tiles on top of
 * them, ink-black controls and a gold accent.
 */

/**
 * Colours by role. [glass] and [rim] are the opacities of a white sheen from top left to bottom right.
 *
 * @property accent the accent as a surface; [onAccent] goes on top of it.
 * @property accentLine the accent as a line, a ring or a switch.
 * @property accentOnInk the accent as text and icons on top of [ink].
 * @property link small coloured text on glass.
 */
@Immutable
data class FrostPalette(
    val dark: Boolean,
    val ink: Color,
    val onInk: Color,
    val muted: Color,
    val accent: Color,
    val onAccent: Color,
    val accentLine: Color,
    val accentOnInk: Color,
    val link: Color,
    val tile: Color,
    val thumb: Color,
    val chip: Color,
    val bar: Color,
    val shade: Color,
    val tileShadow: Float,
    val liftShadow: Float,
    val glass: List<Float>,
    val rim: List<Float>,
    val base: List<Color>,
    val glowCool: Color,
    val glowWarm: Color,
    val glowWhite: Color,
    val red: Color,
) {
    /** A tag in the [link] colour: the tint, and its text, brighter at night to stand out from it. */
    val tagFill = link.copy(alpha = if (dark) 0.30f else 0.13f)
    val tagText = (if (dark) lerp(link, Color.White, 0.5f) else link).readableOn(tagFill.compositeOver(base[1]), 4.8f)
}

private val Black = Color(0xFF0B0B0D)

private val DayFrost = FrostPalette(
    dark = false,
    ink = Black, onInk = Color.White, muted = Color(0xFF565C65),
    accent = Color(0xFFEDBE68), onAccent = Black, accentLine = Color(0xFFD9982A), accentOnInk = Color(0xFFEDBE68),
    link = Color(0xFF335F99),
    tile = Color.White, thumb = Color.White, chip = Color.White.copy(alpha = 0.45f), bar = Color(0x99F0F3F7),
    shade = Color(0xFF3B4A5E), tileShadow = 0.10f, liftShadow = 0.20f,
    glass = listOf(0.50f, 0.34f, 0.22f), rim = listOf(0.95f, 0.35f, 0.70f),
    base = listOf(Color(0xFFD5DEE8), Color(0xFFE6E8EB), Color(0xFFDFDDD5)),
    glowCool = Color(0xFF9DBFE6), glowWarm = Color(0xD9D3A02F), glowWhite = Color(0xE6FFFFFF),
    red = Color(0xFFB3261E),
)

/** The same room after dark: the lights stay where they are and are turned down. */
private val NightFrost = FrostPalette(
    dark = true,
    ink = Color(0xFFF1F3F6), onInk = Color(0xFF11161E), muted = Color(0xFFA9B1BD),
    accent = Color(0xFFE5B65F), onAccent = Black, accentLine = Color(0xFFC98A20), accentOnInk = Color(0xFF7A4E05),
    link = Color(0xFF93B8EA),
    tile = Color(0xFF29313C), thumb = Color.White.copy(alpha = 0.15f), chip = Color.White.copy(alpha = 0.09f), bar = Color(0xA8222934),
    shade = Color.Black, tileShadow = 0.28f, liftShadow = 0.45f,
    glass = listOf(0.115f, 0.075f, 0.05f), rim = listOf(0.26f, 0.07f, 0.15f),
    base = listOf(Color(0xFF0D131C), Color(0xFF12161D), Color(0xFF16140F)),
    glowCool = Color(0xCC274A78), glowWarm = Color(0x8C7A5310), glowWhite = Color(0x1F9FB4D0),
    red = Color(0xFFFF8F85),
)

/**
 * The palette for a theme. Without an [accent] it is the blue and gold pair. A chosen accent colours
 * everything instead, the lights and greys included, so nothing gold or blue is left behind it. With
 * a [second] colour the two share the room as blue and gold do: the first is the main light and the
 * small text, the second the warm light, the chips, the switches and the icons on ink.
 */
fun frostPalette(dark: Boolean, pureBlack: Boolean, accent: Color?, second: Color? = null): FrostPalette {
    var p = if (dark) NightFrost else DayFrost
    if (accent != null) {
        // Near-white and near-black would wash out the lights.
        val a = accent.copy(alpha = 1f).withLuminance(0.05f, 0.70f)
        val b = second?.copy(alpha = 1f)?.withLuminance(0.05f, 0.70f) ?: a
        val pair = second != null
        p = if (dark) {
            val base = listOf(lerp(NightBase, a, 0.10f), lerp(NightBase, a, 0.06f), lerp(NightBase, b, 0.08f))
            p.copy(
                accent = lerp(b, Color.White, 0.40f).readableOn(p.onAccent, 6f),
                accentLine = lerp(b, Color.White, 0.12f).readableOn(base[1], 3f),
                accentOnInk = lerp(b, Color.Black, 0.45f).readableOn(p.ink, 4.5f),
                link = lerp(a, Color.White, 0.42f).readableOn(base[1], 7f),
                tile = lerp(Color(0xFF2B2D31), a, 0.10f),
                bar = lerp(Color(0xFF24262A), a, 0.10f).copy(alpha = 0.66f),
                base = base,
                glowCool = lerp(a, Color.Black, 0.60f).copy(alpha = 0.80f),
                // Two lights are turned down a little more, so they don't turn muddy where they meet.
                glowWarm = lerp(b, Color.Black, if (pair) 0.50f else 0.45f).copy(alpha = 0.50f),
                glowWhite = lerp(a, Color.White, if (pair) 0.80f else 0.60f).copy(alpha = 0.10f),
            )
        } else {
            val base = listOf(lerp(DayBase, a, 0.12f), lerp(DayBase, a, 0.05f), lerp(DayBase, b, 0.08f))
            p.copy(
                accent = lerp(b, Color.White, 0.42f).readableOn(p.onAccent, 6f),
                accentLine = b.readableOn(base[1], 1.9f),
                accentOnInk = lerp(b, Color.White, 0.42f).readableOn(p.ink, 6f),
                link = lerp(a, Color.Black, 0.22f).readableOn(base[1], 5.5f),
                bar = lerp(Color(0xFFF4F4F5), a, 0.04f).copy(alpha = 0.60f),
                shade = lerp(a, Color(0xFF30343B), 0.70f),
                base = base,
                glowCool = lerp(a, Color.White, 0.55f),
                glowWarm = lerp(b, Color.White, if (pair) 0.38f else 0.25f).copy(alpha = 0.75f),
            )
        }
    }
    if (dark && pureBlack) {
        p = p.copy(
            tile = Color(0xFF2A2A2D),
            bar = Color(0xC7141416),
            base = List(3) { Color.Black },
            glowCool = Color.Transparent, glowWarm = Color.Transparent, glowWhite = Color.Transparent,
        )
    }
    return p
}

private val NightBase = Color(0xFF101114)
private val DayBase = Color(0xFFEAEAEC)

/** WCAG contrast between two opaque colours, from 1 to 21. */
internal fun contrast(a: Color, b: Color): Float {
    val x = a.luminance() + 0.05f
    val y = b.luminance() + 0.05f
    return maxOf(x, y) / minOf(x, y)
}

/** This colour, moved away from [background] only as far as it must be to reach [ratio]. */
private fun Color.readableOn(background: Color, ratio: Float): Color {
    val target = if (background.luminance() < 0.18f) Color.White else Color.Black
    return firstMix(target) { contrast(it, background) >= ratio }
}

private fun Color.withLuminance(min: Float, max: Float): Color = when {
    luminance() < min -> firstMix(Color.White) { it.luminance() >= min }
    luminance() > max -> firstMix(Color.Black) { it.luminance() <= max }
    else -> this
}

private inline fun Color.firstMix(target: Color, accept: (Color) -> Boolean): Color {
    for (step in 0..19) {
        val mixed = if (step == 0) this else lerp(this, target, step / 20f)
        if (accept(mixed)) return mixed
    }
    return target
}

val LocalFrost = staticCompositionLocalOf { DayFrost }

val frost: FrostPalette
    @Composable @ReadOnlyComposable get() = LocalFrost.current

@OptIn(ExperimentalTextApi::class)
private fun outfit(asked: Int, drawn: Int = asked) =
    Font(R.font.outfit, FontWeight(asked), variationSettings = FontVariation.Settings(FontVariation.weight(drawn)))

/** Bold is drawn as medium: a search match or a word in a note stands out without shouting. */
internal val Outfit = FontFamily(outfit(400), outfit(500), outfit(700, drawn = 500))

private fun type(size: Float, tracking: Float = 0f, line: Float = 1.3f) = TextStyle(
    fontFamily = Outfit,
    fontSize = size.sp,
    fontWeight = FontWeight.Normal,
    letterSpacing = tracking.em,
    lineHeight = line.em,
    lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
)

/** Outfit in one weight: size and colour carry the hierarchy. */
object FrostType {
    val Hero = type(58f, -0.035f, 1.12f)
    val Title = type(16f)
    val Body = type(15f)
    val Label = type(13f)
    val Meta = type(12f)
}

/** Rounded rectangle whose curvature eases in, like the corners of modern phones. */
class Squircle(private val radius: Dp) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val half = size.minDimension / 2
        val r = with(density) { radius.toPx() }.coerceAtMost(half)
        if (r <= 0f) return Outline.Rectangle(Rect(0f, 0f, size.width, size.height))
        val e = (r * 1.5f).coerceAtMost(half).coerceAtLeast(r) // where the straight edge ends
        // Control distance chosen so the curve passes through the same diagonal point as a circular corner.
        val c = e * ((8f * 0.29289f * r / e - 1f) / 3f)
        val w = size.width
        val h = size.height
        return Outline.Generic(
            Path().apply {
                moveTo(e, 0f)
                lineTo(w - e, 0f); cubicTo(w - c, 0f, w, c, w, e)
                lineTo(w, h - e); cubicTo(w, h - c, w - c, h, w - e, h)
                lineTo(e, h); cubicTo(c, h, 0f, h - c, 0f, h - e)
                lineTo(0f, e); cubicTo(0f, c, c, 0f, e, 0f)
                close()
            },
        )
    }

    override fun equals(other: Any?) = other is Squircle && other.radius == radius
    override fun hashCode() = radius.hashCode()
}

object FrostShapes {
    val Panel = Squircle(30.dp)
    val Bar = Squircle(24.dp)
    val Row = Squircle(20.dp)
    val Tile = Squircle(14.dp)
    val Pill = Squircle(100.dp)
    val Chip = Squircle(7.dp)
}
