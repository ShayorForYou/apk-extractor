package com.shayor.apkextractor.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.shayor.apkextractor.data.SplitMode
import com.shayor.apkextractor.ui.theme.FrostShapes
import com.shayor.apkextractor.ui.theme.FrostType
import com.shayor.apkextractor.ui.theme.Squircle
import com.shayor.apkextractor.ui.theme.frost
import com.shayor.apkextractor.ui.theme.iosColors
import kotlin.math.ceil


// -------------------------------------------------------------------------------------------------
// Switch
// -------------------------------------------------------------------------------------------------

/**
 * A switch: the track turns to ink and the knob to the accent as it glides across on a spring. It
 * stretches while pressed. With [onCheckedChange] null it is display-only (the whole row toggles instead).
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
    val offTrack = p.fill
    val on = p.label
    val knobOn = frost.accentOnInk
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
                drawRoundRect(lerp(Color.White, knobOn, t), topLeft = Offset(x, pad), size = Size(w, d), cornerRadius = CornerRadius(d / 2))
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

/** Rows sharing one glass panel, in a sheet. */
@Composable
fun InsetGroup(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.fillMaxWidth().frostPanel(frost, FrostShapes.Row, 1.3f).clip(FrostShapes.Row), content = content)
}

/** Caption above a group. */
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
            text,
            style = FrostType.Label,
            color = iosColors.secondaryLabel,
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

/** An icon on a white tile. */
@Composable
fun IconTile(icon: ImageVector, color: Color, modifier: Modifier = Modifier, size: Dp = 34.dp) {
    val shape = remember(size) { Squircle(size * 0.35f) }
    Box(modifier.size(size).frostTile(frost, shape, lift = 8.dp), Alignment.Center) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(size * 0.54f))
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
 * A sheet: a floating panel with a grabber, lit like a page. Never taller than ~90% of the screen, so it reads as a sheet.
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
    // The sheet floats inset from the edges of the screen, with the same lights inside it as a page.
    // No live blur: it sits over a scrim in its own window, so this looks the same and costs nothing.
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
        run {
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
                    .frostBackdrop(frost, RoomLight.Sheet)
                    .frostPanel(frost, SheetShape, 0.6f)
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
private val SheetShape = Squircle(32.dp)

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

/** The small "×" that closes a sheet: a 34dp white tile. */
@Composable
fun CloseButton(onClick: () -> Unit, modifier: Modifier = Modifier, description: String = "Close") =
    TonalIconButton(LineIcons.Close, description, onClick, modifier, size = 34.dp)

// -------------------------------------------------------------------------------------------------
// Pull-down menus
// -------------------------------------------------------------------------------------------------

/** A pull-down menu: a solid, softly raised panel with an optional small title and footnote. */
@Composable
fun IosMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    footer: String? = null,
    width: Dp = 270.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val p = frost
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        shape = FrostShapes.Row,
        containerColor = iosColors.elevatedCell,
        shadowElevation = 14.dp,
        border = BorderStroke(1.dp, p.ink.copy(alpha = 0.06f)),
        modifier = modifier.width(width).padding(horizontal = 6.dp),
    ) {
        if (title != null) {
            FrostText(title, Modifier.padding(start = 14.dp, end = 14.dp, top = 4.dp, bottom = 6.dp), FrostType.Label, p.muted)
        }
        content()
        if (footer != null) {
            FrostText(footer, Modifier.padding(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 4.dp), FrostType.Meta, p.muted, maxLines = 3)
        }
    }
}

/** A row of an [IosMenu]. The current choice ([checked]) turns to ink. */
@Composable
fun IosMenuItem(
    title: String,
    onClick: () -> Unit,
    icon: ImageVector? = null,
    subtitle: String? = null,
    checked: Boolean = false,
) {
    val p = frost
    Row(
        Modifier
            .fillMaxWidth()
            .clip(FrostShapes.Tile)
            .then(if (checked) Modifier.background(p.ink) else Modifier)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { selected = checked }
            .heightIn(min = 48.dp)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            FrostText(title, color = if (checked) p.onInk else p.ink)
            if (subtitle != null) FrostText(subtitle, style = FrostType.Meta, color = if (checked) p.onInk.copy(alpha = 0.7f) else p.muted)
        }
        if (icon != null) {
            Spacer(Modifier.width(10.dp))
            Icon(icon, contentDescription = null, tint = if (checked) p.accentOnInk else p.ink, modifier = Modifier.size(20.dp))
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
            LineIcons.Share,
            description,
            onClick = { if (hasSplit) open = true else onShare(null) },
            size = size,
        )
        SplitFormatMenu(
            open,
            onDismiss = { open = false },
            title = "Share split apps as",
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
            icon = LineIcons.Box,
            subtitle = "One file that installs anywhere",
            checked = default == SplitMode.MERGE,
        )
        IosMenuItem(
            "APKS bundle",
            onClick = { onPick(SplitMode.BUNDLE) },
            icon = LineIcons.Layers,
            subtitle = "Original parts and signature",
            checked = default == SplitMode.BUNDLE,
        )
    }
}
