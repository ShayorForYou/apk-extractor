package com.shayor.apkextractor.ui.screens

import android.text.format.DateUtils
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shayor.apkextractor.data.ApkExporter
import com.shayor.apkextractor.data.HistoryEntry
import com.shayor.apkextractor.ui.MainViewModel
import com.shayor.apkextractor.ui.components.AccentChip
import com.shayor.apkextractor.ui.components.AppIcon
import com.shayor.apkextractor.ui.components.BareIconButton
import com.shayor.apkextractor.ui.components.FormatTag
import com.shayor.apkextractor.ui.components.FrostEmpty
import com.shayor.apkextractor.ui.components.FrostIconButton
import com.shayor.apkextractor.ui.components.FrostPill
import com.shayor.apkextractor.ui.components.FrostText
import com.shayor.apkextractor.ui.components.Glyph
import com.shayor.apkextractor.ui.components.InkButton
import com.shayor.apkextractor.ui.components.Line
import com.shayor.apkextractor.ui.components.Mark
import com.shayor.apkextractor.ui.components.PackageFormat
import com.shayor.apkextractor.ui.components.PageHeader
import com.shayor.apkextractor.ui.components.PanelHead
import com.shayor.apkextractor.ui.components.PanelHeadPill
import com.shayor.apkextractor.ui.components.PanelMargin
import com.shayor.apkextractor.ui.components.PanelPadding
import com.shayor.apkextractor.ui.components.PanelTail
import com.shayor.apkextractor.ui.components.PillButton
import com.shayor.apkextractor.ui.components.PillHalf
import com.shayor.apkextractor.ui.components.PillTitle
import com.shayor.apkextractor.ui.components.RoomLight
import com.shayor.apkextractor.ui.components.RowGap
import com.shayor.apkextractor.ui.components.fadeTop
import com.shayor.apkextractor.ui.components.frostPanel
import com.shayor.apkextractor.ui.components.frostSections
import com.shayor.apkextractor.ui.components.frostSource
import com.shayor.apkextractor.ui.components.frostTile
import com.shayor.apkextractor.ui.components.packageFormat
import com.shayor.apkextractor.ui.components.relativeTime
import com.shayor.apkextractor.ui.components.rememberFileSize
import com.shayor.apkextractor.ui.components.rememberKeyboardPadding
import com.shayor.apkextractor.ui.components.rowPlace
import com.shayor.apkextractor.ui.components.versionLabel
import com.shayor.apkextractor.ui.theme.FrostShapes
import com.shayor.apkextractor.ui.theme.FrostType
import com.shayor.apkextractor.ui.theme.frost
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs
import kotlinx.coroutines.launch


/** How far older versions sit in from their app's row. */
private val VersionInset = 28.dp

/** One item of the list. Each day is a panel: its name, then its apps, each with any older versions. */
private sealed interface HistoryItem {
    val key: String

    class Head(val title: String) : HistoryItem {
        override val key = "head:$title"
    }

    class Latest(val entry: HistoryEntry) : HistoryItem {
        // Keyed by the entry, not the app: rows remember their swipe state per key, and a per-app
        // key would hand a just-swiped-away state to the next version (or to an undo).
        override val key = "app:${entry.id}"
    }

    class Toggle(val pkg: String, val count: Int, val open: Boolean) : HistoryItem {
        override val key = "toggle:$pkg"
    }

    class Version(val entry: HistoryEntry) : HistoryItem {
        override val key = "v:${entry.id}"
    }

    class Tail(day: String) : HistoryItem {
        override val key = "tail:$day"
    }
}

/** "Today", "Yesterday", the weekday within a week, then the month: the shelf a file is on. */
private fun shelfOf(time: Long, now: Long = System.currentTimeMillis(), zone: TimeZone = TimeZone.getDefault()): String {
    fun day(t: Long) = Math.floorDiv(t + zone.getOffset(t), DateUtils.DAY_IN_MILLIS)
    val ago = day(now) - day(time)
    fun format(pattern: String) = SimpleDateFormat(pattern, Locale.getDefault()).format(Date(time))
    return when {
        ago <= 0 -> "Today"
        ago == 1L -> "Yesterday"
        ago < 7 -> format("EEEE")
        else -> {
            val year = SimpleDateFormat("yyyy", Locale.getDefault())
            format(if (year.format(Date(time)) == year.format(Date(now))) "LLLL" else "LLLL yyyy")
        }
    }
}

/**
 * Saved files, by the day each app was last saved. Apps saved more than once — by hand or by
 * auto-backup — list their older versions under the newest, each of which can be installed again.
 */
@Composable
fun HistoryScreen(
    vm: MainViewModel,
    /** The search text, typed in the dock beside the tab bar. */
    query: String,
    onQueryChange: (String) -> Unit,
    contentPadding: PaddingValues,
    onBrowseApps: () -> Unit,
    onInstall: (HistoryEntry) -> Unit,
) {
    val entries by vm.history.collectAsStateWithLifecycle()
    // A search keeps the files whose app, package, version or file name match.
    val term = query.trim()
    val searching = term.isNotEmpty()
    val shown = remember(entries, term) {
        if (term.isEmpty()) entries
        else entries.filter { e ->
            e.label.contains(term, ignoreCase = true) ||
                e.packageName.contains(term, ignoreCase = true) ||
                e.versionName.contains(term, ignoreCase = true) ||
                e.fileName.contains(term, ignoreCase = true)
        }
    }
    // Entries are newest first, and groupBy keeps first-seen order, so groups are too.
    val groups = remember(shown) { shown.groupBy { it.packageName }.values.toList() }
    var expanded by rememberSaveable { mutableStateOf(listOf<String>()) }
    val listState = rememberLazyListState()
    var confirmClear by rememberSaveable { mutableStateOf(false) }
    val missingIds by vm.missingIds.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    // Install only after the file is confirmed to be there (it may have gone since the last check).
    fun install(entry: HistoryEntry) {
        scope.launch { if (vm.ensureReadable(entry)) onInstall(entry) }
    }

    val items = remember(groups, expanded, searching, shown.size) {
        buildList {
            val shelves = if (searching) {
                mapOf((if (shown.size == 1) "1 result" else "${shown.size} results") to groups)
            } else {
                groups.groupBy { shelfOf(it.first().time) }
            }
            for ((title, apps) in shelves) {
                if (apps.isEmpty()) continue
                add(HistoryItem.Head(title))
                for (group in apps) {
                    val pkg = group.first().packageName
                    // While searching, every match is in view.
                    val open = searching || pkg in expanded
                    add(HistoryItem.Latest(group.first()))
                    if (group.size > 1) {
                        add(HistoryItem.Toggle(pkg, group.size - 1, open))
                        if (open) group.drop(1).forEach { add(HistoryItem.Version(it)) }
                    }
                }
                add(HistoryItem.Tail(title))
            }
        }
    }

    val p = frost
    val statusBar = with(LocalDensity.current) { WindowInsets.statusBars.getTop(this).toDp() }
    // The list ends above the keyboard while the search field is up.
    val listPadding = rememberKeyboardPadding(top = statusBar + 8.dp, bottom = contentPadding.calculateBottomPadding(), horizontal = PanelMargin)
    val titleHighlight = p.accentLine.copy(alpha = 0.35f)
    val settings by vm.settings.collectAsStateWithLifecycle()

    Box(Modifier.fillMaxSize().frostSource(RoomLight.History).clipToBounds()) {
        LazyColumn(
            state = listState,
            contentPadding = listPadding,
            modifier = Modifier.fillMaxSize().fadeTop(statusBar).frostSections(p, listState, firstHead = 1),
        ) {
            item(key = "top", contentType = "top") {
                Column {
                    if (!searching) {
                        PageHeader("History", Line.History) {
                            if (entries.isNotEmpty()) FrostIconButton(Line.Trash, "Clear history", onClick = { confirmClear = true })
                        }
                        if (entries.isNotEmpty()) {
                            Shelf(
                                entries = entries,
                                location = entries.first().location,
                                // Every file is saved to one folder: the newest file's is where new ones go too.
                                onOpenFolder = { vm.openFolder(entries.first().treeUri) },
                            )
                            val gone = entries.count { it.id in missingIds }
                            if (gone > 0) MissingBanner(gone, onRemove = vm::removeMissing)
                            Spacer(Modifier.height(6.dp))
                        }
                    } else if (shown.isEmpty()) {
                        FrostEmpty(Line.Search, "No results", "No saved file matches “$term”", "Clear search") { onQueryChange("") }
                    }
                }
            }
            items(
                items,
                key = { it.key },
                contentType = {
                    when (it) {
                        is HistoryItem.Head -> PanelHead
                        is HistoryItem.Tail -> PanelTail
                        else -> it::class
                    }
                },
            ) { item ->
                when (item) {
                    is HistoryItem.Head -> PanelHeadPill { FrostPill { PillTitle(item.title) } }

                    is HistoryItem.Latest -> SwipeToRemove(
                        onRemove = { vm.deleteSaved(item.entry) },
                        modifier = Modifier.animateItem().rowPlace(),
                    ) {
                        HistoryRow(
                            entry = item.entry,
                            title = remember(item.entry.label, term, titleHighlight) { highlight(item.entry.label, term, titleHighlight) },
                            missing = item.entry.id in missingIds,
                            onInstall = { install(item.entry) },
                            onShare = { vm.shareHistory(item.entry) },
                        )
                    }

                    is HistoryItem.Toggle -> VersionsToggle(
                        count = item.count,
                        open = item.open,
                        onClick = { expanded = if (item.open) expanded - item.pkg else expanded + item.pkg },
                        modifier = Modifier.animateItem(),
                    )

                    is HistoryItem.Version -> SwipeToRemove(
                        onRemove = { vm.deleteSaved(item.entry) },
                        modifier = Modifier.animateItem().rowPlace().padding(start = VersionInset),
                    ) {
                        VersionRow(
                            entry = item.entry,
                            missing = item.entry.id in missingIds,
                            onInstall = { install(item.entry) },
                            onShare = { vm.shareHistory(item.entry) },
                        )
                    }

                    is HistoryItem.Tail -> Spacer(Modifier.height(PanelPadding - RowGap))
                }
            }
            if (shown.isNotEmpty()) {
                item(key = "hint", contentType = "hint") { FrostText("Swipe a file to delete it.", Modifier.fillMaxWidth().padding(top = 14.dp), FrostType.Meta, p.muted, TextAlign.Center) }
            }
        }

        if (entries.isEmpty()) {
            // Centred in the space between the header and the tab bar.
            Box(
                Modifier.fillMaxSize().padding(top = statusBar + 72.dp, bottom = contentPadding.calculateBottomPadding()),
                contentAlignment = Alignment.Center,
            ) { HistoryEmpty(settings.outputFolderName ?: ApkExporter.DEFAULT_LOCATION, onBrowseApps) }
        }
    }

    if (confirmClear && entries.isNotEmpty()) {
        val locations = remember(entries) { entries.map { it.location }.distinct() }
        ClearHistorySheet(
            count = entries.size,
            bytes = remember(entries) { entries.sumOf { it.sizeBytes.coerceAtLeast(0) } },
            location = locations.singleOrNull() ?: "${locations.size} folders",
            onDelete = { vm.clearHistory(deleteFiles = true) },
            onKeepFiles = { vm.clearHistory(deleteFiles = false) },
            onDismiss = { confirmClear = false },
        )
    }
}

/** Everything saved, in one number, and which apps take up the room. */
@Composable
private fun Shelf(entries: List<HistoryEntry>, location: String, onOpenFolder: () -> Unit) {
    val p = frost
    // The biggest apps first; whatever is past the fourth shares the last piece of the bar.
    val apps = remember(entries) {
        entries.groupBy { it.packageName }.values
            .map { files -> files.first().label to files.sumOf { it.sizeBytes.coerceAtLeast(0) } }
            .filter { it.second > 0 }
            .sortedByDescending { it.second }
    }
    val total = remember(apps) { apps.sumOf { it.second } }
    Box {
        Column(
            Modifier
                .padding(bottom = PillHalf)
                .fillMaxWidth()
                .frostPanel(p, FrostShapes.Panel)
                .padding(start = 20.dp, end = 20.dp, top = 22.dp, bottom = 34.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AccentChip(if (entries.size == 1) "1 file" else "${entries.size} files")
            FrostText(rememberFileSize(total), style = FrostType.Hero)
            FrostText("in $location", style = FrostType.Label, color = p.muted)
            if (apps.size > 1) {
                Spacer(Modifier.height(18.dp))
                SpaceBar(remember(apps) { apps.take(4).map { it.second } + listOf(apps.drop(4).sumOf { it.second }) })
                Spacer(Modifier.height(8.dp))
                val biggest = apps.first()
                FrostText("${biggest.first} takes the most, ${rememberFileSize(biggest.second)}", style = FrostType.Meta, color = p.muted)
            }
        }
        FrostPill(Modifier.align(Alignment.BottomCenter), onClick = onOpenFolder) {
            Glyph(Line.Folder, size = 15.dp)
            FrostText("Open folder", style = FrostType.Meta)
        }
    }
}

/** One bar, a piece per app in proportion to its size, from ink through the accent to grey. */
@Composable
private fun SpaceBar(sizes: List<Long>) {
    val p = frost
    val colors = listOf(p.ink, p.accentLine, p.accent, p.muted.copy(alpha = 0.55f), p.muted.copy(alpha = 0.28f))
    val grow = remember { Animatable(0f) }
    LaunchedEffect(Unit) { grow.animateTo(1f, spring(dampingRatio = 1f, stiffness = 120f)) }
    Canvas(Modifier.fillMaxWidth().height(8.dp)) {
        val total = sizes.sum().toFloat().takeIf { it > 0f } ?: return@Canvas
        val gap = 3.dp.toPx()
        val least = size.height // even the smallest piece stays a visible dot
        val shown = sizes.count { it > 0 }
        val room = size.width - gap * (shown - 1) - least * shown
        val round = CornerRadius(size.height / 2)
        var x = 0f
        sizes.forEachIndexed { i, bytes ->
            if (bytes <= 0) return@forEachIndexed
            val width = (least + room * (bytes / total)) * grow.value
            drawRoundRect(colors[i], Offset(x, 0f), Size(width, size.height), round)
            x += width + gap
        }
    }
}

private val AutoTag = PackageFormat("Auto", "Saved by auto-backup", accent = false)

/** An app's newest saved file. */
@Composable
private fun HistoryRow(
    entry: HistoryEntry,
    /** The app name, with a search match marked. */
    title: AnnotatedString,
    missing: Boolean,
    onInstall: () -> Unit,
    onShare: () -> Unit,
) {
    val p = frost
    Row(
        Modifier.fillMaxWidth().frostPanel(p, FrostShapes.Row, 0.9f).heightIn(min = 72.dp).padding(start = 12.dp, end = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppIcon(entry.packageName, "${entry.packageName}@history", 40.dp, backupUri = entry.uri)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f).padding(vertical = 10.dp), Arrangement.spacedBy(1.dp)) {
            Text(title, color = p.ink, style = FrostType.Body, maxLines = 1, overflow = TextOverflow.Ellipsis)
            VersionLine(entry, p.muted)
            if (missing) MissingLine() else MetaLine(entry)
        }
        if (!missing) RowActions(entry, onInstall = onInstall, onShare = onShare)
    }
}

@Composable
private fun VersionsToggle(count: Int, open: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val p = frost
    val rotation by animateFloatAsState(if (open) 180f else 0f, spring(dampingRatio = 0.8f, stiffness = 500f), label = "chevron")
    Row(
        modifier
            .fillMaxWidth()
            .rowPlace()
            .padding(start = VersionInset)
            .clip(FrostShapes.Tile)
            .clickable(role = Role.Button, onClickLabel = if (open) "Hide older versions" else "Show older versions", onClick = onClick)
            .heightIn(min = 40.dp)
            .padding(horizontal = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FrostText(if (count == 1) "1 older version" else "$count older versions", style = FrostType.Label, color = p.link)
        Glyph(Line.Down, Modifier.graphicsLayer { rotationZ = rotation }, size = 14.dp, color = p.link)
    }
}

/** An older saved version of an app, set in under its row. */
@Composable
private fun VersionRow(entry: HistoryEntry, missing: Boolean, onInstall: () -> Unit, onShare: () -> Unit) {
    val p = frost
    Row(
        Modifier.fillMaxWidth().frostPanel(p, FrostShapes.Row, 0.6f).heightIn(min = 58.dp).padding(start = 14.dp, end = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f).padding(vertical = 8.dp)) {
            VersionLine(entry, p.ink)
            if (missing) MissingLine() else MetaLine(entry)
        }
        if (!missing) RowActions(entry, onInstall = onInstall, onShare = onShare)
    }
}

/** The share and install buttons of a row whose file is there. */
@Composable
private fun RowActions(entry: HistoryEntry, onInstall: () -> Unit, onShare: () -> Unit) {
    BareIconButton(Line.Share, "Share ${entry.fileName}", onClick = onShare)
    PillButton("Install", onClick = onInstall)
}

/** Replaces a row's details when its file is gone. Only Delete (swipe) and Remove apply. */
@Composable
private fun MissingLine() = FrostText("File missing from its folder", style = FrostType.Meta, color = frost.red)

/** Above the list when saved files are gone: says so, and takes them off History in one step. */
@Composable
private fun MissingBanner(count: Int, onRemove: () -> Unit) {
    val p = frost
    Row(
        Modifier.padding(top = 8.dp).fillMaxWidth().frostPanel(p, FrostShapes.Row).heightIn(min = 56.dp).padding(start = 16.dp, end = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Glyph(Line.Warning, size = 20.dp, color = p.red)
        FrostText(if (count == 1) "1 saved file is missing" else "$count saved files are missing", Modifier.weight(1f), FrostType.Label, maxLines = 2)
        PillButton("Remove", onClick = onRemove)
    }
}

/** "v1.5.0 · 20 MB": the version in [color], the size always quiet. */
@Composable
private fun VersionLine(entry: HistoryEntry, color: Color) {
    val size = rememberFileSize(entry.sizeBytes)
    val muted = frost.muted
    Text(
        buildAnnotatedString {
            append(versionLabel(entry.versionName))
            if (entry.sizeBytes > 0) withStyle(SpanStyle(color = muted)) { append(" · $size") }
        },
        style = FrostType.Meta,
        color = color,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

/** When it was saved, and what kind of file (APK, APKS; Auto for auto-backups). */
@Composable
private fun MetaLine(entry: HistoryEntry) {
    Row(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.CenterVertically) {
        FrostText(relativeTime(entry.time), Modifier.weight(1f, fill = false), FrostType.Meta, frost.muted)
        packageFormat(entry.fileName)?.let { FormatTag(it) }
        if (entry.auto) FormatTag(AutoTag)
    }
}

/** Swipe either way to delete: the gap the row leaves fills with red, since the row is see-through. */
@Composable
private fun SwipeToRemove(onRemove: () -> Unit, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val p = frost
    val dismiss = rememberSwipeToDismissBoxState()
    LaunchedEffect(dismiss.currentValue) {
        if (dismiss.currentValue != SwipeToDismissBoxValue.Settled) onRemove()
    }
    // How far the row is from its place; read only while drawing.
    fun offset() = runCatching { dismiss.requireOffset() }.getOrDefault(0f)
    var rowWidth by remember { mutableFloatStateOf(0f) }
    SwipeToDismissBox(
        state = dismiss,
        modifier = modifier.onSizeChanged { rowWidth = it.width.toFloat() },
        backgroundContent = {
            Box(
                Modifier.fillMaxSize().drawBehind {
                    val x = offset()
                    val gap = Size((abs(x) - 6.dp.toPx()).coerceAtLeast(0f), size.height)
                    if (gap.width <= 0f) return@drawBehind
                    val path = Path().apply { addOutline(FrostShapes.Row.createOutline(gap, layoutDirection, this@drawBehind)) }
                    translate(left = if (x > 0) 0f else size.width - gap.width) { drawPath(path, p.red) }
                },
                Alignment.Center,
            ) {
                Glyph(
                    Line.Trash,
                    Modifier.graphicsLayer {
                        val x = offset()
                        val gap = abs(x) - 6.dp.toPx()
                        translationX = if (x > 0) (gap - rowWidth) / 2 else (rowWidth - gap) / 2
                        alpha = ((gap - 30.dp.toPx()) / 20.dp.toPx()).coerceIn(0f, 1f)
                    },
                    size = 20.dp,
                    color = if (p.dark) p.onInk else Color.White,
                    weight = 1.5.dp,
                )
            }
        },
    ) { content() }
}

/** Nothing saved yet: what History is for, the way to start, and where files will go. */
@Composable
private fun HistoryEmpty(location: String, onBrowseApps: () -> Unit) {
    val p = frost
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        FileFan()
        FrostText("Nothing saved yet", Modifier.padding(top = 18.dp), FrostType.Title.copy(fontSize = 20.sp))
        FrostText(
            "Every app you extract is kept here, ready to share, move or reinstall.",
            Modifier.padding(horizontal = 48.dp).padding(top = 6.dp, bottom = 22.dp),
            FrostType.Label, p.muted, TextAlign.Center, maxLines = 3,
        )
        InkButton("Browse apps", onClick = onBrowseApps, height = 46.dp)
        Row(Modifier.padding(horizontal = 32.dp).padding(top = 16.dp), Arrangement.spacedBy(6.dp), Alignment.CenterVertically) {
            Glyph(Line.Folder, size = 15.dp, color = p.muted)
            FrostText("Saving to $location", style = FrostType.Meta, color = p.muted)
        }
    }
}

/** Three files fanned out like cards. The side ones open once, on a spring, when the screen first shows. */
@Composable
private fun FileFan() {
    val p = frost
    val open = remember { Animatable(0f) }
    LaunchedEffect(Unit) { open.animateTo(1f, spring(dampingRatio = 0.62f, stiffness = 260f)) }
    Box(Modifier.size(width = 200.dp, height = 132.dp), Alignment.Center) {
        for (side in listOf(-1f, 1f)) {
            Box(
                Modifier
                    .graphicsLayer {
                        rotationZ = 12f * side * open.value
                        translationX = 34.dp.toPx() * side * open.value
                        translationY = 6.dp.toPx() * open.value
                    }
                    .size(76.dp, 96.dp)
                    .frostPanel(p, FrostShapes.Row, 1.2f),
            )
        }
        Box(Modifier.size(76.dp, 96.dp).frostTile(p, FrostShapes.Row), Alignment.Center) { Mark(40.dp) }
    }
}
