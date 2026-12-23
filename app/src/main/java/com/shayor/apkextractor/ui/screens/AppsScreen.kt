package com.shayor.apkextractor.ui.screens

import android.text.format.DateUtils
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.layout.LazyLayoutCacheWindow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshState
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shayor.apkextractor.data.AppFilter
import com.shayor.apkextractor.data.AppInfo
import com.shayor.apkextractor.data.PackageType
import com.shayor.apkextractor.data.SortBy
import com.shayor.apkextractor.ui.MainViewModel
import com.shayor.apkextractor.ui.TaskState
import com.shayor.apkextractor.ui.components.ActivityIndicator
import com.shayor.apkextractor.ui.components.AppTile
import com.shayor.apkextractor.ui.components.BareIconButton
import com.shayor.apkextractor.ui.components.FrostChip
import com.shayor.apkextractor.ui.components.FrostEmpty
import com.shayor.apkextractor.ui.components.FrostPill
import com.shayor.apkextractor.ui.components.FrostSegmented
import com.shayor.apkextractor.ui.components.FrostText
import com.shayor.apkextractor.ui.components.Glyph
import com.shayor.apkextractor.ui.components.Line
import com.shayor.apkextractor.ui.components.Mark
import com.shayor.apkextractor.ui.components.PageHeader
import com.shayor.apkextractor.ui.components.PanelHead
import com.shayor.apkextractor.ui.components.PanelHeadPill
import com.shayor.apkextractor.ui.components.PanelMargin
import com.shayor.apkextractor.ui.components.PanelPadding
import com.shayor.apkextractor.ui.components.PanelTail
import com.shayor.apkextractor.ui.components.RoomLight
import com.shayor.apkextractor.ui.components.RowGap
import com.shayor.apkextractor.ui.components.fadeTop
import com.shayor.apkextractor.ui.components.frostBar
import com.shayor.apkextractor.ui.components.WordTag
import com.shayor.apkextractor.ui.components.frostPanel
import com.shayor.apkextractor.ui.components.frostSections
import com.shayor.apkextractor.ui.components.BottomFrost
import com.shayor.apkextractor.ui.components.frostSource
import com.shayor.apkextractor.ui.components.frostTile
import com.shayor.apkextractor.ui.components.pressScale
import com.shayor.apkextractor.ui.components.rememberFileSize
import com.shayor.apkextractor.ui.components.rememberKeyboardPadding
import com.shayor.apkextractor.ui.components.rowPlace
import com.shayor.apkextractor.ui.components.tabBarClearance
import com.shayor.apkextractor.ui.components.versionLabel
import com.shayor.apkextractor.ui.theme.FrostShapes
import com.shayor.apkextractor.ui.theme.FrostType
import com.shayor.apkextractor.ui.theme.frost
import kotlin.math.roundToInt
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch


@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun AppsScreen(
    vm: MainViewModel,
    query: String,
    onQueryChange: (String) -> Unit,
    searchOpen: Boolean,
    onExtract: (String) -> Unit,
    onShare: (String) -> Unit,
    onOpenApp: (String) -> Unit,
) {
    val p = frost
    val state by vm.listState.collectAsStateWithLifecycle()
    val selection by vm.selection.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val refreshing by vm.refreshing.collectAsStateWithLifecycle()
    val autoBackupApps by vm.autoBackupApps.collectAsStateWithLifecycle()

    // Rows are composed well before they scroll in, and kept for a while after, so a fling finds them
    // ready and changing direction rebuilds nothing.
    val listState = rememberLazyListState(cacheWindow = remember { LazyLayoutCacheWindow(aheadFraction = 1f, behindFraction = 0.5f) })
    val haptics = LocalHapticFeedback.current
    val focusManager = LocalFocusManager.current

    val inSelection = selection.isNotEmpty()

    // Back order: keyboard first (keeps the search text), then selection, then (in the app shell)
    // the search itself.
    val imeVisible = WindowInsets.isImeVisible
    val keyboard = LocalSoftwareKeyboardController.current
    LaunchedEffect(imeVisible) { if (!imeVisible) focusManager.clearFocus() }
    BackHandler(enabled = !imeVisible && inSelection) { vm.clearSelection() }
    BackHandler(enabled = imeVisible) {
        keyboard?.hide()
        focusManager.clearFocus()
    }

    // Start the list from the top when the filter / sort / query changes.
    val listKey = "${settings.filter}|${settings.packageType}|${settings.sortBy}|${settings.sortAscending}|$query"
    var lastListKey by rememberSaveable { mutableStateOf(listKey) }
    var scrollPending by remember { mutableStateOf(false) }
    LaunchedEffect(listKey) {
        if (listKey != lastListKey) {
            lastListKey = listKey
            scrollPending = true
            delay(400)
            if (scrollPending) listState.requestScrollToItem(0)
            scrollPending = false
        }
    }
    // Asked for while the new list is being composed, so it is laid out from the top in the same frame.
    val shownApps = remember { arrayOf(state.apps) }
    SideEffect {
        if (shownApps[0] !== state.apps) {
            shownApps[0] = state.apps
            if (scrollPending) {
                listState.requestScrollToItem(0)
                scrollPending = false
            }
        }
    }

    // Only which app is being saved; its progress is read by its own row, while drawing.
    val savingPkg by remember(vm) {
        vm.task.map { t -> (t as? TaskState.Running)?.takeIf { it.inRow }?.currentPackage }.distinctUntilChanged()
    }.collectAsStateWithLifecycle(null)
    val view = LocalView.current
    DisposableEffect(view, savingPkg != null) {
        if (savingPkg != null) view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }

    val density = LocalDensity.current
    val dockTop = tabBarClearance()
    val statusBar = with(density) { WindowInsets.statusBars.getTop(this).toDp() }
    val listPadding = rememberKeyboardPadding(top = statusBar + 8.dp, bottom = dockTop + 16.dp, horizontal = PanelMargin)

    // Scroll-to-top: appears only after a deliberate upward scroll (a real distance, not jitter),
    // hides the moment the user scrolls down again, and fades away by itself after a short idle.
    val scope = rememberCoroutineScope()
    var wantsScrollTop by remember { mutableStateOf(false) }
    val scrollDirection = remember(density) {
        val showAfterPx = with(density) { 64.dp.toPx() }
        val hideAfterPx = with(density) { 8.dp.toPx() }
        object : NestedScrollConnection {
            private var upDistance = 0f
            private var downDistance = 0f
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                val dy = available.y
                if (dy > 0f) { // content moving down = user scrolling up
                    upDistance += dy
                    downDistance = 0f
                    if (upDistance > showAfterPx) wantsScrollTop = true
                } else if (dy < 0f) {
                    downDistance -= dy
                    upDistance = 0f
                    if (downDistance > hideAfterPx) wantsScrollTop = false
                }
                return Offset.Zero
            }
        }
    }
    LaunchedEffect(wantsScrollTop, listState.isScrollInProgress) {
        if (wantsScrollTop && !listState.isScrollInProgress) {
            delay(2500)
            wantsScrollTop = false
        }
    }
    val farDown by remember { derivedStateOf { listState.firstVisibleItemIndex > 8 } }
    val showScrollTop = wantsScrollTop && farDown && !inSelection && !imeVisible

    // There from the first frame, also while loading: a list keeps its place by item, so a card added
    // above the first row later on would start out scrolled off the top.
    val showTip = settings.showTips && !searchOpen
    val refreshState = rememberPullToRefreshState()

    Box(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize().frostSource(RoomLight.Apps).clipToBounds()) {
            PullToRefreshBox(
                isRefreshing = refreshing,
                onRefresh = vm::refresh,
                state = refreshState,
                modifier = Modifier.fillMaxSize(),
                indicator = {
                    RefreshIndicator(refreshState, refreshing, Modifier.align(Alignment.TopCenter).padding(top = statusBar + 10.dp))
                },
            ) {
                LazyColumn(
                    state = listState,
                    contentPadding = listPadding,
                    modifier = Modifier
                        .fillMaxSize()
                        .fadeTop(statusBar)
                        // Like iOS, the list itself slides down to make room for the spinner.
                        .graphicsLayer { translationY = refreshState.distanceFraction.coerceIn(0f, 1.4f) * 56.dp.toPx() }
                        .frostSections(p, listState, firstHead = if (showTip) 3 else 2)
                        .nestedScroll(scrollDirection),
                ) {
                    item(key = "header", contentType = "header") {
                        // Searching: the results get the room. The item stays, so the ones after it keep their place.
                        if (searchOpen) {
                            Spacer(Modifier.fillMaxWidth())
                        } else {
                            PageHeader(
                                "APK Extractor",
                                icon = { Mark(40.dp) },
                                under = summary(state.typeCounts[PackageType.ALL] ?: 0, state.scopeBytes, state.loading),
                            )
                        }
                    }
                    if (showTip) {
                        item(key = "tip", contentType = "tip") {
                            TipCard(onDismiss = vm::dismissTips, modifier = Modifier.animateItem())
                        }
                    }
                    item(key = "filters", contentType = "filters") {
                        Column(Modifier.padding(top = if (showTip) 12.dp else 0.dp)) {
                            FrostSegmented(
                                options = listOf(AppFilter.USER, AppFilter.SYSTEM, AppFilter.ALL),
                                selected = settings.filter,
                                label = {
                                    when (it) {
                                        AppFilter.USER -> "Installed"
                                        AppFilter.SYSTEM -> "System"
                                        AppFilter.ALL -> "All"
                                    }
                                },
                                onSelect = vm::setFilter,
                            )
                            Row(
                                Modifier.padding(top = 4.dp).horizontalScroll(rememberScrollState()).selectableGroup(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                PackageType.entries.forEach { type ->
                                    FrostChip(
                                        text = when (type) {
                                            PackageType.ALL -> "All"
                                            PackageType.SPLIT -> "Split"
                                            PackageType.SINGLE -> "Single"
                                        },
                                        count = state.typeCounts[type] ?: 0,
                                        selected = type == settings.packageType,
                                        onClick = { vm.setPackageType(type) },
                                    )
                                }
                            }
                        }
                    }
                    item(key = PanelHead, contentType = PanelHead) {
                        PanelHeadPill { SortPill(settings.sortBy, settings.sortAscending, vm::setSort) }
                    }

                    when {
                        state.loading -> items(6, contentType = { "skeleton" }) {
                            Spacer(Modifier.rowPlace().fillMaxWidth().height(RowHeight).frostPanel(p, FrostShapes.Row, 0.7f))
                        }

                        state.error != null && state.apps.isEmpty() -> item(key = "empty") {
                            FrostEmpty(Line.Warning, "Couldn't load apps", "Something went wrong. Please try again.", "Try again", vm::retry)
                        }

                        state.apps.isEmpty() && query.isNotBlank() -> item(key = "empty") {
                            val elsewhere = settings.filter != AppFilter.ALL
                            FrostEmpty(
                                Line.Search, "No results", "Nothing matches “${query.trim()}”",
                                if (elsewhere) "Search all apps" else "Clear search",
                            ) { if (elsewhere) vm.setFilter(AppFilter.ALL) else onQueryChange("") }
                        }

                        state.apps.isEmpty() && settings.packageType != PackageType.ALL -> item(key = "empty") {
                            FrostEmpty(Line.Grid, "Nothing here", "None of these apps match. Try another filter.", "Show all types") {
                                vm.setPackageType(PackageType.ALL)
                            }
                        }

                        state.apps.isEmpty() -> item(key = "empty") { FrostEmpty(Line.Grid, "No apps here", "Pull down to refresh.") }

                        else -> items(state.apps, key = { it.packageName }, contentType = { "app" }) { app ->
                            val pkg = app.packageName
                            AppRow(
                                app = app,
                                sortBy = settings.sortBy,
                                selected = pkg in selection,
                                autoBackup = pkg in autoBackupApps,
                                selectionMode = inSelection,
                                task = if (pkg == savingPkg) vm.task else null,
                                query = state.query,
                                onShare = { onShare(pkg) },
                                onClick = { if (inSelection) vm.toggleSelection(pkg) else onOpenApp(pkg) },
                                onLongClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    vm.toggleSelection(pkg)
                                },
                                onSave = { onExtract(pkg) },
                                onCancelSave = vm::cancelTask,
                            )
                        }
                    }
                    item(key = PanelTail, contentType = PanelTail) { Spacer(Modifier.height(PanelPadding - RowGap)) }
                }
            }
        }

        BottomFrost()

        // Beside the glass source, not in it: its bubble is glass, which must not be its own backdrop.
        if (!state.loading) {
            FastScroller(
                listState = listState,
                apps = state.apps,
                firstAppIndex = if (showTip) 4 else 3, // header, (tip), filters, head
                sortBy = settings.sortBy,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(rememberKeyboardPadding(top = statusBar + 8.dp, bottom = dockTop + 12.dp)),
            )
        }

        AnimatedVisibility(
            visible = showScrollTop || inSelection,
            enter = fadeIn() + scaleIn(spring(dampingRatio = 0.6f, stiffness = 500f), initialScale = 0.7f),
            exit = fadeOut() + scaleOut(targetScale = 0.8f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(rememberKeyboardPadding(top = 0.dp, bottom = dockTop + 5.dp)),
        ) {
            if (inSelection) {
                val all = state.apps.isNotEmpty() && state.apps.all { it.packageName in selection }
                FrostPill(onClick = vm::selectAllVisible) { FrostText(if (all) "Deselect all" else "Select all", style = FrostType.Label) }
            } else {
                FrostPill(label = "Scroll to top", onClick = {
                    wantsScrollTop = false
                    scope.launch {
                        // Jump most of the way instantly, then glide the last stretch.
                        if (listState.firstVisibleItemIndex > 20) listState.scrollToItem(12)
                        listState.animateScrollToItem(0)
                    }
                }) {
                    Glyph(Line.Up, size = 15.dp)
                    FrostText("Top", style = FrostType.Label)
                }
            }
        }
    }
}

private val RowHeight = 66.dp

/** What the chosen filter covers, e.g. "21 apps · 767 MB". */
@Composable
private fun summary(count: Int, bytes: Long, loading: Boolean): String =
    if (loading) "Loading" else "$count ${if (count == 1) "app" else "apps"} · ${rememberFileSize(bytes)}"

/** UIRefreshControl: spokes appear as you pull, then spin while refreshing. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RefreshIndicator(state: PullToRefreshState, refreshing: Boolean, modifier: Modifier = Modifier) {
    val pulled = state.distanceFraction >= 1f
    Box(
        modifier
            .size(36.dp)
            .graphicsLayer { alpha = if (refreshing) 1f else (state.distanceFraction * 1.6f).coerceIn(0f, 1f) },
        contentAlignment = Alignment.Center,
    ) {
        ActivityIndicator(size = 26.dp, spinning = refreshing || pulled, revealed = { state.distanceFraction })
    }
}

@Composable
private fun TipCard(onDismiss: () -> Unit, modifier: Modifier = Modifier) {
    val p = frost
    Row(
        modifier.fillMaxWidth().frostPanel(p, FrostShapes.Row).padding(start = 12.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(40.dp).frostTile(p, FrostShapes.Tile), Alignment.Center) { Glyph(Line.Touch, size = 20.dp) }
        Spacer(Modifier.width(12.dp))
        FrostText(
            "Tap an app to see details, swipe it right to share, or touch and hold to select several.",
            Modifier.weight(1f),
            style = FrostType.Label,
            maxLines = 4,
        )
        BareIconButton(Line.Close, "Dismiss tip", onDismiss, tint = p.muted)
    }
}

/** How the list is sorted, on the edge of its panel. Opens the sort menu. */
@Composable
private fun SortPill(sortBy: SortBy, ascending: Boolean, onSort: (SortBy) -> Unit) {
    val p = frost
    var open by remember { mutableStateOf(false) }
    // As wide as the menu, which lines up with this box, so it opens centred under the pill.
    Box(Modifier.width(SortMenuWidth), Alignment.Center) {
        FrostPill(label = "Sort, ${sortBy.label}, ${directionLabel(sortBy, ascending)}", onClick = { open = true }) {
            FrostText(directionLabel(sortBy, ascending), style = FrostType.Meta)
            Glyph(Line.Down, size = 13.dp, color = p.muted)
        }
        DropdownMenu(
            expanded = open,
            onDismissRequest = { open = false },
            shape = FrostShapes.Row,
            containerColor = p.tile.compositeOver(p.base[1]),
            shadowElevation = 14.dp,
            border = BorderStroke(1.dp, p.ink.copy(alpha = 0.06f)),
            modifier = Modifier.width(SortMenuWidth).padding(horizontal = 6.dp),
        ) {
            SortBy.entries.forEach { option ->
                val active = option == sortBy
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(FrostShapes.Tile)
                        .then(if (active) Modifier.background(p.ink) else Modifier)
                        .clickable(role = Role.RadioButton) {
                            onSort(option)
                            open = false
                        }
                        .semantics { this.selected = active }
                        .heightIn(min = 48.dp)
                        .padding(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    FrostText(option.label, Modifier.weight(1f), color = if (active) p.onInk else p.ink)
                    if (active) {
                        FrostText(directionLabel(option, ascending), style = FrostType.Meta, color = p.accentOnInk)
                        Glyph(if (ascending) Line.Up else Line.Down, size = 15.dp, color = p.accentOnInk)
                    }
                }
            }
            FrostText(
                "Tap the current one again to reverse it.",
                Modifier.padding(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 4.dp),
                FrostType.Meta,
                p.muted,
                maxLines = 2,
            )
        }
    }
}

private val SortMenuWidth = 270.dp

private fun directionLabel(sortBy: SortBy, ascending: Boolean): String = when (sortBy) {
    SortBy.NAME -> if (ascending) "A to Z" else "Z to A"
    SortBy.SIZE -> if (ascending) "Smallest first" else "Largest first"
    SortBy.INSTALLED, SortBy.UPDATED -> if (ascending) "Oldest first" else "Newest first"
}

/**
 * One app on its own glass row. Swipe right to share: only rightward drags are claimed, so vertical
 * drags still scroll the list. While it is being saved, a line runs around the row with the progress.
 */
@Composable
private fun AppRow(
    app: AppInfo,
    selected: Boolean,
    /** Auto-backup is on: a small arrow after the version. */
    autoBackup: Boolean,
    selectionMode: Boolean,
    /** Set while this app is being saved. */
    task: StateFlow<TaskState>?,
    query: String,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onSave: () -> Unit,
    onCancelSave: () -> Unit,
    onShare: () -> Unit,
    sortBy: SortBy,
    modifier: Modifier = Modifier,
) {
    val p = frost
    val density = LocalDensity.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val thresholdPx = with(density) { SwipeThreshold.toPx() }
    var dragX by remember { mutableFloatStateOf(0f) }
    val swiping by remember { derivedStateOf { dragX > 0.5f } }
    val armed by remember { derivedStateOf { dragX >= thresholdPx } }
    val currentOnShare by rememberUpdatedState(onShare)
    val titleHighlight = p.accentLine.copy(alpha = 0.35f)

    Box(modifier.rowPlace()) {
        if (swiping) {
            // Fills just the gap the row leaves, since the row itself is see-through.
            Box(
                Modifier
                    .matchParentSize()
                    .drawBehind {
                        val gap = Size((dragX - 6.dp.toPx()).coerceAtLeast(0f), size.height)
                        val path = Path().apply { addOutline(FrostShapes.Row.createOutline(gap, layoutDirection, this@drawBehind)) }
                        drawPath(path, if (armed) p.ink else p.accent)
                    },
                contentAlignment = Alignment.CenterStart,
            ) {
                Glyph(
                    Line.Share,
                    Modifier.graphicsLayer {
                        translationX = (dragX - 6.dp.toPx() - size.width) / 2
                        alpha = ((dragX - 30.dp.toPx()) / 20.dp.toPx()).coerceIn(0f, 1f)
                    },
                    size = 20.dp,
                    color = if (armed) p.accentOnInk else p.onAccent,
                    weight = 1.5.dp,
                )
            }
        }
        Row(
            Modifier
                .fillMaxWidth()
                .graphicsLayer { translationX = dragX }
                .frostPanel(p, FrostShapes.Row, if (selected) 1.7f else 0.9f)
                .then(if (task != null) Modifier.savingLine(rememberProgress(task), p.accentLine) else Modifier)
                .clip(FrostShapes.Row)
                .pointerInput(selectionMode) {
                    if (selectionMode) return@pointerInput
                    var release: Job? = null
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        var start = 0f
                        val drag = awaitHorizontalTouchSlopOrCancellation(down.id) { change, over ->
                            if (over > 0f) {
                                change.consume()
                                start = over
                            }
                        } ?: return@awaitEachGesture
                        release?.cancel()
                        var raw = start
                        var wasArmed = false
                        dragX = resist(raw, thresholdPx)
                        val completed = horizontalDrag(drag.id) { change ->
                            raw = (raw + change.positionChange().x).coerceAtLeast(0f)
                            change.consume()
                            dragX = resist(raw, thresholdPx)
                            val nowArmed = raw >= thresholdPx
                            if (nowArmed && !wasArmed) haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                            wasArmed = nowArmed
                        }
                        if (completed && wasArmed) currentOnShare()
                        release = scope.launch {
                            animate(dragX, 0f, animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow)) { v, _ ->
                                dragX = v
                            }
                        }
                    }
                }
                .semantics {
                    this.selected = selected
                    if (!selectionMode) {
                        customActions = listOf(CustomAccessibilityAction("Share") { currentOnShare(); true })
                    }
                }
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = onLongClick,
                    onLongClickLabel = if (selected) "Deselect" else "Select",
                )
                .heightIn(min = RowHeight)
                .padding(start = 12.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box {
                AppTile(app.packageName, app.iconKey, 40.dp)
                if (selected) {
                    Box(Modifier.size(40.dp).frostTile(p, FrostShapes.Tile, p.ink), Alignment.Center) {
                        Glyph(Line.Check, size = 20.dp, color = p.accentOnInk, weight = 1.7.dp)
                    }
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f).padding(vertical = 10.dp), Arrangement.spacedBy(1.dp)) {
                RowText(app.label, query, titleHighlight, FrostType.Body, p.ink)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // A search that only matches the package name shows that name, so the hit makes sense.
                    val packageHit = query.isNotEmpty() &&
                        !app.label.contains(query, ignoreCase = true) &&
                        app.packageName.contains(query, ignoreCase = true)
                    val subtitle = if (packageHit) {
                        app.packageName
                    } else {
                        // Sorted by a date: show that date, so the order explains itself.
                        val detail = when (sortBy) {
                            SortBy.INSTALLED -> "Installed ${rememberRelativeDay(app.firstInstallTime)}"
                            SortBy.UPDATED -> "Updated ${rememberRelativeDay(app.lastUpdateTime)}"
                            else -> rememberFileSize(app.sizeBytes)
                        }
                        "${versionLabel(app).take(18)} · $detail"
                    }
                    RowText(
                        subtitle, if (packageHit) query else "", titleHighlight, FrostType.Meta, p.muted,
                        Modifier.weight(1f, fill = false),
                    )
                    // Only split apps are marked; a plain APK is the norm.
                    if (app.isSplit) WordTag("Split", Modifier.padding(start = 6.dp))
                    if (autoBackup) {
                        Glyph(
                            Line.Refresh,
                            Modifier.padding(start = 6.dp).semantics { contentDescription = "Auto-backup on" },
                            size = 13.dp, color = p.link,
                        )
                    }
                }
            }
            if (!selectionMode) {
                val source = remember { MutableInteractionSource() }
                Box(
                    Modifier
                        .size(width = 50.dp, height = 56.dp)
                        .pressScale(source, 0.88f)
                        .clickable(source, indication = null, role = Role.Button, onClick = if (task != null) onCancelSave else onSave)
                        .semantics { contentDescription = if (task != null) "Cancel saving ${app.label}" else "Extract ${app.label}" },
                    Alignment.Center,
                ) {
                    Box(Modifier.size(38.dp).frostTile(p, FrostShapes.Tile, lift = 8.dp), Alignment.Center) {
                        Glyph(if (task != null) Line.Close else Line.Save, size = 18.dp)
                    }
                }
            }
        }
    }
}

/** Progress of the save, moving smoothly between its steps. */
@Composable
private fun rememberProgress(task: StateFlow<TaskState>): State<Float> {
    val smooth = remember { Animatable(0f) }
    LaunchedEffect(task) {
        task.map { (it as? TaskState.Running)?.progress ?: 1f }.distinctUntilChanged()
            .collectLatest { smooth.animateTo(it, spring(stiffness = Spring.StiffnessLow)) }
    }
    return smooth.asState()
}

/** Traces [progress] around the row, starting from the top centre. */
private fun Modifier.savingLine(progress: State<Float>, color: Color): Modifier = drawWithCache {
    val outline = Path().apply { addOutline(FrostShapes.Row.createOutline(size, layoutDirection, this@drawWithCache)) }
    val measure = PathMeasure().apply { setPath(outline, true) }
    val segment = Path()
    val stroke = Stroke(2.dp.toPx(), cap = StrokeCap.Round)
    onDrawWithContent {
        drawContent()
        val length = measure.length
        val start = size.width / 2 - 30.dp.toPx() // the path begins where the top left corner ends
        val stop = start + length * progress.value.coerceIn(0f, 1f)
        segment.reset()
        measure.getSegment(start, stop.coerceAtMost(length), segment, true)
        if (stop > length) measure.getSegment(0f, stop - length, segment, true)
        drawPath(segment, color, style = stroke)
    }
}

/** A line of a row, with [query] marked where it occurs. Without a search it is plain text, the cheapest kind. */
@Composable
private fun RowText(text: String, query: String, mark: Color, style: TextStyle, color: Color, modifier: Modifier = Modifier) {
    if (query.isEmpty()) {
        Text(text, modifier, color, style = style, maxLines = 1, overflow = TextOverflow.Ellipsis)
    } else {
        val marked = remember(text, query, mark) { highlight(text, query, mark) }
        Text(marked, modifier, color, style = style, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** "today", "yesterday", "3 days ago", or a date for older ones; cached per row. */
@Composable
private fun rememberRelativeDay(time: Long): String = remember(time) {
    val now = System.currentTimeMillis()
    DateUtils.getRelativeTimeSpanString(time, now, DateUtils.DAY_IN_MILLIS).toString()
        .let { if (it == "Today" || it == "Yesterday") it.lowercase() else it }
}

private val SwipeThreshold = 96.dp

/** Past the threshold the row follows the finger more and more reluctantly. */
private fun resist(x: Float, threshold: Float): Float =
    if (x <= threshold) x else threshold + (x - threshold) * 0.25f

/** [text] with the first case-insensitive match of [query] tinted, or plain text when there is none. */
internal fun highlight(text: String, query: String, background: Color): AnnotatedString {
    val start = if (query.isEmpty()) -1 else text.indexOf(query, ignoreCase = true)
    if (start < 0) return AnnotatedString(text)
    return buildAnnotatedString {
        append(text)
        addStyle(SpanStyle(background = background, fontWeight = FontWeight.Bold), start, start + query.length)
    }
}

// -------------------------------------------------------------------------------------------------
// Fast scroller
// -------------------------------------------------------------------------------------------------

/**
 * A draggable thumb on the right edge for long lists. Shown while the list scrolls (and briefly
 * after); dragging it jumps through the list and shows where you are: the first letter when sorted
 * by name, otherwise the size or date being sorted by. Its touch strip is narrow and sits outside
 * the rows' buttons.
 */
@Composable
private fun FastScroller(
    listState: LazyListState,
    apps: List<AppInfo>,
    firstAppIndex: Int,
    sortBy: SortBy,
    modifier: Modifier = Modifier,
) {
    if (apps.size < FAST_SCROLL_MIN_APPS) return
    val p = frost
    val context = LocalContext.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    var dragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(0f) }
    var visible by remember { mutableStateOf(false) }
    val scrolling = listState.isScrollInProgress
    LaunchedEffect(scrolling, dragging) {
        if (scrolling || dragging) {
            visible = true
        } else {
            delay(1_500)
            visible = false
        }
    }
    val dateFormat = remember { java.text.SimpleDateFormat("MMM yyyy", java.util.Locale.getDefault()) }
    fun labelAt(fraction: Float): String {
        val app = apps[(fraction * (apps.size - 1)).roundToInt().coerceIn(0, apps.size - 1)]
        return when (sortBy) {
            SortBy.NAME -> app.label.firstOrNull()?.uppercaseChar()?.takeIf { it.isLetter() }?.toString() ?: "#"
            SortBy.SIZE -> android.text.format.Formatter.formatShortFileSize(context, app.sizeBytes)
            SortBy.INSTALLED -> dateFormat.format(java.util.Date(app.firstInstallTime))
            SortBy.UPDATED -> dateFormat.format(java.util.Date(app.lastUpdateTime))
        }
    }

    // The thumb is always there but only drawn while it shows, and its position is only read while
    // drawing: following the list redraws one small node and never recomposes or lays anything out.
    val shown = animateFloatAsState(if (visible) 1f else 0f, tween(if (visible) 120 else 260), label = "thumb")
    val thumbPx = with(density) { FastScrollThumbHeight.toPx() }
    var trackPx by remember { mutableIntStateOf(0) }
    fun travel() = (trackPx - thumbPx).coerceAtLeast(1f)
    val currentLabelAt by rememberUpdatedState(::labelAt)
    var lastLabel by remember { mutableStateOf("") }

    fun jumpTo(y: Float) {
        dragFraction = ((y - thumbPx / 2) / travel()).coerceIn(0f, 1f)
        val index = firstAppIndex + (dragFraction * (apps.size - 1)).roundToInt()
        val label = currentLabelAt(dragFraction)
        if (label != lastLabel) {
            lastLabel = label
            haptics.performHapticFeedback(HapticFeedbackType.SegmentFrequentTick)
        }
        // Applied with the next layout; many moves within one frame cost a single jump.
        listState.requestScrollToItem(index)
    }

    val idleColor = p.ink.copy(alpha = 0.35f)
    Box(modifier.fillMaxHeight().width(FastScrollBubbleWidth + FastScrollTouchWidth)) {
        // Touch strip: only the right-most part, clear of the rows' download buttons.
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .fillMaxHeight()
                .width(FastScrollTouchWidth)
                .onSizeChanged { trackPx = it.height }
                .then(
                    if (visible) {
                        Modifier
                            .pointerInput(apps, firstAppIndex) {
                                detectVerticalDragGestures(
                                    onDragStart = { offset ->
                                        dragging = true
                                        jumpTo(offset.y)
                                    },
                                    onDragEnd = { dragging = false },
                                    onDragCancel = { dragging = false },
                                ) { change, _ ->
                                    change.consume()
                                    jumpTo(change.position.y)
                                }
                            }
                            .semantics { contentDescription = "Fast scroll" }
                    } else {
                        Modifier
                    },
                )
                .drawBehind {
                    val alpha = shown.value
                    if (alpha <= 0f) return@drawBehind
                    val fraction = if (dragging) dragFraction else listState.scrolledFraction()
                    val width = (if (dragging) 7.dp else 4.dp).toPx()
                    drawRoundRect(
                        if (dragging) p.ink else idleColor,
                        topLeft = Offset(size.width - 3.dp.toPx() - width + (1f - alpha) * 12.dp.toPx(), fraction * travel()),
                        size = Size(width, thumbPx),
                        cornerRadius = CornerRadius(width / 2),
                        alpha = alpha,
                    )
                },
        )

        if (dragging) {
            val lift = with(density) { 28.dp.toPx() }
            Box(
                Modifier
                    .offset { IntOffset(0, (dragFraction * travel() + thumbPx / 2 - lift).roundToInt()) }
                    .align(Alignment.TopEnd)
                    .padding(end = FastScrollTouchWidth + 2.dp)
                    .height(56.dp)
                    .widthIn(min = 56.dp, max = FastScrollBubbleWidth)
                    .frostBar(FrostShapes.Pill)
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    lastLabel,
                    style = if (sortBy == SortBy.NAME) FrostType.Title.copy(fontSize = 22.sp) else FrostType.Label,
                    color = p.ink,
                    maxLines = 1,
                )
            }
        }
    }
}

/** How far down the list is, 0 to 1, moving smoothly with every pixel scrolled. */
private fun LazyListState.scrolledFraction(): Float {
    val info = layoutInfo
    val visible = info.visibleItemsInfo
    val first = visible.firstOrNull() ?: return 0f
    if (!canScrollForward) return 1f
    val scrollable = (info.totalItemsCount - visible.size).coerceAtLeast(1)
    val position = first.index + (firstVisibleItemScrollOffset.toFloat() / first.size.coerceAtLeast(1)).coerceIn(0f, 1f)
    return (position / scrollable).coerceIn(0f, 1f)
}

private const val FAST_SCROLL_MIN_APPS = 40
private val FastScrollTouchWidth = 24.dp
private val FastScrollBubbleWidth = 120.dp
private val FastScrollThumbHeight = 44.dp
