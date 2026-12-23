package com.shayor.apkextractor.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.shayor.apkextractor.ui.theme.FrostPalette
import com.shayor.apkextractor.ui.theme.FrostShapes
import com.shayor.apkextractor.ui.theme.FrostType
import com.shayor.apkextractor.ui.theme.frost
import dev.chrisbanes.haze.ExperimentalHazeApi
import dev.chrisbanes.haze.HazeInputScale
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import kotlin.math.roundToInt


// -------------------------------------------------------------------------------------------------
// Icons
// -------------------------------------------------------------------------------------------------

/** Line icons on a 24 x 24 grid. */
object Line {
    const val Search = "M11 4.5a6.5 6.5 0 1 0 0 13a6.5 6.5 0 1 0 0-13M15.8 15.8L20 20"
    const val Close = "M7.5 7.5L16.5 16.5M16.5 7.5L7.5 16.5"
    const val Grid = "M7 4.5h1.5a2 2 0 0 1 2 2V8a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6.5a2 2 0 0 1 2-2zM15.5 4.5H17a2 2 0 0 1 2 2V8a2 2 0 0 1-2 2h-1.5a2 2 0 0 1-2-2V6.5a2 2 0 0 1 2-2zM7 13.5h1.5a2 2 0 0 1 2 2V17a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2v-1.5a2 2 0 0 1 2-2zM15.5 13.5H17a2 2 0 0 1 2 2V17a2 2 0 0 1-2 2h-1.5a2 2 0 0 1-2-2v-1.5a2 2 0 0 1 2-2z"
    const val Save = "M12 5V15M8 11.25L12 15.25L16 11.25M5 15.5V16.5A3 3 0 0 0 8 19.5H16A3 3 0 0 0 19 16.5V15.5"
    const val Share = "M12 14.5V4.5M8 8.25L12 4.25L16 8.25M5 13v3a4 4 0 0 0 4 4h6a4 4 0 0 0 4-4V13"
    const val Install = "M14 4.5H8.5a2 2 0 0 0-2 2v11a2 2 0 0 0 2 2h7a2 2 0 0 0 2-2V14M17 4V10.5M14.2 8L17 10.8L19.8 8M11 17H13"
    const val History = "M5 8.2A8 8 0 1 1 4 12M4.5 4.5V8.5H8.5M12 8V12L14.75 13.75"
    const val Sliders = "M5 8H13M17 8H19M15 6a2 2 0 1 0 0 4a2 2 0 1 0 0-4M5 16H7M11 16H19M9 14a2 2 0 1 0 0 4a2 2 0 1 0 0-4"
    const val Info = "M12 4a8 8 0 1 0 0 16a8 8 0 1 0 0-16M12 11.25V15.5M12 8.25V8.35"
    const val Down = "M7.5 10L12 14.5L16.5 10"
    const val Up = "M12 18V6.5M7 11L12 6L17 11"
    const val Check = "M5.5 12.5L10 17L18.5 7.5"
    const val Trash = "M5 7.5H19M9.5 7.5V6a1.5 1.5 0 0 1 1.5-1.5h2A1.5 1.5 0 0 1 14.5 6V7.5M7 7.5L7.7 17.7a2 2 0 0 0 2 1.8h4.6a2 2 0 0 0 2-1.8L17 7.5M10.5 11V16M13.5 11V16"
    const val Refresh = "M18.5 10a7 7 0 0 0-12.5-2.5M5.5 14a7 7 0 0 0 12.5 2.5M6 4V7.5H9.5M18 20V16.5H14.5"
    const val Warning = "M12 5L20 18.5H4ZM12 10V14M12 16.3V16.4"
    const val Right = "M10 7.5L14.5 12L10 16.5"
    const val Forward = "M5 12H18.5M13.5 7L18.5 12L13.5 17"
    const val Open = "M13 5H19V11M19 5L11.5 12.5M10 6.5H8A3 3 0 0 0 5 9.5V16A3 3 0 0 0 8 19H14.5A3 3 0 0 0 17.5 16V14"
    const val Undo = "M9 5L5 9L9 13M5 9H14.5A4.5 4.5 0 0 1 14.5 18H10"
    const val Plus = "M12 6V18M6 12H18"
    const val Box = "M12 4L18.5 7.75V16.25L12 20L5.5 16.25V7.75ZM5.5 7.75L12 11.5L18.5 7.75M12 11.5V20"
    const val Done = "M12 4a8 8 0 1 0 0 16a8 8 0 1 0 0-16M8.5 12.25L11 14.75L15.5 9.75"
    const val Alert = "M12 4a8 8 0 1 0 0 16a8 8 0 1 0 0-16M12 8V12.75M12 15.6V15.7"
    const val Copy = "M10 9H16.5A2 2 0 0 1 18.5 11V17.5A2 2 0 0 1 16.5 19.5H10A2 2 0 0 1 8 17.5V11A2 2 0 0 1 10 9ZM15.5 9V6.5A2 2 0 0 0 13.5 4.5H7.5A2 2 0 0 0 5.5 6.5V13A2 2 0 0 0 7.5 15H8"
    const val Moon = "M19 14A7.5 7.5 0 1 1 10 5A6 6 0 0 0 19 14Z"
    const val Pencil = "M5 19L6 15L15.5 5.5A1.8 1.8 0 0 1 18.5 8.5L9 18ZM13.5 7.5L16.5 10.5"
    const val File = "M13.5 4.5H8.5A2 2 0 0 0 6.5 6.5V17.5A2 2 0 0 0 8.5 19.5H15.5A2 2 0 0 0 17.5 17.5V8.5ZM13.5 4.5V8.5H17.5"
    const val Folder = "M4.5 8V16.5A2.5 2.5 0 0 0 7 19H17A2.5 2.5 0 0 0 19.5 16.5V10A2.5 2.5 0 0 0 17 7.5H12.5L10.5 5.5H7A2.5 2.5 0 0 0 4.5 8Z"
    const val Layers = "M12 4.5L19.5 8.5L12 12.5L4.5 8.5ZM5 12.25L12 16L19 12.25M5 16L12 19.75L19 16"
    const val Drop = "M12 4.5C14.5 7.5 17.5 10.5 17.5 14A5.5 5.5 0 0 1 6.5 14C6.5 10.5 9.5 7.5 12 4.5ZM12 16.5A2.5 2.5 0 0 0 14.5 14"
    const val Bag = "M6.5 8.5H17.5L18.5 17A2.3 2.3 0 0 1 16.2 19.5H7.8A2.3 2.3 0 0 1 5.5 17ZM9 11V7.5A3 3 0 0 1 15 7.5V11"
    const val Phone = "M9 4H15A2 2 0 0 1 17 6V18A2 2 0 0 1 15 20H9A2 2 0 0 1 7 18V6A2 2 0 0 1 9 4ZM12 7.5V13.5M9.75 11.25L12 13.5L14.25 11.25M11 17H13"
    const val Touch = "M12 4a8 8 0 1 0 0 16a8 8 0 1 0 0-16M12 9a3 3 0 1 0 0 6a3 3 0 1 0 0-6"
}

/** The same icons for composables that take an [ImageVector]. */
object LineIcons {
    val Close = vector(Line.Close)
    val Save = vector(Line.Save)
    val Share = vector(Line.Share)
    val Info = vector(Line.Info)
    val Check = vector(Line.Check)
    val Trash = vector(Line.Trash)
    val Refresh = vector(Line.Refresh)
    val Warning = vector(Line.Warning)
    val Right = vector(Line.Right)
    val Forward = vector(Line.Forward)
    val Open = vector(Line.Open)
    val Undo = vector(Line.Undo)
    val Plus = vector(Line.Plus)
    val Box = vector(Line.Box)
    val Done = vector(Line.Done)
    val Alert = vector(Line.Alert)
    val Copy = vector(Line.Copy)
    val File = vector(Line.File)
    val Folder = vector(Line.Folder)
    val Layers = vector(Line.Layers)
    val Bag = vector(Line.Bag)

    private fun vector(data: String) = ImageVector.Builder(defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
        .addPath(
            PathParser().parsePathString(data).toNodes(),
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.6f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        )
        .build()
}

private val parsed = HashMap<String, Path>()

/** Composition runs on the main thread, so a plain map is enough. */
private fun pathOf(data: String): Path = parsed.getOrPut(data) { PathParser().parsePathString(data).toPath() }

@Composable
fun Glyph(data: String, modifier: Modifier = Modifier, size: Dp = 18.dp, color: Color = frost.ink, weight: Dp = 1.3.dp) {
    val path = remember(data) { pathOf(data) }
    Canvas(modifier.size(size)) {
        val s = this.size.minDimension / 24f
        scale(s, Offset.Zero) {
            drawPath(path, color, style = Stroke(weight.toPx() / s, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}

// -------------------------------------------------------------------------------------------------
// Surfaces
// -------------------------------------------------------------------------------------------------

/**
 * Where the three lights stand, as fractions of the page. Every tab has its own, so going from one
 * to the next feels like walking through the same room.
 */
enum class RoomLight(internal val cool: Offset, internal val white: Offset, internal val warm: Offset) {
    Apps(Offset(0.05f, 0.34f), Offset(0.55f, 0.78f), Offset(1.05f, 0.60f)),
    Install(Offset(1.00f, 0.28f), Offset(0.40f, 0.74f), Offset(-0.05f, 0.56f)),
    History(Offset(0.00f, 0.66f), Offset(0.60f, 0.42f), Offset(1.05f, 0.18f)),
    Settings(Offset(1.00f, 0.70f), Offset(0.45f, 0.46f), Offset(-0.05f, 0.20f)),
    Sheet(Offset(0.05f, 0.10f), Offset(0.50f, 0.60f), Offset(1.05f, 0.85f)),
}

/** Marks content as the backdrop for [frostBar], and paints the lights behind it. */
@Composable
fun Modifier.frostSource(light: RoomLight): Modifier {
    val state = LocalGlassState.current
    val key = LocalGlassKey.current
    return (if (state != null) hazeSource(state, key = key) else this).frostBackdrop(frost, light)
}

/** The lights: a cool, a white and a warm one. They don't move, so they cost one draw. */
fun Modifier.frostBackdrop(p: FrostPalette, light: RoomLight): Modifier = drawWithCache {
    val base = Brush.verticalGradient(p.base)
    val reach = size.maxDimension
    fun glow(color: Color, radius: Float) = Brush.radialGradient(
        0f to color, 0.45f to color.copy(alpha = color.alpha * 0.5f), 1f to color.copy(alpha = 0f),
        center = Offset.Zero, radius = radius,
    )
    val cool = glow(p.glowCool, reach * 0.52f)
    val white = glow(p.glowWhite, reach * 0.38f)
    val warm = glow(p.glowWarm, reach * 0.36f)
    onDrawBehind {
        drawRect(base)
        light(cool, reach * 0.52f, light.cool.x, light.cool.y)
        light(white, reach * 0.38f, light.white.x, light.white.y)
        light(warm, reach * 0.36f, light.warm.x, light.warm.y)
    }
}

private fun DrawScope.light(brush: Brush, radius: Float, x: Float, y: Float) =
    translate(x * size.width, y * size.height) { drawCircle(brush, radius, Offset.Zero) }

internal fun frostFill(p: FrostPalette, end: Offset, sheen: Float = 1f) = Brush.linearGradient(
    0f to Color.White.copy(alpha = (p.glass[0] * sheen).coerceAtMost(1f)),
    0.5f to Color.White.copy(alpha = (p.glass[1] * sheen).coerceAtMost(1f)),
    1f to Color.White.copy(alpha = (p.glass[2] * sheen).coerceAtMost(1f)),
    start = Offset.Zero, end = end,
)

internal fun frostRim(p: FrostPalette, end: Offset) = Brush.linearGradient(
    0f to Color.White.copy(alpha = p.rim[0]),
    0.5f to Color.White.copy(alpha = p.rim[1]),
    1f to Color.White.copy(alpha = p.rim[2]),
    start = Offset.Zero, end = end,
)

/** A translucent panel with a bright rim that fades towards the lower right. Blurs nothing, so it is cheap in lists. */
fun Modifier.frostPanel(p: FrostPalette, shape: Shape, sheen: Float = 1f): Modifier = drawWithCache {
    val path = Path().apply { addOutline(shape.createOutline(size, layoutDirection, this@drawWithCache)) }
    val end = Offset(size.width, size.height)
    val fill = frostFill(p, end, sheen)
    val rim = frostRim(p, end)
    val stroke = Stroke(1.dp.toPx())
    onDrawBehind {
        drawPath(path, fill)
        drawPath(path, rim, style = stroke)
    }
}

/** A solid tile that sits above the glass. */
fun Modifier.frostTile(p: FrostPalette, shape: Shape, color: Color = p.tile, lift: Dp = 10.dp): Modifier = this
    .dropShadow(shape, Shadow(radius = lift, color = p.shade.copy(alpha = p.tileShadow), offset = DpOffset(0.dp, 3.dp)))
    .drawWithCache {
        val path = Path().apply { addOutline(shape.createOutline(size, layoutDirection, this@drawWithCache)) }
        onDrawBehind { drawPath(path, color) }
    }

/** The moving part of a control: a white tile by day, a lighter patch of the glass at night. */
fun Modifier.frostThumb(p: FrostPalette, shape: Shape): Modifier =
    if (p.dark) clip(shape).background(p.thumb) else frostTile(p, shape, p.thumb, lift = 8.dp)

/** A floating bar: what scrolls beneath it is blurred on Android 12+, and covered by a tint before that. */
@OptIn(ExperimentalHazeApi::class)
@Composable
fun Modifier.frostBar(shape: Shape = FrostShapes.Bar): Modifier {
    val p = frost
    val state = LocalGlassState.current
    val key = LocalGlassKey.current
    val style = remember(p) {
        HazeStyle(
            backgroundColor = p.base[1],
            tints = listOf(HazeTint(p.bar)),
            blurRadius = 24.dp,
            noiseFactor = 0f,
            fallbackTint = HazeTint(p.bar.copy(alpha = 0.96f)),
        )
    }
    return this
        .dropShadow(shape, Shadow(radius = 24.dp, color = p.shade.copy(alpha = p.liftShadow), offset = DpOffset(0.dp, 8.dp)))
        .clip(shape)
        .then(
            if (state != null) {
                Modifier.hazeEffect(state, style) {
                    inputScale = HazeInputScale.Fixed(0.34f)
                    if (key != null) canDrawArea = { it.key == key }
                }
            } else {
                Modifier.background(p.bar.copy(alpha = 1f))
            },
        )
        .drawWithCache {
            val path = Path().apply { addOutline(shape.createOutline(size, layoutDirection, this@drawWithCache)) }
            val rim = frostRim(p, Offset(size.width, size.height))
            val stroke = Stroke(2.dp.toPx()) // half of it is clipped away
            onDrawWithContent {
                drawContent()
                drawPath(path, rim, style = stroke)
            }
        }
}

/**
 * Blurs the page away towards the bottom edge, so rows melt before they reach the floating bar
 * instead of showing beside and below it. Place it over the page's glass source. It follows the bar
 * up when the keyboard opens.
 */
@OptIn(ExperimentalHazeApi::class)
@Composable
fun BoxScope.BottomFrost() {
    val p = frost
    val state = LocalGlassState.current ?: return
    val key = LocalGlassKey.current
    val solid = tabBarClearance() + 4.dp
    val height = solid + 60.dp
    val style = remember(p) {
        val tint = p.base.last()
        HazeStyle(
            backgroundColor = tint,
            tints = listOf(HazeTint(tint.copy(alpha = 0.62f))),
            blurRadius = 24.dp,
            noiseFactor = 0f,
            fallbackTint = HazeTint(tint.copy(alpha = 0.94f)),
        )
    }
    // Eased, so there is no visible line where the blur begins.
    val fade = remember(height, solid) {
        val end = 1f - solid / height
        Brush.verticalGradient(
            0f to Color.Transparent, end * 0.3f to Color.Black.copy(alpha = 0.16f),
            end * 0.65f to Color.Black.copy(alpha = 0.68f), end to Color.Black, 1f to Color.Black,
        )
    }
    Box(
        Modifier
            .align(Alignment.BottomCenter)
            .windowInsetsPadding(WindowInsets.ime.exclude(WindowInsets.navigationBars))
            .fillMaxWidth()
            .height(height)
            .hazeEffect(state, style) {
                inputScale = HazeInputScale.Fixed(0.34f)
                mask = fade
                if (key != null) canDrawArea = { it.key == key }
            },
    )
}

/** Dissolves content under the status bar instead of cutting it off. */
fun Modifier.fadeTop(height: Dp): Modifier = this
    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
    .drawWithContent {
        drawContent()
        val h = height.toPx()
        if (h > 0f) {
            drawRect(
                Brush.verticalGradient(0f to Color.Transparent, 0.35f to Color.Transparent, 1f to Color.Black, startY = 0f, endY = h),
                size = Size(size.width, h),
                blendMode = BlendMode.DstIn,
            )
        }
    }

// -------------------------------------------------------------------------------------------------
// Controls
// -------------------------------------------------------------------------------------------------

@Composable
fun FrostText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = FrostType.Body,
    color: Color = frost.ink,
    align: TextAlign? = null,
    maxLines: Int = 1,
) = Text(text, modifier, color, style = style, textAlign = align, maxLines = maxLines, overflow = TextOverflow.Ellipsis)

/** Press feedback of the frosted controls: they sink a little and spring back. */
@Composable
internal fun Modifier.tappable(label: String?, depth: Float = 0.94f, onClick: () -> Unit): Modifier {
    val source = remember { MutableInteractionSource() }
    return pressScale(source, depth)
        .clickable(source, indication = null, role = Role.Button, onClick = onClick)
        .then(if (label != null) Modifier.semantics { contentDescription = label } else Modifier)
}

/** A 44dp glass button with one icon. */
@Composable
fun FrostIconButton(icon: String, label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier.size(44.dp).tappable(label, 0.9f, onClick).frostPanel(frost, FrostShapes.Tile, 1.2f),
        Alignment.Center,
    ) { Glyph(icon, size = 20.dp) }
}

/** An icon with a 44dp touch target and nothing behind it, for bars. */
@Composable
fun BareIconButton(icon: String, label: String, onClick: () -> Unit, modifier: Modifier = Modifier, tint: Color = frost.ink) {
    Box(modifier.size(44.dp).tappable(label, 0.86f, onClick), Alignment.Center) { Glyph(icon, size = 20.dp, color = tint) }
}

/** The main action: ink with an accent icon. */
@Composable
fun InkButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, icon: String? = null, height: Dp = 48.dp) {
    val p = frost
    Row(
        modifier
            .height(height)
            .tappable(null, onClick = onClick)
            .drawWithCache {
                val path = Path().apply { addOutline(FrostShapes.Pill.createOutline(size, layoutDirection, this@drawWithCache)) }
                onDrawBehind { drawPath(path, p.ink) }
            }
            .padding(horizontal = 20.dp),
        Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        Alignment.CenterVertically,
    ) {
        if (icon != null) Glyph(icon, size = 18.dp, color = p.accentOnInk, weight = 1.5.dp)
        FrostText(text, color = p.onInk)
    }
}

/** A small white pill. The visible part is 30dp high; the touch target is 44dp when it can be tapped. */
@Composable
fun FrostPill(modifier: Modifier = Modifier, label: String? = null, onClick: (() -> Unit)? = null, content: @Composable RowScope.() -> Unit) {
    val p = frost
    Box(
        modifier.then(if (onClick != null) Modifier.height(44.dp).tappable(label, onClick = onClick) else Modifier),
        Alignment.Center,
    ) {
        Row(
            Modifier.heightIn(min = 30.dp).frostTile(p, FrostShapes.Pill).padding(horizontal = 16.dp, vertical = 5.dp),
            Arrangement.spacedBy(5.dp), Alignment.CenterVertically, content = content,
        )
    }
}

/** A small accent label. */
@Composable
fun AccentChip(text: String, modifier: Modifier = Modifier) {
    val p = frost
    Box(
        modifier
            .drawWithCache {
                val path = Path().apply { addOutline(FrostShapes.Chip.createOutline(size, layoutDirection, this@drawWithCache)) }
                onDrawBehind { drawPath(path, p.accent) }
            }
            .heightIn(min = 26.dp)
            .padding(horizontal = 10.dp, vertical = 3.dp),
        Alignment.Center,
    ) { FrostText(text, style = FrostType.Label, color = p.onAccent) }
}

/** A word worth noticing among grey ones, such as "Split": coloured, on a tint of the same colour. */
@Composable
fun WordTag(text: String, modifier: Modifier = Modifier) {
    val p = frost
    FrostText(
        text,
        modifier
            .drawBehind { drawRoundRect(p.tagFill, cornerRadius = CornerRadius(6.dp.toPx())) }
            .padding(horizontal = 6.dp, vertical = 1.dp),
        FrostType.Meta,
        p.tagText,
    )
}

/** A filter with how many it finds; the chosen one turns to ink. The chip is 34dp high in a 44dp touch target. */
@Composable
fun FrostChip(text: String, count: Int, selected: Boolean, onClick: () -> Unit) {
    val p = frost
    val fill by animateColorAsState(if (selected) p.ink else p.chip, tween(220), label = "fill")
    val ink by animateColorAsState(if (selected) p.onInk else p.ink, tween(220), label = "ink")
    val sub by animateColorAsState(if (selected) p.accentOnInk else p.muted, tween(220), label = "sub")
    val source = remember { MutableInteractionSource() }
    Box(
        Modifier
            .height(44.dp)
            .pressScale(source, 0.94f)
            .selectable(selected, interactionSource = source, indication = null, role = Role.RadioButton, onClick = onClick),
        Alignment.Center,
    ) {
        Row(
            Modifier.height(34.dp).clip(FrostShapes.Pill).background(fill).padding(horizontal = 14.dp),
            Arrangement.spacedBy(6.dp), Alignment.CenterVertically,
        ) {
            FrostText(text, style = FrostType.Label, color = ink)
            FrostText("$count", style = FrostType.Meta, color = sub)
        }
    }
}

/** A glass track with a white thumb that glides to the chosen option. */
@Composable
fun <T> FrostSegmented(options: List<T>, selected: T, label: (T) -> String, onSelect: (T) -> Unit, modifier: Modifier = Modifier) {
    val p = frost
    BoxWithConstraints(modifier.fillMaxWidth().height(46.dp).frostPanel(p, FrostShapes.Pill, 1.1f).padding(4.dp)) {
        val cell = maxWidth / options.size
        val position = animateFloatAsState(options.indexOf(selected).toFloat(), spring(0.8f, 420f), label = "thumb")
        Box(
            Modifier
                .offset { IntOffset((position.value * cell.toPx()).roundToInt(), 0) }
                .width(cell)
                .fillMaxHeight()
                .frostThumb(p, FrostShapes.Pill),
        )
        Row(Modifier.fillMaxSize().selectableGroup()) {
            options.forEach { option ->
                val on = option == selected
                val ink by animateColorAsState(if (on) p.ink else p.muted, label = "ink")
                Box(
                    Modifier.weight(1f).fillMaxHeight()
                        .selectable(on, interactionSource = null, indication = null, role = Role.Tab, onClick = { onSelect(option) }),
                    Alignment.Center,
                ) { FrostText(label(option), style = FrostType.Label, color = ink) }
            }
        }
    }
}

/** A title, a line of help and maybe a button, where a list has nothing to show. */
@Composable
fun FrostEmpty(icon: String, title: String, message: String, action: String? = null, onAction: () -> Unit = {}) {
    val p = frost
    Column(Modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 40.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Glyph(icon, size = 30.dp, color = p.muted)
        Spacer(Modifier.height(12.dp))
        FrostText(title, style = FrostType.Title, align = TextAlign.Center, maxLines = 2)
        Spacer(Modifier.height(4.dp))
        FrostText(message, style = FrostType.Label, color = p.muted, align = TextAlign.Center, maxLines = 3)
        if (action != null) {
            Spacer(Modifier.height(18.dp))
            InkButton(action, onAction, height = 44.dp)
        }
    }
}
