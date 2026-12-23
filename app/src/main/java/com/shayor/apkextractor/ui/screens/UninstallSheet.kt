package com.shayor.apkextractor.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shayor.apkextractor.data.AppInfo
import com.shayor.apkextractor.ui.components.AppIcon
import com.shayor.apkextractor.ui.components.IosSheet
import com.shayor.apkextractor.ui.components.LineIcons
import com.shayor.apkextractor.ui.components.PrimaryButton
import com.shayor.apkextractor.ui.components.SecondaryButton
import com.shayor.apkextractor.ui.components.frostTile
import com.shayor.apkextractor.ui.components.rememberFileSize
import com.shayor.apkextractor.ui.components.rememberIosSheetState
import com.shayor.apkextractor.ui.theme.FrostShapes
import com.shayor.apkextractor.ui.theme.frost
import com.shayor.apkextractor.ui.theme.iosColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


/** How many app icons the header shows before it says "+3". */
private const val MAX_ICONS = 5

private const val STATUS_ICON = "status"

/**
 * Before Android's own uninstall prompt: what goes, and whether a copy is saved first (an uninstalled
 * app can't be extracted any more). That is chosen in Settings; here it is only said.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UninstallSheet(
    /** The apps that will be uninstalled; all of them can be. */
    apps: List<AppInfo>,
    /** System apps in the selection, which stay. */
    skipped: Int,
    /** Packages whose installed version is already saved. */
    saved: Set<String>,
    saveLocation: String,
    /** The setting: save what isn't saved yet. */
    saveFirst: Boolean,
    onUninstall: (saveFirst: Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    val p = iosColors
    val sheetState = rememberIosSheetState()
    val scope = rememberCoroutineScope()
    // Slide the sheet away first, so the next prompt doesn't open over a closing sheet.
    fun close(then: () -> Unit) {
        scope.launch { sheetState.hide() }.invokeOnCompletion {
            onDismiss()
            then()
        }
    }
    val single = apps.singleOrNull()
    IosSheet(onDismiss, sheetState) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(top = 14.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (single != null) {
                AppIcon(single.packageName, single.iconKey, 64.dp)
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    apps.take(MAX_ICONS).forEach { AppIcon(it.packageName, it.iconKey, 44.dp) }
                    if (apps.size > MAX_ICONS) {
                        Text("+${apps.size - MAX_ICONS}", style = MaterialTheme.typography.titleMedium, color = p.secondaryLabel)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            UninstallQuestion(
                title = when {
                    single == null -> "Uninstall ${apps.size} apps?"
                    single.isUpdatedSystem -> "Uninstall updates to ${single.label}?"
                    else -> "Uninstall ${single.label}?"
                },
                apps = apps,
                skipped = skipped,
                allSaved = apps.all { it.packageName in saved },
                saveLocation = saveLocation,
                saveFirst = saveFirst,
                onCancel = { close {} },
                onUninstall = { first -> close { onUninstall(first) } },
            )
        }
    }
}

/**
 * The uninstall question over an app's details: the sheet dims and a card rises from its lower edge.
 *
 * The sheet itself never changes size, and the card is composed and measured while nothing moves, so
 * showing it only slides a finished layer. (Growing or shrinking the sheet instead means a new layout,
 * shadow and outline for every frame.)
 */
@Composable
internal fun BoxScope.UninstallCard(
    asking: MutableState<Boolean>,
    app: AppInfo,
    isSaved: () -> Boolean,
    saveLocation: String,
    /** The setting: save the app first if this version isn't saved yet. */
    saveFirst: Boolean,
    onUninstall: (saveFirst: Boolean) -> Unit,
) {
    if (!app.canUninstall) return
    val open = asking.value
    val p = iosColors
    val f = frost
    BackHandler(open) { asking.value = false }

    val rise = remember { Animatable(if (open) 1f else 0f) }
    LaunchedEffect(open) {
        if (open) {
            rise.animateTo(1f, spring(dampingRatio = 0.86f, stiffness = 420f))
        } else {
            rise.animateTo(0f, tween(180))
        }
    }
    val shown by remember { derivedStateOf { rise.value > 0f } }
    // Built once the sheet has come to rest, unless it is asked for sooner.
    var ready by remember { mutableStateOf(open) }
    LaunchedEffect(Unit) {
        delay(CARD_BUILD_DELAY_MS)
        ready = true
    }

    if (shown || open) {
        Spacer(
            Modifier
                .matchParentSize()
                .pointerInput(Unit) { detectTapGestures { asking.value = false } }
                .graphicsLayer {
                    alpha = 0.72f * rise.value.coerceIn(0f, 1f)
                    // One colour: no need to draw it aside first to fade it.
                    compositingStrategy = CompositingStrategy.ModulateAlpha
                }
                // Over the grabber too, which sits above this box; the sheet's outline clips the rest.
                .drawBehind {
                    val above = 24.dp.toPx()
                    drawRect(f.base[1], Offset(0f, -above), Size(size.width, size.height + above))
                },
        )
    }
    if (ready || open) {
        val shape = FrostShapes.Bar
        // By day a shade under white, so the white glass of Cancel still shows on it.
        val card = if (f.dark) f.tile else lerp(Color.White, f.base[1], 0.7f)
        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .layout { measurable, constraints ->
                    val placeable = measurable.measure(constraints)
                    layout(placeable.width, placeable.height) {
                        // Not placed while closed: nothing to draw, touch or read out.
                        if (shown) {
                            placeable.placeWithLayer(0, 0) {
                                translationY = (1f - rise.value) * placeable.height
                                // Kept as one picture, shadow and all, so moving it draws nothing again.
                                compositingStrategy = CompositingStrategy.Offscreen
                            }
                        }
                    }
                }
                // The room above is for the shadow, which the picture would otherwise cut off.
                .padding(start = 8.dp, end = 8.dp, top = 40.dp, bottom = 8.dp)
                .frostTile(f, shape, card, lift = 24.dp)
                .clip(shape)
                .drawWithCache {
                    val center = Offset(size.width / 2, 44.dp.toPx())
                    val glow = Brush.radialGradient(listOf(p.red.copy(alpha = if (f.dark) 0.26f else 0.16f), p.red.copy(alpha = 0f)), center, size.width * 0.5f)
                    onDrawBehind { drawRect(glow) }
                }
                // Taps between the buttons stay on the card.
                .pointerInput(Unit) { detectTapGestures { } }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(top = 22.dp, bottom = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AppIcon(app.packageName, app.iconKey, 60.dp)
            Spacer(Modifier.height(14.dp))
            UninstallQuestion(
                title = if (app.isUpdatedSystem) "Uninstall updates to ${app.label}?" else "Uninstall ${app.label}?",
                apps = listOf(app),
                skipped = 0,
                allSaved = remember(open) { isSaved() },
                saveLocation = saveLocation,
                saveFirst = saveFirst,
                onCancel = { asking.value = false },
                onUninstall = onUninstall,
            )
        }
    }
}

/** Longer than the sheet takes to slide in. */
private const val CARD_BUILD_DELAY_MS = 450L

/**
 * What is about to happen, whether a copy is kept, and the two answers. Shared by [UninstallSheet]
 * and [UninstallCard].
 */
@Composable
internal fun UninstallQuestion(
    title: String,
    apps: List<AppInfo>,
    skipped: Int,
    allSaved: Boolean,
    saveLocation: String,
    saveFirst: Boolean,
    onCancel: () -> Unit,
    onUninstall: (saveFirst: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = iosColors
    val single = apps.singleOrNull()
    val size = rememberFileSize(apps.sumOf { it.sizeBytes })
    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            title,
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics {
                heading()
                liveRegion = LiveRegionMode.Polite
            },
        )
        Spacer(Modifier.height(6.dp))
        Text(
            buildString {
                append(
                    when {
                        single == null -> "The apps and their data will be removed"
                        single.isUpdatedSystem -> "It goes back to its factory version, and its data is removed"
                        else -> "The app and its data will be removed"
                    },
                )
                if (single?.isUpdatedSystem != true) append(" · $size")
                append(".")
                if (skipped > 0) {
                    append(if (skipped == 1) " 1 system app can't be uninstalled and stays." else " $skipped system apps can't be uninstalled and stay.")
                }
            },
            style = MaterialTheme.typography.bodyMedium,
            color = p.secondaryLabel,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(20.dp))
        val safe = allSaved || saveFirst
        // The icon is part of the text, so it stays on the first line and both stay centered when it wraps.
        Text(
            buildAnnotatedString {
                appendInlineContent(STATUS_ICON, " ")
                append(
                    when {
                        allSaved && single != null -> "This version is already saved in History"
                        allSaved -> "These versions are already saved in History"
                        saveFirst -> "A copy is saved to $saveLocation first"
                        else -> "No copy is saved first.\nYou can change that in Settings."
                    },
                )
            },
            inlineContent = mapOf(
                STATUS_ICON to InlineTextContent(Placeholder(24.sp, 18.sp, PlaceholderVerticalAlign.TextCenter)) {
                    Icon(
                        if (safe) LineIcons.Done else LineIcons.Info,
                        contentDescription = null,
                        tint = if (safe) p.good else p.caution,
                        modifier = Modifier.fillMaxHeight().aspectRatio(1f),
                    )
                },
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = p.secondaryLabel,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(22.dp))
        Row {
            SecondaryButton("Cancel", onClick = onCancel, modifier = Modifier.weight(1f))
            Spacer(Modifier.width(10.dp))
            PrimaryButton(
                "Uninstall",
                onClick = { onUninstall(saveFirst && !allSaved) },
                modifier = Modifier.weight(1f),
                color = p.red,
            )
        }
    }
}
