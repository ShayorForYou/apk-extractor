package com.shayor.apkextractor.ui.components

import android.text.format.DateUtils
import android.text.format.Formatter
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarVisuals
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalAccessibilityManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import com.shayor.apkextractor.data.AppIcons
import com.shayor.apkextractor.data.AppInfo
import com.shayor.apkextractor.data.ThemeMode
import com.shayor.apkextractor.ui.theme.FrostShapes
import com.shayor.apkextractor.ui.theme.FrostType
import com.shayor.apkextractor.ui.theme.Squircle
import com.shayor.apkextractor.ui.theme.frost
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


// -------------------------------------------------------------------------------------------------
// Basics
// -------------------------------------------------------------------------------------------------

@Composable
fun rememberFileSize(bytes: Long): String {
    val context = LocalContext.current
    return remember(bytes) { Formatter.formatShortFileSize(context, bytes) }
}

fun versionLabel(app: AppInfo): String = versionLabel(app.displayVersion)

fun versionLabel(version: String): String =
    if (version.startsWith("v", ignoreCase = true)) version else "v$version"

// -------------------------------------------------------------------------------------------------
// Format tags
// -------------------------------------------------------------------------------------------------

/** What a package or file is, as shown by [FormatTag]. [accent] marks the multi-file formats. */
@Immutable
data class PackageFormat(val tag: String, val description: String, val accent: Boolean)

/** An installed app: one APK, or a base APK plus split APKs. */
fun packageFormat(app: AppInfo): PackageFormat {
    val parts = app.splitSourceDirs.size + 1
    return if (app.isSplit) PackageFormat("Split", "Split APK, $parts parts", accent = true)
    else PackageFormat("APK", "Single APK", accent = false)
}

/** A saved file, by extension; null when it isn't an app package. */
fun packageFormat(fileName: String): PackageFormat? =
    when (val ext = fileName.substringAfterLast('.', "").lowercase()) {
        "apk" -> PackageFormat("APK", "APK file", accent = false)
        "apks", "xapk", "apkm" -> PackageFormat(ext.uppercase(), "${ext.uppercase()} bundle", accent = true)
        else -> null
    }

/** What kind of file it is (APK, Split, APKS…), as a word: a coloured tag for split apps and bundles, quiet for plain APKs. */
@Composable
fun FormatTag(format: PackageFormat, modifier: Modifier = Modifier, detail: String? = null) {
    val text = if (detail != null) "${format.tag} · $detail" else format.tag
    val described = modifier.semantics { contentDescription = format.description }
    if (format.accent) WordTag(text, described) else FrostText(text, described, FrostType.Meta, frost.muted)
}

fun relativeTime(time: Long): String {
    val now = System.currentTimeMillis()
    if (now - time < DateUtils.MINUTE_IN_MILLIS) return "Just now"
    return DateUtils.getRelativeTimeSpanString(time, now, DateUtils.MINUTE_IN_MILLIS).toString()
}

/** An app's icon in the app's own tile. For a saved file, pass its [backupUri]: see [AppTile]. */
@Composable
fun AppIcon(packageName: String, iconKey: String, size: Dp, modifier: Modifier = Modifier, backupUri: String? = null) =
    AppTile(packageName, iconKey, size, modifier, backupUri)

/**
 * An app's icon filling a tile of the app's own shape, whatever mask the phone gives icons. Loaded
 * asynchronously at the exact size it is drawn at. For a saved file, pass its [backupUri]: the icon
 * then still shows after the app is uninstalled.
 */
@Composable
fun AppTile(packageName: String, iconKey: String, size: Dp, modifier: Modifier = Modifier, backupUri: String? = null) {
    val context = LocalContext.current
    val px = with(LocalDensity.current) { size.roundToPx() }
    val shape = remember(size) { Squircle(size * 0.35f) }
    // Keyed, so an app that updates while its row is on screen gets its new icon.
    var bitmap by remember(iconKey, px) { mutableStateOf(AppIcons.cached(iconKey, px, fullBleed = true)) }
    // Icons already in memory (the usual case while scrolling) need no coroutine at all.
    if (bitmap == null) {
        LaunchedEffect(iconKey, px) { bitmap = AppIcons.load(context, packageName, iconKey, px, backupUri, fullBleed = true) }
    }
    Spacer(
        modifier
            .size(size)
            .frostTile(frost, shape, lift = 8.dp)
            .clip(shape)
            .drawBehind {
                bitmap?.let {
                    drawImage(it, dstSize = IntSize(this.size.width.roundToInt(), this.size.height.roundToInt()), filterQuality = FilterQuality.Low)
                }
            },
    )
}

// -------------------------------------------------------------------------------------------------
// Buttons: ink for the main action, glass for the quiet one, white tiles for icons.
// -------------------------------------------------------------------------------------------------

/** Main action: an ink capsule with an accent icon. */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    height: Dp = 50.dp,
    /** Fill; e.g. red for a destructive action. */
    color: Color = Color.Unspecified,
) {
    val p = frost
    val fill = color.takeOrElse { p.ink }
    val content = if (color.isSpecified) (if (p.dark) p.onInk else Color.White) else p.onInk
    Capsule(modifier, height, onClick, Modifier.clip(FrostShapes.Pill).background(fill)) {
        if (icon != null) Icon(icon, null, Modifier.size(19.dp), if (color.isSpecified) content else p.accentOnInk)
        FrostText(text, color = content)
    }
}

@Composable
private fun Capsule(modifier: Modifier, height: Dp, onClick: () -> Unit, surface: Modifier, content: @Composable RowScope.() -> Unit) = Row(
    modifier.height(height).tappable(null, 0.96f, onClick).then(surface).padding(horizontal = 20.dp),
    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
    verticalAlignment = Alignment.CenterVertically,
    content = content,
)

/** Quiet action (Cancel, Close): glass, the same size as [PrimaryButton]. */
@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    height: Dp = 50.dp,
) {
    val p = frost
    Capsule(modifier, height, onClick, Modifier.frostPanel(p, FrostShapes.Pill, 1.5f)) {
        if (icon != null) Icon(icon, null, Modifier.size(19.dp), p.ink)
        FrostText(text)
    }
}

/** A white tile with one icon (share, copy, open folder…). */
@Composable
fun TonalIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 38.dp,
    /** The icon's colour; ink unless given (e.g. red for a destructive action). */
    tint: Color = Color.Unspecified,
) {
    val p = frost
    val shape = remember(size) { Squircle(size * 0.37f) }
    Box(
        modifier.size(size).tappable(contentDescription, 0.88f, onClick).frostTile(p, shape, lift = 8.dp),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, null, Modifier.size(size * 0.5f), tint.takeOrElse { p.ink }) }
}

/** The small action at the end of a row ("Install"). The pill is 32dp high in a 44dp touch target. */
@Composable
fun PillButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier.height(44.dp).tappable(null, 0.92f, onClick), Alignment.Center) {
        Box(Modifier.height(32.dp).frostTile(frost, FrostShapes.Pill, lift = 8.dp).padding(horizontal = 14.dp), Alignment.Center) {
            FrostText(text, style = FrostType.Label)
        }
    }
}

// -------------------------------------------------------------------------------------------------
// Toasts
// -------------------------------------------------------------------------------------------------

/** Snackbar content for an undoable action; [durationMs] drives the draining progress line. */
class UndoVisuals(
    override val message: String,
    val durationMs: Long,
    val tone: ToastTone = ToastTone.Removed,
) : SnackbarVisuals {
    override val actionLabel: String = "Undo"
    override val withDismissAction: Boolean = false
    override val duration: SnackbarDuration = SnackbarDuration.Indefinite // timed by the caller
}

/**
 * What a toast is telling you, shown by its leading glyph. [Deleted] is for files gone from disk
 * (muted red trash); [Removed] is for entries taken off a list with nothing deleted (gray).
 */
enum class ToastTone { Info, Success, Warning, Deleted, Removed }

/** A message with a [tone], and maybe a second line and an action. */
class ToastVisuals(
    override val message: String,
    val tone: ToastTone,
    val detail: String? = null,
    override val actionLabel: String? = null,
) : SnackbarVisuals {
    override val withDismissAction: Boolean = false
    override val duration: SnackbarDuration = SnackbarDuration.Short
}

/** Shows [text] as a toast with a [tone] glyph. */
suspend fun SnackbarHostState.toast(text: String, tone: ToastTone = ToastTone.Info) =
    showSnackbar(ToastVisuals(text, tone))

/**
 * A bar in ink that stands out from the glass: an accent tile with the tone's icon, the message with
 * an optional second line, and an action. Undo is ringed by the time left. It rises in on a spring
 * and can be swiped aside; only the ring and the swipe animate after it lands.
 */
@Composable
private fun InkToast(data: SnackbarData) {
    val p = frost
    val undo = data.visuals as? UndoVisuals
    val plain = data.visuals as? ToastVisuals
    val tone = undo?.tone ?: plain?.tone ?: ToastTone.Info
    val remaining = remember(data) { Animatable(1f) }
    if (undo != null) {
        LaunchedEffect(data) { remaining.animateTo(0f, tween(undo.durationMs.toInt(), easing = LinearEasing)) }
    }
    val icon = when (tone) {
        ToastTone.Success -> Line.Check
        ToastTone.Warning -> Line.Warning
        ToastTone.Deleted, ToastTone.Removed -> Line.Trash
        ToastTone.Info -> Line.Info
    }
    val swipe = remember(data) { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val shape = FrostShapes.Row
    Row(
        Modifier
            .padding(horizontal = Chrome.FloatingMargin)
            .widthIn(max = 460.dp)
            .fillMaxWidth()
            .offset { IntOffset(swipe.value.roundToInt(), 0) }
            .graphicsLayer { alpha = 1f - (abs(swipe.value) / (size.width.coerceAtLeast(1f) * 0.8f)).coerceIn(0f, 1f) }
            .draggable(
                rememberDraggableState { delta -> scope.launch { swipe.snapTo(swipe.value + delta) } },
                Orientation.Horizontal,
                onDragStopped = { velocity ->
                    val far = abs(swipe.value) > with(density) { 96.dp.toPx() } || abs(velocity) > 1800f
                    if (far) {
                        val direction = if (swipe.value + velocity * 0.05f >= 0f) 1f else -1f
                        swipe.animateTo(direction * with(density) { 480.dp.toPx() }, tween(160))
                        data.dismiss()
                    } else {
                        swipe.animateTo(0f, spring(dampingRatio = 0.7f, stiffness = 600f))
                    }
                },
            )
            .semantics { liveRegion = LiveRegionMode.Polite }
            .dropShadow(shape, Shadow(radius = 24.dp, color = p.shade.copy(alpha = p.liftShadow), offset = DpOffset(0.dp, 8.dp)))
            .clip(shape)
            .background(p.ink)
            .heightIn(min = 58.dp)
            .padding(start = 9.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(40.dp).clip(FrostShapes.Tile).background(p.accent), contentAlignment = Alignment.Center) {
            Glyph(icon, size = 20.dp, color = p.onAccent, weight = 1.5.dp)
        }
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f)) {
            FrostText(data.visuals.message, style = FrostType.Label.copy(fontSize = 14.sp), color = p.onInk, maxLines = if (plain?.detail == null) 3 else 1)
            plain?.detail?.let { FrostText(it, style = FrostType.Meta, color = p.onInk.copy(alpha = 0.74f)) }
        }
        val action = data.visuals.actionLabel
        if (action == null) {
            Spacer(Modifier.width(12.dp))
        } else {
            Row(
                Modifier.heightIn(min = 44.dp).clip(FrostShapes.Tile).clickable(role = Role.Button, onClick = data::performAction).padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (undo != null) {
                    // Drains over the time left to undo.
                    Spacer(
                        Modifier.size(16.dp).drawBehind {
                            val stroke = 2.dp.toPx()
                            val arc = Size(size.width - stroke, size.height - stroke)
                            val topLeft = Offset(stroke / 2, stroke / 2)
                            drawArc(p.accentOnInk.copy(alpha = 0.25f), 0f, 360f, false, topLeft, arc, style = Stroke(stroke))
                            drawArc(p.accentOnInk, -90f, 360f * remaining.value, false, topLeft, arc, style = Stroke(stroke, cap = StrokeCap.Round))
                        },
                    )
                    Spacer(Modifier.width(7.dp))
                }
                FrostText(action, style = FrostType.Label.copy(fontSize = 14.sp), color = p.accentOnInk)
            }
        }
    }
}

/**
 * Where toasts are shown. The app's own host draws them over the screens; a sheet (its own window,
 * above the app) registers a layer while it's open, and the topmost layer draws them instead, so a
 * toast is never hidden behind a sheet and never shows twice.
 */
object ToastCenter {
    internal var state by mutableStateOf<SnackbarHostState?>(null)
    internal var scope: CoroutineScope? = null
    internal val layers = mutableStateListOf<Any>()

    /** True while a sheet's layer is showing the toasts instead of the app's host. */
    val coveredBySheet: Boolean get() = layers.isNotEmpty()

    /** Shows [text] from anywhere (no coroutine needed), replacing the current toast. */
    fun show(text: String, tone: ToastTone = ToastTone.Info): Boolean {
        val host = state ?: return false
        val launcher = scope ?: return false
        launcher.launch {
            host.currentSnackbarData?.dismiss()
            host.toast(text, tone)
        }
        return true
    }
}

/** Makes [state] the app's toast host for [ToastCenter.show] and sheet layers. */
@Composable
fun ProvideToasts(state: SnackbarHostState) {
    val scope = rememberCoroutineScope()
    DisposableEffect(state, scope) {
        ToastCenter.state = state
        ToastCenter.scope = scope
        onDispose {
            if (ToastCenter.state === state) {
                ToastCenter.state = null
                ToastCenter.scope = null
            }
        }
    }
}

/**
 * Called inside a sheet: while it is the top sheet, shows the toasts in a small floating layer on
 * its window, at the bottom of the screen. The layer wraps the toast, so the rest of the sheet
 * stays touchable.
 */
@Composable
fun ToastLayer() {
    val state = ToastCenter.state ?: return
    val token = remember { Any() }
    DisposableEffect(Unit) {
        ToastCenter.layers += token
        onDispose { ToastCenter.layers -= token }
    }
    if (ToastCenter.layers.lastOrNull() !== token) return
    val density = LocalDensity.current
    val bottom = WindowInsets.navigationBars.getBottom(density) + with(density) { 12.dp.roundToPx() }
    Popup(
        popupPositionProvider = remember(bottom) { BottomCenterPosition(bottom) },
        properties = PopupProperties(focusable = false, dismissOnBackPress = false, dismissOnClickOutside = false, clippingEnabled = false),
    ) {
        // The blurred backdrop belongs to the app's window, not this one: use the solid glass fill.
        CompositionLocalProvider(LocalGlassState provides null) {
            AppSnackbarHost(state, Modifier.padding(top = 16.dp))
        }
    }
}

private class BottomCenterPosition(private val bottom: Int) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ) = IntOffset((windowSize.width - popupContentSize.width) / 2, windowSize.height - popupContentSize.height - bottom)
}

/**
 * Shows the current toast centred above whatever sits below it. A replacement crossfades in place.
 * Plain toasts time out like Material's short snackbar (longer with accessibility services on);
 * undoable ones are timed by their caller.
 */
@Composable
fun AppSnackbarHost(state: SnackbarHostState, modifier: Modifier = Modifier) {
    val data = state.currentSnackbarData
    val accessibility = LocalAccessibilityManager.current
    LaunchedEffect(data) {
        if (data == null) return@LaunchedEffect
        val base = when (data.visuals.duration) {
            SnackbarDuration.Short -> 4000L
            SnackbarDuration.Long -> 10000L
            SnackbarDuration.Indefinite -> return@LaunchedEffect
        }
        delay(
            accessibility?.calculateRecommendedTimeoutMillis(
                base, containsIcons = true, containsText = true, containsControls = data.visuals.actionLabel != null,
            ) ?: base,
        )
        data.dismiss()
    }
    AnimatedContent(
        targetState = data,
        transitionSpec = {
            (
                slideInVertically(spring(dampingRatio = 0.72f, stiffness = 520f)) { it } +
                    scaleIn(spring(dampingRatio = 0.72f, stiffness = 520f), initialScale = 0.88f) +
                    fadeIn(tween(160))
                ) togetherWith (fadeOut(tween(140)) + scaleOut(tween(160), targetScale = 0.94f)) using
                SizeTransform(clip = false)
        },
        contentAlignment = Alignment.BottomCenter,
        label = "toast",
        modifier = modifier,
    ) { current ->
        if (current != null) InkToast(current) else Box(Modifier)
    }
}

// -------------------------------------------------------------------------------------------------
// Logo
// -------------------------------------------------------------------------------------------------

// -------------------------------------------------------------------------------------------------
// Theme
// -------------------------------------------------------------------------------------------------

fun ThemeMode.label(): String = when (this) {
    ThemeMode.SYSTEM -> "Automatic"
    ThemeMode.LIGHT -> "Light"
    ThemeMode.DARK -> "Dark"
}
