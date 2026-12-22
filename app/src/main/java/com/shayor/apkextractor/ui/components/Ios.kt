package com.shayor.apkextractor.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.foundation.BorderStroke
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.shayor.apkextractor.ui.theme.JakartaSans
import androidx.compose.foundation.border
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.DropdownMenu
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.selected
import com.shayor.apkextractor.data.SplitMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.SheetValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.shayor.apkextractor.ui.theme.LocalCellColor
import com.shayor.apkextractor.ui.theme.iosColors
import kotlin.math.ceil

// -------------------------------------------------------------------------------------------------
// Switch
// -------------------------------------------------------------------------------------------------

/**
 * The iOS switch: a green capsule with a white knob that glides across on a spring and stretches
 * while pressed. With [onCheckedChange] null it is display-only (the whole row toggles instead).
 */
@Composable
fun IosSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
) {
    val p = iosColors
    val haptics = LocalHapticFeedback.current
    val source = interactionSource ?: remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val progress by animateFloatAsState(
        if (checked) 1f else 0f,
        spring(dampingRatio = 0.72f, stiffness = 480f),
        label = "switch",
    )
    val stretch by animateFloatAsState(if (pressed) 1f else 0f, spring(stiffness = 900f), label = "knob")
    val offTrack = if (p.dark) Color(0x2EFFFFFF) else Color(0x241C2433)
    val on = MaterialTheme.colorScheme.primary
    Box(
        modifier
            .size(46.dp, 28.dp)
            .then(
                if (onCheckedChange != null) {
                    Modifier.toggleable(
                        value = checked,
                        interactionSource = source,
                        indication = null,
                        enabled = enabled,
                        role = Role.Switch,
                        onValueChange = {
                            haptics.performHapticFeedback(HapticFeedbackType.ToggleOn)
                            onCheckedChange(it)
                        },
                    )
                } else {
                    Modifier
                },
            )
            .graphicsLayer { alpha = if (enabled) 1f else 0.45f }
            .drawBehind {
                val t = progress
                drawRoundRect(lerp(offTrack, on, t), cornerRadius = CornerRadius(size.height / 2))
                val pad = 2.5.dp.toPx()
                val d = size.height - 2 * pad
                val w = d + 6.dp.toPx() * stretch
                val x = pad + (size.width - 2 * pad - w) * t
                drawRoundRect(
                    Color.Black.copy(alpha = 0.10f),
                    topLeft = Offset(x, pad + 1.5.dp.toPx()),
                    size = Size(w, d),
                    cornerRadius = CornerRadius(d / 2),
                )
                drawRoundRect(Color.White, topLeft = Offset(x, pad), size = Size(w, d), cornerRadius = CornerRadius(d / 2))
            },
    )
}

// -------------------------------------------------------------------------------------------------
// Activity indicator
// -------------------------------------------------------------------------------------------------

/**
 * UIActivityIndicatorView: eight spokes with a bright head chasing round. While [spinning] is false
 * the spokes appear one by one with [revealed] (0..1), as when pulling to refresh.
 */
@Composable
fun ActivityIndicator(
    modifier: Modifier = Modifier,
    size: Dp = 22.dp,
    color: Color = iosColors.secondaryLabel,
    spinning: Boolean = true,
    revealed: () -> Float = { 1f },
) {
    val head = if (spinning) {
        val transition = rememberInfiniteTransition(label = "spinner")
        val turn = transition.animateFloat(0f, 8f, infiniteRepeatable(tween(850, easing = LinearEasing)), label = "head")
        // Only eight positions per turn: redraw when the head moves on, not on every frame.
        remember(turn) { derivedStateOf { turn.value.toInt() } }
    } else {
        null
    }
    Canvas(modifier.size(size).semantics { contentDescription = "Loading" }) {
        val n = 8
        val shown = if (spinning) n else ceil(revealed().coerceIn(0f, 1f) * n).toInt()
        val r = this.size.minDimension / 2
        val stroke = r * 0.2f
        val step = head?.value ?: 0
        for (i in 0 until shown) {
            val age = ((step - i) % n + n) % n // 0 = brightest
            val a = if (head != null) 1f - age * 0.1f else 0.75f
            rotate(i * 360f / n) {
                drawLine(
                    color.copy(alpha = color.alpha * a),
                    start = Offset(center.x, center.y - r * 0.48f),
                    end = Offset(center.x, center.y - r + stroke / 2),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round,
                )
            }
        }
    }
}

// -------------------------------------------------------------------------------------------------
// Inset grouped lists
// -------------------------------------------------------------------------------------------------

val GroupRadius = 20.dp
val GroupShape = RoundedCornerShape(GroupRadius)

/** Row background: white / #1C1C1E, or one step lighter inside a sheet. */
@Composable
fun cellColor(): Color = LocalCellColor.current.takeOrElse { iosColors.cell }

/** Shape of one row of a group drawn item by item (in a lazy list): round only the outer corners. */
fun groupItemShape(first: Boolean, last: Boolean): Shape = when {
    first && last -> GroupShape
    first -> GroupTopShape
    last -> GroupBottomShape
    else -> RectangleShape // clipped as a plain rectangle, which is all but free
}

private val GroupTopShape = RoundedCornerShape(topStart = GroupRadius, topEnd = GroupRadius)
private val GroupBottomShape = RoundedCornerShape(bottomStart = GroupRadius, bottomEnd = GroupRadius)

/** An inset grouped section: rounded rows on the grouped background. */
@Composable
fun InsetGroup(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier
            .fillMaxWidth()
            .clip(GroupShape)
            .background(cellColor())
            .border(1.dp, iosColors.separator, GroupShape),
        content = content,
    )
}

/**
 * The hairline edge of a group drawn row by row (in a lazy list): the sides of every row, plus the
 * rounded top of the first and bottom of the last, so the rows read as one outlined card.
 */
fun Modifier.groupEdge(first: Boolean, last: Boolean, color: Color, radius: Dp = GroupRadius): Modifier =
    if (!first && !last) sideEdges(color) else roundedEdge(first, last, color, radius)

/** Rows in the middle of a group (nearly all of them): two thin rectangles, no path to rasterize. */
private fun Modifier.sideEdges(color: Color): Modifier = drawWithContent {
    drawContent()
    val side = Size(1.dp.toPx(), size.height)
    drawRect(color, size = side)
    drawRect(color, topLeft = Offset(size.width - side.width, 0f), size = side)
}

private fun Modifier.roundedEdge(first: Boolean, last: Boolean, color: Color, radius: Dp): Modifier =
    drawWithCache {
        val stroke = 1.dp.toPx()
        val h = stroke / 2
        val r = radius.toPx().coerceAtMost(size.height / 2)
        val k = (r - h) * 2
        val w = size.width
        val ht = size.height
        val path = Path().apply {
            if (first) moveTo(h, r) else moveTo(h, 0f)
            lineTo(h, if (last) ht - r else ht)
            if (last) {
                arcTo(Rect(h, ht - h - k, h + k, ht - h), 180f, -90f, false)
                lineTo(w - r, ht - h)
                arcTo(Rect(w - h - k, ht - h - k, w - h, ht - h), 90f, -90f, false)
            } else {
                moveTo(w - h, ht)
            }
            lineTo(w - h, if (first) r else 0f)
            if (first) {
                arcTo(Rect(w - h - k, h, w - h, h + k), 0f, -90f, false)
                lineTo(r, h)
                arcTo(Rect(h, h, h + k, h + k), 270f, -90f, false)
            }
        }
        val style = Stroke(stroke)
        onDrawWithContent {
            drawContent()
            drawPath(path, color, style = style)
        }
    }

/** Small uppercase caption above a group. */
@Composable
fun SectionHeader(
    text: String,
    modifier: Modifier = Modifier,
    top: Dp = 26.dp,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier
            .fillMaxWidth()
            .padding(start = 6.dp, end = 4.dp, top = top, bottom = 8.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        Text(
            text.uppercase(),
            style = SectionLabelStyle,
            color = iosColors.tertiaryLabel,
            modifier = Modifier.weight(1f),
        )
        trailing?.invoke()
    }
}

/** Explanatory text under a group. */
@Composable
fun SectionFooter(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        style = MaterialTheme.typography.bodySmall,
        color = iosColors.tertiaryLabel,
        modifier = modifier.padding(start = 6.dp, end = 6.dp, top = 8.dp),
    )
}

/** Section caption: small, semibold, widely tracked caps. */
val SectionLabelStyle = TextStyle(
    fontFamily = JakartaSans,
    fontSize = 10.5.sp,
    lineHeight = 14.sp,
    fontWeight = FontWeight.SemiBold,
    letterSpacing = 1.7.sp,
)

/** Hairline between rows, inset from the leading edge as on iOS. */
@Composable
fun CellDivider(start: Dp = 16.dp) {
    Box(
        Modifier
            .padding(start = start)
            .fillMaxWidth()
            .height(0.5.dp)
            .background(iosColors.separator),
    )
}

/** iOS Settings-style icon: a white glyph on a small coloured rounded square. */
@Composable
fun IconTile(icon: ImageVector, color: Color, modifier: Modifier = Modifier, size: Dp = 30.dp) {
    Box(
        modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.3f))
            .background(color.copy(alpha = if (iosColors.dark) 0.18f else 0.12f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(size * 0.58f))
    }
}

@Composable
fun Chevron(modifier: Modifier = Modifier) {
    Icon(
        Icons.AutoMirrored.Rounded.KeyboardArrowRight,
        contentDescription = null,
        tint = iosColors.tertiaryLabel,
        modifier = modifier.size(22.dp),
    )
}

/**
 * A row of an inset grouped list: optional leading icon, title (and subtitle), a value on the right
 * in secondary grey, then a chevron when it opens something.
 */
@Composable
fun Cell(
    title: String,
    modifier: Modifier = Modifier,
    icon: (@Composable () -> Unit)? = null,
    subtitle: String? = null,
    value: String? = null,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    chevron: Boolean = onClick != null,
    titleColor: Color = iosColors.label,
    trailing: (@Composable () -> Unit)? = null,
) {
    val p = iosColors
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .then(if (onClick != null) Modifier.clickable(enabled = enabled, onClick = onClick) else Modifier)
            .graphicsLayer { alpha = if (enabled) 1f else 0.45f }
            .padding(start = 16.dp, end = if (chevron) 10.dp else 16.dp, top = 9.dp, bottom = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            icon()
            Spacer(Modifier.width(14.dp))
        }
        // With a value, the title keeps its natural width and the value takes the rest (right-aligned).
        Column(if (value == null) Modifier.weight(1f) else Modifier.widthIn(max = 220.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = titleColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (subtitle != null) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = p.secondaryLabel,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (value != null) {
            Spacer(Modifier.width(12.dp))
            Text(
                value,
                style = MaterialTheme.typography.bodyLarge,
                color = p.secondaryLabel,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1f),
            )
        }
        if (trailing != null) {
            Spacer(Modifier.width(10.dp))
            trailing()
        }
        if (chevron) {
            Spacer(Modifier.width(2.dp))
            Chevron()
        }
    }
}

/** A row with an [IosSwitch]; the whole row toggles. */
@Composable
fun SwitchCell(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    icon: (@Composable () -> Unit)? = null,
    subtitle: String? = null,
) {
    val haptics = LocalHapticFeedback.current
    val source = remember { MutableInteractionSource() }
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .toggleable(
                value = checked,
                interactionSource = source,
                indication = null, // the knob reacts, the row doesn't flash
                role = Role.Switch,
                onValueChange = {
                    haptics.performHapticFeedback(HapticFeedbackType.ToggleOn)
                    onCheckedChange(it)
                },
            )
            .padding(start = 16.dp, end = 14.dp, top = 9.dp, bottom = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            icon()
            Spacer(Modifier.width(14.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = iosColors.secondaryLabel)
            }
        }
        Spacer(Modifier.width(12.dp))
        IosSwitch(checked, onCheckedChange = null, interactionSource = source)
    }
}

// -------------------------------------------------------------------------------------------------
// Sheets
// -------------------------------------------------------------------------------------------------

/**
 * State for an [IosSheet]. Material's defaults close the sheet after a 56dp pull or the faintest
 * downward flick; here the sheet has to be pulled about a third of its height, or flicked down
 * with intent, before it lets go. A shorter pull springs back.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun rememberIosSheetState(confirmValueChange: (SheetValue) -> Boolean = { true }): SheetState {
    val density = LocalDensity.current
    // The sheet's measured height (set by IosSheet), read when a drag ends.
    val sheetHeight = remember { floatArrayOf(0f) }
    val positionalThreshold = {
        maxOf(sheetHeight[0] * DismissFraction, with(density) { MinDismissDistance.toPx() })
    }
    val velocityThreshold = { with(density) { DismissVelocity.toPx() } }
    val state = rememberSaveable(
        saver = SheetState.Saver(
            skipPartiallyExpanded = true,
            positionalThreshold = positionalThreshold,
            velocityThreshold = velocityThreshold,
            confirmValueChange = confirmValueChange,
            skipHiddenState = false,
        ),
    ) {
        SheetState(
            skipPartiallyExpanded = true,
            positionalThreshold = positionalThreshold,
            velocityThreshold = velocityThreshold,
            initialValue = SheetValue.Hidden,
            confirmValueChange = confirmValueChange,
        )
    }
    DisposableEffect(state) {
        sheetHeights[state] = sheetHeight
        onDispose { sheetHeights.remove(state) }
    }
    return state
}

private const val DismissFraction = 0.35f
private val MinDismissDistance = 96.dp
private val DismissVelocity = 1100.dp // per second

/** Lets [IosSheet] report its height to the dismiss threshold of the state it was given. */
@OptIn(ExperimentalMaterial3Api::class)
private val sheetHeights = java.util.WeakHashMap<SheetState, FloatArray>()

/**
 * An iOS sheet: large rounded top corners, a grabber, the grouped background, and rows one step
 * lighter so groups stand out. Never taller than ~90% of the screen, so it reads as a sheet.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IosSheet(
    onDismiss: () -> Unit,
    sheetState: SheetState = rememberIosSheetState(),
    content: @Composable ColumnScope.() -> Unit,
) {
    val p = iosColors
    val density = LocalDensity.current
    // Size the sheet from the real window, keeping it clear of the status bar. (With targetSdk 35+
    // Configuration.screenHeightDp includes the system bars, so 90% of it plus the nav bar pushed
    // tall sheets up under the status bar.) Once a sheet overlaps the status bar, Material pads its
    // top by the overlap, which changes its height, which moves its resting position, which changes
    // the overlap again: the sheet bounced up and down while dragged.
    val windowHeight = LocalWindowInfo.current.containerSize.height
    val topInset = WindowInsets.safeDrawing.getTop(density)
    val bottomInset = WindowInsets.safeDrawing.getBottom(density)
    val maxHeight = with(density) {
        val room = windowHeight - topInset - bottomInset -
            SheetTopGap.roundToPx() - GrabberHeight.roundToPx() - SheetInset.roundToPx()
        minOf(room, (windowHeight * 0.9f).toInt()).coerceAtLeast(0).toDp()
    }
    val rim = remember(p) { Brush.verticalGradient(listOf(p.glassRimTop, p.glassRimBottom)) }
    // Liquid Glass sheet: a panel that floats inset from the edges of the screen, rounded all round
    // like the display's own corners, with light catching its rim. No live blur: the sheet sits
    // over a scrim in its own window, so a solid material looks the same and costs nothing.
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.Transparent,
        contentColor = p.label,
        tonalElevation = 0.dp,
        shape = RectangleShape,
        scrimColor = Color.Black.copy(alpha = if (p.dark) 0.5f else 0.22f),
        dragHandle = null,
        // Bottom only: the sheet never reaches the status bar, and a top inset that depends on the
        // sheet's offset is what made it bounce.
        contentWindowInsets = { WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom) },
    ) {
        CompositionLocalProvider(LocalCellColor provides p.elevatedCell) {
            Column(
                Modifier
                    .padding(horizontal = SheetInset)
                    .padding(bottom = SheetInset)
                    .fillMaxWidth()
                    .dropShadow(
                        SheetShape,
                        Shadow(radius = 30.dp, color = Color.Black, offset = DpOffset(0.dp, 10.dp), alpha = if (p.dark) 0.5f else 0.16f),
                    )
                    .clip(SheetShape)
                    .background(p.sheet)
                    .border(0.8.dp, rim, SheetShape)
                    .heightIn(max = maxHeight)
                    .onSizeChanged { sheetHeights[sheetState]?.set(0, it.height.toFloat()) },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Grabber()
                Column(Modifier.fillMaxWidth(), content = content)
            }
            // Toasts show above the sheet, not hidden behind it.
            ToastLayer()
        }
    }
}

/** Space left between the status bar and the tallest sheet, so the screen behind still shows. */
private val SheetTopGap = 24.dp
private val GrabberHeight = 15.dp

/** Gap between a floating sheet and the screen edges, and its corner radius. */
private val SheetInset = 8.dp
private val SheetShape = RoundedCornerShape(32.dp)

@Composable
private fun Grabber() {
    Box(
        Modifier
            .padding(top = 6.dp, bottom = 4.dp)
            .size(36.dp, 5.dp)
            .clip(CircleShape)
            .background(iosColors.fill),
    )
}

/** Sheet title bar: centred title and a round close button, as in iOS sheets. */
@Composable
fun SheetHeader(title: String, onClose: (() -> Unit)?, modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .height(48.dp)
            .padding(horizontal = 16.dp),
    ) {
        Text(
            title,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.align(Alignment.Center),
            maxLines = 1,
        )
        if (onClose != null) CloseButton(onClose, Modifier.align(Alignment.CenterEnd))
    }
}

/** The grey round "×" that closes iOS sheets and cards. */
@Composable
fun CloseButton(onClick: () -> Unit, modifier: Modifier = Modifier, description: String = "Close") {
    val p = iosColors
    val source = remember { MutableInteractionSource() }
    Box(
        modifier
            .size(30.dp)
            .pressScale(source, 0.88f)
            .clip(CircleShape)
            .background(p.tertiaryFill)
            .clickable(source, indication = null, role = Role.Button, onClickLabel = description, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(Icons.Rounded.Close, contentDescription = description, tint = p.secondaryLabel, modifier = Modifier.size(17.dp))
    }
}

// -------------------------------------------------------------------------------------------------
// Pull-down menus
// -------------------------------------------------------------------------------------------------

/**
 * An iOS pull-down menu: a rounded, softly raised panel with an optional small title, rows with a
 * leading checkmark column and a trailing symbol, and an optional footnote.
 */
@Composable
fun IosMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    footer: String? = null,
    width: Dp = 264.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val p = iosColors
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        // The app's card colour (one step up in dark mode, so it lifts off the list) with the
        // hairline every card has.
        shape = RoundedCornerShape(20.dp),
        containerColor = if (p.dark) p.elevatedCell else p.cell,
        shadowElevation = 14.dp,
        border = BorderStroke(1.dp, p.separator),
        modifier = modifier.width(width),
    ) {
        if (title != null) {
            Text(
                title.uppercase(),
                style = SectionLabelStyle,
                color = p.tertiaryLabel,
                modifier = Modifier.padding(start = 18.dp, end = 16.dp, top = 8.dp, bottom = 6.dp),
            )
        }
        content()
        if (footer != null) {
            Text(
                footer,
                style = MaterialTheme.typography.bodySmall,
                color = p.tertiaryLabel,
                modifier = Modifier.padding(start = 18.dp, end = 16.dp, top = 8.dp, bottom = 6.dp),
            )
        }
    }
}

/**
 * A row of an [IosMenu]. [checked] draws the leading checkmark (iOS marks the current choice that
 * way); [divider] draws the hairline above the row.
 */
@Composable
fun IosMenuItem(
    title: String,
    onClick: () -> Unit,
    icon: ImageVector? = null,
    subtitle: String? = null,
    checked: Boolean = false,
    checkColumn: Boolean = true,
    divider: Boolean = true,
    tint: Color = iosColors.label,
) {
    val p = iosColors
    val accent = MaterialTheme.colorScheme.primary
    // Icons stay quiet (muted) unless the row is the current choice or has its own colour.
    val iconTint = when {
        checked -> accent
        tint == p.label -> p.tertiaryLabel
        else -> tint
    }
    if (divider) {
        Box(
            Modifier
                .padding(start = if (checkColumn) 46.dp else 16.dp)
                .fillMaxWidth()
                .height(0.5.dp)
                .background(p.separator),
        )
    }
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { if (checkColumn) selected = checked }
            .padding(horizontal = 16.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (checkColumn) {
            Box(Modifier.width(30.dp)) {
                if (checked) Icon(Icons.Rounded.Check, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
            }
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = tint)
            if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = p.secondaryLabel)
        }
        if (icon != null) {
            Spacer(Modifier.width(10.dp))
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(19.dp))
        }
    }
}

/**
 * The share button. For split apps it opens a menu to choose how they are shared: one merged APK,
 * or the original parts as an .apks bundle. Plain APKs are shared straight away.
 */
@Composable
fun ShareButton(
    hasSplit: Boolean,
    onShare: (SplitMode?) -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    description: String = "Share",
) {
    var open by remember { mutableStateOf(false) }
    Box(modifier) {
        TonalIconButton(
            Icons.Rounded.Share,
            description,
            onClick = { if (hasSplit) open = true else onShare(null) },
            size = size,
        )
        SplitFormatMenu(
            open,
            onDismiss = { open = false },
            title = "Share Split Apps As",
            onPick = { mode ->
                open = false
                onShare(mode)
            },
        )
    }
}

/**
 * Asks how split apps should be saved: one merged APK, or the original parts as an .apks bundle.
 * Apps that are a single APK are always saved as .apk, whichever is picked. When [default] is
 * given, it is ticked (the choice from Settings).
 */
@Composable
fun SplitFormatMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    title: String,
    onPick: (SplitMode) -> Unit,
    default: SplitMode? = null,
) {
    IosMenu(
        expanded,
        onDismiss = onDismiss,
        title = title,
        footer = "Apps that aren't split are always saved as a single APK.",
    ) {
        IosMenuItem(
            "Single APK",
            onClick = { onPick(SplitMode.MERGE) },
            icon = Icons.Rounded.Android,
            subtitle = "One file that installs anywhere",
            checked = default == SplitMode.MERGE,
            checkColumn = default != null,
            divider = false,
        )
        IosMenuItem(
            "APKS Bundle",
            onClick = { onPick(SplitMode.BUNDLE) },
            icon = Icons.Rounded.Layers,
            subtitle = "Original parts and signature",
            checked = default == SplitMode.BUNDLE,
            checkColumn = default != null,
        )
    }
}
