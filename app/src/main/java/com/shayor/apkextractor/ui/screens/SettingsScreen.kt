package com.shayor.apkextractor.ui.screens

import android.content.ActivityNotFoundException
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shayor.apkextractor.BuildConfig
import com.shayor.apkextractor.data.ApkExporter
import com.shayor.apkextractor.data.AppInfo
import com.shayor.apkextractor.data.FileNames
import com.shayor.apkextractor.data.NameFormat
import com.shayor.apkextractor.data.SplitMode
import com.shayor.apkextractor.data.ThemeMode
import com.shayor.apkextractor.ui.MainViewModel
import com.shayor.apkextractor.ui.UpdateState
import com.shayor.apkextractor.ui.UpdateViewModel
import com.shayor.apkextractor.ui.components.AccentPicker
import com.shayor.apkextractor.ui.components.ActivityIndicator
import com.shayor.apkextractor.ui.components.AppIcon
import com.shayor.apkextractor.ui.components.CellDivider
import com.shayor.apkextractor.ui.components.FrostEmpty
import com.shayor.apkextractor.ui.components.FrostFootnote
import com.shayor.apkextractor.ui.components.FrostSection
import com.shayor.apkextractor.ui.components.FrostSegmented
import com.shayor.apkextractor.ui.components.FrostText
import com.shayor.apkextractor.ui.components.Glyph
import com.shayor.apkextractor.ui.components.IconTile
import com.shayor.apkextractor.ui.components.InsetGroup
import com.shayor.apkextractor.ui.components.IosSheet
import com.shayor.apkextractor.ui.components.IosSwitch
import com.shayor.apkextractor.ui.components.Line
import com.shayor.apkextractor.ui.components.LineIcons
import com.shayor.apkextractor.ui.components.Mark
import com.shayor.apkextractor.ui.components.PageHeader
import com.shayor.apkextractor.ui.components.PanelMargin
import com.shayor.apkextractor.ui.components.RoomLight
import com.shayor.apkextractor.ui.components.SectionFooter
import com.shayor.apkextractor.ui.components.SheetHeader
import com.shayor.apkextractor.ui.components.ToastTone
import com.shayor.apkextractor.ui.components.TonalIconButton
import com.shayor.apkextractor.ui.components.fadeTop
import com.shayor.apkextractor.ui.components.frostSource
import com.shayor.apkextractor.ui.components.frostTile
import com.shayor.apkextractor.ui.components.relativeTime
import com.shayor.apkextractor.ui.components.rememberFileSize
import com.shayor.apkextractor.ui.components.toast
import com.shayor.apkextractor.ui.components.versionLabel
import com.shayor.apkextractor.ui.theme.FrostShapes
import com.shayor.apkextractor.ui.theme.FrostType
import com.shayor.apkextractor.ui.theme.frost
import com.shayor.apkextractor.ui.theme.iosColors
import kotlinx.coroutines.launch


@Composable
fun SettingsScreen(
    vm: MainViewModel,
    updateVm: UpdateViewModel,
    snackbar: SnackbarHostState,
    contentPadding: PaddingValues,
    onOpenApp: (String) -> Unit,
    onBrowseApps: () -> Unit,
) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val cacheBytes by vm.shareCacheBytes.collectAsStateWithLifecycle()
    val autoBackupApps by vm.autoBackupApps.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val scroll = rememberScrollState()
    val statusBar = with(LocalDensity.current) { WindowInsets.statusBars.getTop(this).toDp() }

    var picker by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) { vm.refreshShareCacheSize() }

    val folderPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) vm.setOutputFolder(uri)
    }

    Box(Modifier.fillMaxSize().frostSource(RoomLight.Settings).clipToBounds()) {
        Column(
            Modifier
                .fillMaxSize()
                .fadeTop(statusBar)
                .verticalScroll(scroll)
                .padding(top = statusBar + 8.dp, start = PanelMargin, end = PanelMargin, bottom = contentPadding.calculateBottomPadding()),
        ) {
            PageHeader("Settings", Line.Sliders)

            FrostSection("Appearance", top = 0.dp) {
                FrostSegmented(
                    options = listOf(ThemeMode.SYSTEM, ThemeMode.LIGHT, ThemeMode.DARK),
                    selected = settings.themeMode,
                    label = {
                        when (it) {
                            ThemeMode.SYSTEM -> "Auto"
                            ThemeMode.LIGHT -> "Light"
                            ThemeMode.DARK -> "Dark"
                        }
                    },
                    onSelect = vm::setThemeMode,
                    modifier = Modifier.padding(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 10.dp),
                )
                Row(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    SettingIcon(Line.Drop)
                    Spacer(Modifier.width(RowIconGap))
                    FrostText("Accent color")
                }
                AccentPicker(
                    first = settings.accent,
                    second = settings.accentSecond,
                    onSelect = vm::setAccent,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
                )
                SettingsToggleRow(
                    Line.Moon,
                    "Pure black",
                    "True black for OLED screens in dark mode",
                    settings.pureBlack,
                    vm::setPureBlack,
                )
            }

            FrostSection("Saving") {
                SettingsNavRow(
                    "Save to",
                    icon = Line.Folder,
                    value = settings.outputFolderName ?: ApkExporter.DEFAULT_LOCATION,
                    onClick = {
                        try {
                            folderPicker.launch(null)
                        } catch (_: ActivityNotFoundException) {
                            scope.launch { snackbar.toast("Can't pick a folder on this device", ToastTone.Warning) }
                        }
                    },
                    trailing = if (settings.outputTreeUri != null) {
                        {
                            TonalIconButton(
                                LineIcons.Undo,
                                "Use default folder",
                                onClick = vm::resetOutputFolder,
                                size = 34.dp,
                            )
                        }
                    } else {
                        null
                    },
                )
                SettingsNavRow("Split apps", icon = Line.Layers, value = settings.splitMode.label, onClick = { picker = "split" })
                SettingsNavRow("File name", icon = Line.Pencil, subtitle = exampleName(settings.nameFormat), onClick = { picker = "name" })
                SettingsNavRow(
                    "Auto-backup",
                    icon = Line.Refresh,
                    value = when (autoBackupApps.size) {
                        0 -> "Off"
                        1 -> "1 app"
                        else -> "${autoBackupApps.size} apps"
                    },
                    onClick = { picker = "autobackup" },
                )
                SettingsToggleRow(
                    Line.Save,
                    "Save before uninstalling",
                    "Keeps a copy in History",
                    settings.saveBeforeUninstall,
                    vm::setSaveBeforeUninstall,
                )
            }
            FrostFootnote(
                if (autoBackupApps.isEmpty()) {
                    "Turn on auto-backup for an app in its details, and each new version is saved when it updates."
                } else {
                    "Each new version of these apps is saved when it updates."
                },
            )

            FrostSection("Storage") {
                SettingsNavRow(
                    "Clear cache",
                    icon = Line.Trash,
                    value = if (cacheBytes > 0) rememberFileSize(cacheBytes) else "Empty",
                    titleColor = if (cacheBytes > 0) frost.ink else frost.muted,
                    chevron = false,
                    enabled = cacheBytes > 0,
                    onClick = {
                        vm.clearShareCache()
                        scope.launch { snackbar.toast("Cache cleared", ToastTone.Success) }
                    },
                )
            }
            FrostFootnote("Files prepared for sharing are kept here until you clear them.")

            FrostSection("Updates") {
                UpdateRow(updateVm)
                SettingsToggleRow(
                    Line.Refresh,
                    "Check automatically",
                    "At most once a day, when you open the app",
                    settings.autoUpdateCheck,
                    vm::setAutoUpdateCheck,
                )
            }
            FrostFootnote("Updates come from the app's page on GitHub. This is the only thing the app uses the internet for.")

            About()
        }

    }

    // After the save folder changes: offers to move the saved files there.
    MoveFilesHost(vm)

    when (picker) {
        "split" -> ChoiceSheet(
            title = "Split apps",
            options = SplitMode.entries,
            selected = settings.splitMode,
            label = { it.label },
            description = { it.description },
            onSelect = vm::setSplitMode,
            onDismiss = { picker = null },
        )

        "name" -> ChoiceSheet(
            title = "File name",
            options = NameFormat.entries,
            selected = settings.nameFormat,
            label = { exampleName(it) },
            description = { null },
            onSelect = vm::setNameFormat,
            onDismiss = { picker = null },
        )

        "autobackup" -> AutoBackupSheet(
            vm,
            onOpenApp = { pkg ->
                picker = null
                onOpenApp(pkg)
            },
            onBrowseApps = {
                picker = null
                onBrowseApps()
            },
            onDismiss = { picker = null },
        )
    }
}

/** Checks for a new version, or opens the one that was found. Its own composable: a download ticks here. */
@Composable
private fun UpdateRow(vm: UpdateViewModel) {
    val state by vm.state.collectAsStateWithLifecycle()
    val found = state as? UpdateState.Found
    SettingsNavRow(
        if (found != null) "Update available" else "Check for updates",
        icon = Line.Phone,
        value = when (val s = state) {
            is UpdateState.None -> if (s.checked) "Up to date" else "v${BuildConfig.VERSION_NAME}"
            UpdateState.Checking -> "Checking…"
            is UpdateState.Downloading -> "Downloading ${(s.progress * 100).toInt()}%"
            is UpdateState.Installing -> "Installing…"
            is UpdateState.Found -> "v${s.release.version}"
        },
        valueColor = if (found != null) frost.link else frost.muted,
        chevron = found != null,
        enabled = state !is UpdateState.Checking,
        trailing = if (state is UpdateState.Checking) {
            { ActivityIndicator(size = 16.dp) }
        } else {
            null
        },
        onClick = vm::checkNow,
    )
}

// ---- Settings pieces -------------------------------------------------------------------------------

/** What a setting is about at a glance: a line icon on a white tile. */
@Composable
private fun SettingIcon(icon: String) {
    Box(Modifier.size(RowIconSize).frostTile(frost, FrostShapes.Tile, lift = 8.dp), Alignment.Center) { Glyph(icon, size = 19.dp) }
}

private val RowIconSize = 38.dp
private val RowIconGap = 12.dp

@Composable
private fun SettingsNavRow(
    title: String,
    onClick: () -> Unit,
    icon: String,
    value: String? = null,
    subtitle: String? = null,
    titleColor: Color = frost.ink,
    valueColor: Color = frost.muted,
    chevron: Boolean = true,
    enabled: Boolean = true,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onClick)
            .heightIn(min = 58.dp)
            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SettingIcon(icon)
        Spacer(Modifier.width(RowIconGap))
        Column(if (value == null) Modifier.weight(1f) else Modifier.widthIn(max = 200.dp)) {
            FrostText(title, color = titleColor)
            if (subtitle != null) FrostText(subtitle, style = FrostType.Meta, color = frost.muted)
        }
        if (value != null) {
            Spacer(Modifier.width(12.dp))
            FrostText(value, Modifier.weight(1f), FrostType.Label, valueColor, TextAlign.End)
        }
        if (trailing != null) {
            Spacer(Modifier.width(10.dp))
            trailing()
        }
        if (chevron) {
            Spacer(Modifier.width(6.dp))
            Glyph(Line.Right, size = 16.dp, color = frost.muted)
        }
    }
}

@Composable
private fun SettingsToggleRow(icon: String, title: String, subtitle: String?, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val haptics = LocalHapticFeedback.current
    val source = remember { MutableInteractionSource() }
    Row(
        Modifier
            .fillMaxWidth()
            .toggleable(value = checked, interactionSource = source, indication = null, role = Role.Switch) {
                haptics.performHapticFeedback(HapticFeedbackType.ToggleOn)
                onCheckedChange(it)
            }
            .heightIn(min = 58.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SettingIcon(icon)
        Spacer(Modifier.width(RowIconGap))
        Column(Modifier.weight(1f)) {
            FrostText(title)
            if (subtitle != null) FrostText(subtitle, style = FrostType.Meta, color = frost.muted, maxLines = 2)
        }
        Spacer(Modifier.width(12.dp))
        IosSwitch(checked, onCheckedChange = null, interactionSource = source)
    }
}

/**
 * The apps with auto-backup on, each with its own switch. Rows stay put while the sheet is open, so
 * an app switched off by mistake can be switched straight back on. Tapping a row opens the app.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AutoBackupSheet(
    vm: MainViewModel,
    onOpenApp: (String) -> Unit,
    onBrowseApps: () -> Unit,
    onDismiss: () -> Unit,
) {
    val watched by vm.autoBackupApps.collectAsStateWithLifecycle()
    val apps by vm.appsByPackage.collectAsStateWithLifecycle()
    val history by vm.history.collectAsStateWithLifecycle()
    val formats by vm.autoBackupFormats.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    // Formats as they were on opening: an app switched off and back on here keeps its own.
    val openingFormats = remember { formats }
    // The list as it was when the sheet opened (plus any added since), sorted by name.
    var shown by remember { mutableStateOf(watched) }
    LaunchedEffect(watched) { shown = shown + watched }
    // Latest save per app; its name also stands in for apps that are no longer installed.
    val latest = remember(history) {
        history.groupBy { it.packageName }.mapValues { (_, entries) -> entries.maxBy { it.time } }
    }
    val rows = remember(shown, apps, latest) {
        shown.map { pkg -> pkg to apps[pkg] }
            .sortedBy { (pkg, app) -> (app?.label ?: latest[pkg]?.label ?: pkg).lowercase() }
    }

    IosSheet(onDismiss) {
        SheetHeader("Auto-backup", onClose = onDismiss)
        if (rows.isEmpty()) {
            FrostEmpty(Line.Refresh, "No apps yet", "Turn on auto-backup in an app's details, and each new version is saved when it updates.", "Browse apps", onBrowseApps)
        } else {
            Column(
                Modifier
                    .sheetScroll(rememberScrollState())
                    .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
            ) {
                InsetGroup {
                    rows.forEachIndexed { i, (pkg, app) ->
                        if (i > 0) CellDivider(start = 70.dp)
                        AutoBackupRow(
                            pkg = pkg,
                            app = app,
                            savedLabel = latest[pkg]?.label,
                            lastSaved = latest[pkg]?.time,
                            // Split apps only: the others are always a single APK.
                            format = if (app?.isSplit == true) formats[pkg] ?: openingFormats[pkg] ?: settings.splitMode else null,
                            on = pkg in watched,
                            onToggle = { on -> vm.setAutoBackup(pkg, on, openingFormats[pkg]) },
                            onOpen = { onOpenApp(pkg) },
                        )
                    }
                }
                SectionFooter("Each new version of these apps is saved when it updates. Saved copies are in History.")
            }
        }
    }
}

@Composable
private fun AutoBackupRow(
    pkg: String,
    app: AppInfo?,
    savedLabel: String?,
    lastSaved: Long?,
    format: SplitMode?,
    on: Boolean,
    onToggle: (Boolean) -> Unit,
    onOpen: () -> Unit,
) {
    val p = iosColors
    val label = app?.label ?: savedLabel ?: pkg
    Row(
        Modifier
            .fillMaxWidth()
            .then(if (app != null) Modifier.clickable(onClick = onOpen) else Modifier)
            .padding(start = 16.dp, end = 14.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (app != null) {
            AppIcon(app.packageName, app.iconKey, size = 40.dp)
        } else {
            IconTile(LineIcons.Box, p.secondaryLabel, size = 40.dp)
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                label,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            val formatLabel = when (format) {
                SplitMode.BUNDLE -> " · APKS"
                SplitMode.MERGE -> " · APK"
                SplitMode.BASE_ONLY -> " · Base APK"
                null -> ""
            }
            val detail = when {
                app == null -> "Not installed · Resumes if it's reinstalled"
                lastSaved != null -> "${versionLabel(app).take(18)}$formatLabel · Saved ${relativeTime(lastSaved).lowercase()}"
                else -> "${versionLabel(app).take(18)}$formatLabel"
            }
            Text(detail, style = MaterialTheme.typography.bodySmall, color = p.secondaryLabel, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Spacer(Modifier.width(10.dp))
        IosSwitch(
            on,
            onCheckedChange = onToggle,
            modifier = Modifier.semantics { contentDescription = "Auto-backup for $label" },
        )
    }
}

/** The app's mark and version, signing off the page. */
@Composable
private fun About() {
    Column(
        Modifier.fillMaxWidth().padding(top = 30.dp, bottom = 6.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Mark(44.dp)
        FrostText("APK Extractor", Modifier.padding(top = 7.dp), FrostType.Title)
        FrostText("Version ${BuildConfig.VERSION_NAME}", style = FrostType.Meta, color = frost.muted)
    }
}

private fun exampleName(format: NameFormat) =
    FileNames.build("WhatsApp", "com.whatsapp", "2.24.1", format, "apk")

/** An iOS picker sheet: a grouped list with a checkmark beside the current choice. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun <T> ChoiceSheet(
    title: String,
    options: List<T>,
    selected: T,
    label: (T) -> String,
    description: (T) -> String?,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit,
) {
    val accent = frost.accentLine
    IosSheet(onDismiss) {
        SheetHeader(title, onClose = onDismiss)
        InsetGroup(Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp)) {
            Column(Modifier.selectableGroup()) {
                options.forEachIndexed { i, option ->
                    if (i > 0) CellDivider()
                    val active = option == selected
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = active,
                                onClick = {
                                    onSelect(option)
                                    onDismiss()
                                },
                                role = Role.RadioButton,
                            )
                            .padding(horizontal = 16.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(label(option), style = MaterialTheme.typography.bodyLarge)
                            description(option)?.let {
                                Text(it, style = MaterialTheme.typography.bodySmall, color = iosColors.secondaryLabel)
                            }
                        }
                        Box(Modifier.width(32.dp), contentAlignment = Alignment.CenterEnd) {
                            if (active) Icon(LineIcons.Check, contentDescription = "Selected", tint = accent)
                        }
                    }
                }
            }
        }
    }
}
