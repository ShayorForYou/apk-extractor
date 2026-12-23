package com.shayor.apkextractor.ui.screens

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import com.shayor.apkextractor.data.AppDetails
import com.shayor.apkextractor.data.AppDetailsLoader
import com.shayor.apkextractor.data.AppInfo
import com.shayor.apkextractor.data.SplitMode
import com.shayor.apkextractor.ui.UiEvent
import com.shayor.apkextractor.ui.components.AppIcon
import com.shayor.apkextractor.ui.components.CellDivider
import com.shayor.apkextractor.ui.components.CloseButton
import com.shayor.apkextractor.ui.components.FormatTag
import com.shayor.apkextractor.ui.components.FrostSegmented
import com.shayor.apkextractor.ui.components.FrostText
import com.shayor.apkextractor.ui.components.IconTile
import com.shayor.apkextractor.ui.components.InsetGroup
import com.shayor.apkextractor.ui.components.IosSheet
import com.shayor.apkextractor.ui.components.LineIcons
import com.shayor.apkextractor.ui.components.PrimaryButton
import com.shayor.apkextractor.ui.components.SecondaryButton
import com.shayor.apkextractor.ui.components.SectionHeader
import com.shayor.apkextractor.ui.components.ShareButton
import com.shayor.apkextractor.ui.components.SwitchCell
import com.shayor.apkextractor.ui.components.ToastCenter
import com.shayor.apkextractor.ui.components.ToastTone
import com.shayor.apkextractor.ui.components.TonalIconButton
import com.shayor.apkextractor.ui.components.frostPanel
import com.shayor.apkextractor.ui.components.packageFormat
import com.shayor.apkextractor.ui.components.pressScale
import com.shayor.apkextractor.ui.components.rememberFileSize
import com.shayor.apkextractor.ui.components.rememberIosSheetState
import com.shayor.apkextractor.ui.components.versionLabel
import com.shayor.apkextractor.ui.theme.FrostShapes
import com.shayor.apkextractor.ui.theme.FrostType
import com.shayor.apkextractor.ui.theme.frost
import com.shayor.apkextractor.ui.theme.iosColors
import java.text.DateFormat
import java.util.Date
import kotlinx.coroutines.launch


@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Sheet(onDismiss: () -> Unit, content: @Composable () -> Unit) {
    IosSheet(onDismiss) { content() }
}

/**
 * [verticalScroll] for content inside a [Sheet], with the behaviour people expect from sheets.
 *
 * Out of the box, a downward swipe in scrolled content scrolls it to the top and then hands the
 * rest of the drag (and of the fling's velocity) to the sheet, which slides closed in the same
 * motion. Here, a swipe that starts while the content is scrolled stops at the top, and only a new
 * swipe starting from the top moves the sheet.
 */
@Composable
internal fun Modifier.sheetScroll(state: ScrollState): Modifier {
    val guard = remember(state) { SheetScrollGuard() }
    return this
        .pointerInput(guard) {
            awaitEachGesture {
                // Initial pass: seen before the scrollable reacts, without consuming anything.
                awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                guard.startedScrolled = state.value > 0
            }
        }
        .nestedScroll(guard)
        .verticalScroll(state)
}

private class SheetScrollGuard : NestedScrollConnection {
    /** Whether the current (or just-released, still flinging) gesture began away from the top. */
    var startedScrolled = false

    override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset =
        if (startedScrolled && available.y > 0f) Offset(0f, available.y) else Offset.Zero

    /**
     * Keeps a fling's leftover speed from the sheet, unless it's a downward flick that started at the
     * top (that one closes or settles the sheet, as expected). Otherwise Material hands the sheet the
     * speed left when the content hits its end: the sheet, already open, springs up past its top and
     * back, and while that spring runs it grabs the next touch, so a swipe down to scroll back up
     * dragged the whole sheet down instead.
     */
    override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity =
        if (!startedScrolled && available.y > 0f) Velocity.Zero else available
}

// -------------------------------------------------------------------------------------------------
// App details
// -------------------------------------------------------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppDetailsSheet(
    app: AppInfo,
    splitMode: SplitMode,
    autoBackup: Boolean,
    /** The format this app's auto-backups use, if it has its own (split apps). */
    backupFormat: SplitMode?,
    saveLocation: String,
    onDismiss: () -> Unit,
    onExtract: (SplitMode) -> Unit,
    onShare: (SplitMode) -> Unit,
    /** On/off, with the Save as choice to back a split app up in (null for other apps). */
    onAutoBackupChange: (Boolean, SplitMode?) -> Unit,
    onBackupFormatChange: (SplitMode) -> Unit,
    /** The setting: save an app that isn't saved yet before it is uninstalled. */
    saveBeforeUninstall: Boolean,
    /** Whether this version is already among the saved files. */
    isSaved: () -> Boolean,
    onUninstall: (saveFirst: Boolean) -> Unit,
) {
    val context = LocalContext.current
    val p = iosColors
    // Loaded when the sheet opens: too costly to read for every app in the list.
    val details by produceState<AppDetails?>(null, app.packageName, app.lastUpdateTime) {
        value = AppDetailsLoader.load(context, app)
    }
    // Split apps can be saved either way. Start from the format this app is backed up in, if it is,
    // else from the default chosen in Settings. With auto-backup on, Save as also sets its format.
    var format by rememberSaveable(app.packageName) {
        val start = backupFormat.takeIf { autoBackup } ?: splitMode
        mutableStateOf(if (start == SplitMode.BUNDLE) SplitMode.BUNDLE else SplitMode.MERGE)
    }
    val mode = if (app.isSplit) format else splitMode
    val launchIntent = remember(app.packageName, app.lastUpdateTime) {
        context.packageManager.getLaunchIntentForPackage(app.packageName)
    }
    val dateFormat = remember { DateFormat.getDateInstance(DateFormat.MEDIUM) }

    val sheetState = rememberIosSheetState()
    val scope = rememberCoroutineScope()
    val scroll = rememberScrollState()
    // Uninstall asks right here: the app stays at the top and the rest of the sheet turns into the question.
    var asking by rememberSaveable(app.packageName) { mutableStateOf(false) }
    LaunchedEffect(asking) { if (asking) scroll.animateScrollTo(0) }

    IosSheet(onDismiss, sheetState) {
        BackHandler(asking) { asking = false }
        Column(
            Modifier
                .sheetScroll(scroll)
                .padding(horizontal = 16.dp)
                .padding(bottom = 20.dp),
        ) {
            // App Store–style header: big icon, name, version, and the main action under them.
            Row(Modifier.padding(start = 4.dp, top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                AppIcon(app.packageName, app.iconKey, 64.dp)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(app.label, style = MaterialTheme.typography.titleLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text(
                        "${versionLabel(app).take(20)} · ${rememberFileSize(app.sizeBytes)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = p.secondaryLabel,
                        maxLines = 1,
                    )
                    Spacer(Modifier.height(5.dp))
                    FormatTag(
                        packageFormat(app),
                        detail = if (app.isSplit) "${app.splitSourceDirs.size + 1} parts" else null,
                    )
                }
                CloseButton(onDismiss)
            }

            AnimatedContent(
                asking,
                transitionSpec = {
                    (fadeIn(tween(200, delayMillis = 60)) togetherWith fadeOut(tween(120)))
                        .using(SizeTransform { _, _ -> spring(stiffness = 420f, visibilityThreshold = IntSize.VisibilityThreshold) })
                },
                label = "uninstall",
            ) { question ->
                if (question) {
                    UninstallQuestion(
                        title = if (app.isUpdatedSystem) "Uninstall its updates?" else "Uninstall this app?",
                        apps = listOf(app),
                        skipped = 0,
                        allSaved = remember { isSaved() },
                        saveLocation = saveLocation,
                        saveFirst = saveBeforeUninstall,
                        onCancel = { asking = false },
                        // Slide the sheet away first, so Android's prompt doesn't open over a closing sheet.
                        onUninstall = { saveFirst ->
                            scope.launch { sheetState.hide() }.invokeOnCompletion {
                                onDismiss()
                                onUninstall(saveFirst)
                            }
                        },
                        modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 26.dp, bottom = 4.dp),
                    )
                } else {
                    Column {
                    Spacer(Modifier.height(14.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PrimaryButton(
                            if (app.isSplit && format == SplitMode.BUNDLE) "Extract APKS" else "Extract APK",
                            onClick = { onExtract(mode) },
                            icon = LineIcons.Save,
                            modifier = Modifier.weight(1f),
                            height = 46.dp,
                        )
                        Spacer(Modifier.width(10.dp))
                        ShareButton(app.isSplit, onShare = { chosen -> onShare(chosen ?: mode) }, size = 46.dp)
                    }

                    // Like the action buttons on an iOS contact card.
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        QuickAction(
                            "Open",
                            LineIcons.Open,
                            onClick = { launchIntent?.let { safeStart(context, it) } },
                            enabled = launchIntent != null,
                            modifier = Modifier.weight(1f),
                        )
                        QuickAction(
                            "App info",
                            LineIcons.Info,
                            onClick = {
                                safeStart(
                                    context,
                                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", app.packageName, null)),
                                )
                            },
                            modifier = Modifier.weight(1f),
                        )
                        QuickAction("Store", LineIcons.Bag, onClick = { openStore(context, app.packageName) }, modifier = Modifier.weight(1f))
                        // Not for apps built into the system: Android can't remove those.
                        if (app.canUninstall) {
                            QuickAction("Uninstall", LineIcons.Trash, onClick = { asking = true }, tint = p.red, modifier = Modifier.weight(1f))
                        }
                    }

                    if (app.isSplit) {
                        FormatPicker(format, onSelect = {
                            format = it
                            if (autoBackup) onBackupFormatChange(it)
                        })
                    }

                    SectionHeader("Backup", top = 18.dp)
                    InsetGroup {
                        SwitchCell(
                            "Auto-backup",
                            autoBackup,
                            { on -> onAutoBackupChange(on, if (app.isSplit) format else null) },
                            icon = { IconTile(LineIcons.Refresh, p.label, size = 38.dp) },
                            // Split apps: say which format, so the link with Save as above is plain to see.
                            subtitle = when {
                                !app.isSplit -> "Each new version, to $saveLocation"
                                format == SplitMode.BUNDLE -> "Each new version as APKS, to $saveLocation"
                                else -> "Each new version as one APK, to $saveLocation"
                            },
                        )
                    }

                    SectionHeader("Information", top = 18.dp)
                    InsetGroup {
                        InfoRow("Package", app.packageName, onClick = { copyToClipboard(context, "Package name", app.packageName) }) {
                            Icon(LineIcons.Copy, contentDescription = "Copy", tint = p.tertiaryLabel, modifier = Modifier.size(15.dp))
                        }
                        CellDivider()
                        InfoRow("Version code", app.versionCode.toString())
                        CellDivider()
                        InfoRow("Android", "${androidName(app.minSdk)}+ · targets ${androidName(app.targetSdk)}")
                        CellDivider()
                        InfoRow("Installed", dateFormat.format(Date(app.firstInstallTime)))
                        CellDivider()
                        InfoRow("Updated", dateFormat.format(Date(app.lastUpdateTime)))
                        CellDivider()
                        InfoRow("Installed from", details?.let { it.installer ?: "Unknown" } ?: "…")
                        CellDivider()
                        val signatures = details?.signatures.orEmpty()
                        val signature = signatures.firstOrNull()
                        InfoRow(
                            "Signature",
                            when {
                                details == null -> "…"
                                signature == null -> "Unknown"
                                else -> "SHA-256 ${signature.take(11)}…${signature.takeLast(5)}"
                            },
                            onClick = if (signature != null) {
                                { copyToClipboard(context, "Signature", signatures.joinToString("\n")) }
                            } else {
                                null
                            },
                        ) {
                            if (signature != null) {
                                Icon(LineIcons.Copy, contentDescription = "Copy", tint = p.tertiaryLabel, modifier = Modifier.size(15.dp))
                            }
                        }
                    }
                    }
                }
            }
        }
    }
}

/** A line icon over a small label on a glass tile. */
@Composable
private fun QuickAction(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tint: Color = frost.ink,
) {
    val source = remember { MutableInteractionSource() }
    Column(
        modifier
            .pressScale(source, 0.94f)
            .frostPanel(frost, FrostShapes.Tile, 1.3f)
            .clickable(source, indication = null, enabled = enabled, role = Role.Button, onClick = onClick)
            .graphicsLayer { alpha = if (enabled) 1f else 0.4f }
            .padding(vertical = 9.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(21.dp))
        Spacer(Modifier.height(3.dp))
        FrostText(label, style = FrostType.Meta, color = tint)
    }
}

/** A row of the information table: the label on the left, the value in grey on the right. */
@Composable
private fun InfoRow(
    label: String,
    value: String,
    onClick: (() -> Unit)? = null,
    maxLines: Int = 1,
    trailing: (@Composable () -> Unit)? = null,
) {
    val base = Modifier.fillMaxWidth()
    Row(
        (if (onClick != null) base.clickable(onClick = onClick) else base).padding(horizontal = 16.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.width(16.dp))
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium,
            color = iosColors.secondaryLabel,
            textAlign = TextAlign.End,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            trailing()
        }
    }
}

// -------------------------------------------------------------------------------------------------
// Split app format: APK or APKS
// -------------------------------------------------------------------------------------------------

@Composable
private fun FormatPicker(selected: SplitMode, onSelect: (SplitMode) -> Unit) {
    val p = iosColors
    Column {
        SectionHeader("Save as")
        FrostSegmented(
            options = listOf(SplitMode.MERGE, SplitMode.BUNDLE),
            selected = selected,
            label = { if (it == SplitMode.MERGE) "Single APK" else "APKS bundle" },
            onSelect = onSelect,
        )
        Spacer(Modifier.height(8.dp))
        AnimatedContent(selected, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "formatNote") { mode ->
            if (mode == SplitMode.BUNDLE) {
                FormatNote(
                    LineIcons.Info,
                    frost.accentLine,
                    "Keeps the original parts and signature. Install it with APK Extractor from the Install tab, or by sharing the file to it.",
                )
            } else {
                FormatNote(
                    LineIcons.Warning,
                    p.caution,
                    "One file that installs anywhere. Some apps may not open once merged; if so, save as APKS instead.",
                )
            }
        }
    }
}

/** Footnote under a control, with a small leading symbol. */
@Composable
private fun FormatNote(icon: ImageVector, tint: Color, text: String) {
    Row(Modifier.padding(horizontal = 6.dp), verticalAlignment = Alignment.Top) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.padding(top = 1.dp).size(16.dp))
        Spacer(Modifier.width(8.dp))
        Text(text, style = MaterialTheme.typography.bodySmall, color = iosColors.secondaryLabel)
    }
}

// -------------------------------------------------------------------------------------------------
// Extraction result
// -------------------------------------------------------------------------------------------------

@Composable
fun ExtractResultSheet(
    result: UiEvent.Extracted,
    onDismiss: () -> Unit,
    onOpenFolder: () -> Unit,
    onShare: () -> Unit,
) {
    val p = iosColors
    val ok = result.saved.isNotEmpty()
    Sheet(onDismiss) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(top = 8.dp, bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // The badge pops in with a little overshoot, like iOS completion checkmarks.
            val shown = remember { MutableTransitionState(false).apply { targetState = true } }
            AnimatedVisibility(
                visibleState = shown,
                enter = scaleIn(spring(dampingRatio = 0.5f, stiffness = 400f), initialScale = 0.4f) + fadeIn(),
            ) {
                Box(
                    Modifier
                        .size(64.dp)
                        .clip(FrostShapes.Row)
                        .background(if (ok) frost.accent else p.red),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        if (ok) LineIcons.Check else LineIcons.Alert,
                        contentDescription = null,
                        tint = if (ok) frost.onAccent else Color.White,
                        modifier = Modifier.size(34.dp),
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            Text(
                when {
                    !ok -> if (result.failures.size == 1) "Couldn't save ${result.failures[0].first}" else "Couldn't save apps"
                    result.saved.size == 1 -> "${result.saved[0].label} saved"
                    else -> "${result.saved.size} apps saved"
                },
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                if (ok) "In ${result.location}" else result.failures.firstOrNull()?.second.orEmpty(),
                style = MaterialTheme.typography.bodyMedium,
                color = p.secondaryLabel,
                textAlign = TextAlign.Center,
            )

            if (ok) {
                Spacer(Modifier.height(18.dp))
                InsetGroup {
                    Column(Modifier.heightIn(max = 240.dp).sheetScroll(rememberScrollState())) {
                        result.saved.forEachIndexed { i, item ->
                            if (i > 0) CellDivider(62.dp)
                            Row(Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                AppIcon(item.packageName, item.iconKey, 36.dp)
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    item.file.displayName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }

            // Bundles (.apks) need a split installer — APK Extractor is one.
            if (ok && result.saved.any { it.file.displayName.endsWith(".apks", ignoreCase = true) }) {
                Spacer(Modifier.height(10.dp))
                FormatNote(
                    LineIcons.Info,
                    frost.accentLine,
                    "To install the .apks bundle, open the Install tab here, or share the file to APK Extractor.",
                )
            }

            if (ok && result.failures.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Text(
                    "${result.failures.size} couldn't be saved: " + result.failures.joinToString { it.first },
                    style = MaterialTheme.typography.bodySmall,
                    color = p.red,
                )
            }

            Spacer(Modifier.height(22.dp))
            if (ok) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PrimaryButton("Open folder", onClick = onOpenFolder, modifier = Modifier.weight(1f))
                    Spacer(Modifier.width(10.dp))
                    TonalIconButton(LineIcons.Share, "Share", onClick = onShare, size = 50.dp)
                }
            } else {
                SecondaryButton("Close", onClick = onDismiss, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

// -------------------------------------------------------------------------------------------------
// Helpers
// -------------------------------------------------------------------------------------------------

private fun safeStart(context: Context, intent: Intent) {
    try {
        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (_: ActivityNotFoundException) {
        cantOpen(context)
    } catch (_: SecurityException) {
        cantOpen(context)
    }
}

private fun cantOpen(context: Context) {
    if (!ToastCenter.show("Can't open this", ToastTone.Warning)) Toast.makeText(context, "Can't open this", Toast.LENGTH_SHORT).show()
}

private fun openStore(context: Context, pkg: String) {
    val market = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$pkg"))
    try {
        context.startActivity(market.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (_: ActivityNotFoundException) {
        safeStart(context, Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=$pkg")))
    }
}

private fun copyToClipboard(context: Context, label: String, text: String) {
    val cm = context.getSystemService(ClipboardManager::class.java) ?: return
    cm.setPrimaryClip(ClipData.newPlainText(label, text))
    // Android 13+ shows its own confirmation.
    if (Build.VERSION.SDK_INT < 33 && !ToastCenter.show("Copied", ToastTone.Success)) {
        Toast.makeText(context, "Copied", Toast.LENGTH_SHORT).show()
    }
}
