package com.shayor.apkextractor.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.layout.LazyLayoutCacheWindow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.TextStyle
import com.shayor.apkextractor.ui.components.SectionLabelStyle
import com.shayor.apkextractor.ui.components.groupEdge
import android.text.format.DateUtils
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.UnfoldMore
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SortByAlpha
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Update
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshState
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shayor.apkextractor.data.AppFilter
import com.shayor.apkextractor.data.PackageType
import com.shayor.apkextractor.data.AppInfo
import com.shayor.apkextractor.data.SortBy
import com.shayor.apkextractor.ui.MainViewModel
import com.shayor.apkextractor.ui.components.ActivityIndicator
import com.shayor.apkextractor.ui.components.AppIcon
import com.shayor.apkextractor.ui.components.Chrome
import com.shayor.apkextractor.ui.components.CloseButton
import com.shayor.apkextractor.ui.components.EmptyState
import com.shayor.apkextractor.ui.components.FormatTag
import com.shayor.apkextractor.ui.components.GlassTopBar
import com.shayor.apkextractor.ui.components.GroupShape
import com.shayor.apkextractor.ui.components.IconTile
import com.shayor.apkextractor.ui.components.IosMenu
import com.shayor.apkextractor.ui.components.IosMenuItem
import com.shayor.apkextractor.ui.components.PillButton
import com.shayor.apkextractor.ui.components.PrimaryButton
import com.shayor.apkextractor.ui.components.SegmentLabel
import com.shayor.apkextractor.ui.components.SegmentedControl
import com.shayor.apkextractor.ui.components.SkeletonRow
import com.shayor.apkextractor.ui.components.cellColor
import com.shayor.apkextractor.ui.components.glass
import com.shayor.apkextractor.ui.components.glassSource
import com.shayor.apkextractor.ui.components.groupItemShape
import com.shayor.apkextractor.ui.components.packageFormat
import com.shayor.apkextractor.ui.components.pressScale
import com.shayor.apkextractor.ui.components.rememberFileSize
import com.shayor.apkextractor.ui.components.rememberKeyboardPadding
import com.shayor.apkextractor.ui.components.scrolledUnderBar
import com.shayor.apkextractor.ui.components.tabBarClearance
import com.shayor.apkextractor.ui.components.topBarHeight
import com.shayor.apkextractor.ui.components.versionLabel
import com.shayor.apkextractor.ui.theme.Typography as AppTypography
import com.shayor.apkextractor.ui.theme.iosColors
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/** The filter control pinned under the Apps title: 34dp control + 10dp below it. */
private val FilterRowHeight = 44.dp


/** Where row text starts, so dividers line up under it (16 + 44dp icon + 14). */
private val RowTextInset = 74.dp

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun AppsScreen(
    vm: MainViewModel,
    /** The search text, typed in the dock beside the tab bar. */
    query: String,
    onQueryChange: (String) -> Unit,
    contentPadding: PaddingValues,
    onExtract: (Collection<String>) -> Unit,
    onShare: (String) -> Unit,
    onOpenApp: (String) -> Unit,
) {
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
    val collapsed by listState.scrolledUnderBar()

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

    // The dock (tab bar or search field) sits at the bottom, above the keyboard while typing.
    val density = LocalDensity.current
    val dockTop = tabBarClearance()
    val topPad = topBarHeight(FilterRowHeight)
    val listPadding = rememberKeyboardPadding(top = topPad + 4.dp, bottom = dockTop + 24.dp, horizontal = 16.dp)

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
    val showTip = settings.showTips && state.query.isEmpty()
    val refreshState = rememberPullToRefreshState()

    Box(Modifier.fillMaxSize()) {
        Box(
            Modifier
                .fillMaxSize()
                .glassSource()
                .clipToBounds(),
        ) {
            PullToRefreshBox(
                isRefreshing = refreshing,
                onRefresh = vm::refresh,
                state = refreshState,
                modifier = Modifier.fillMaxSize(),
                indicator = {
                    RefreshIndicator(
                        refreshState,
                        refreshing,
                        Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = topPad + 10.dp),
                    )
                },
            ) {
                LazyColumn(
                    state = listState,
                    contentPadding = listPadding,
                    modifier = Modifier
                        .fillMaxSize()
                        // Like iOS, the list itself slides down to make room for the spinner.
                        .graphicsLayer { translationY = refreshState.distanceFraction.coerceIn(0f, 1.4f) * 56.dp.toPx() }
                        .nestedScroll(scrollDirection),
                ) {
                    if (showTip) {
                        item(key = "tip", contentType = "tip") {
                            TipCard(onDismiss = vm::dismissTips, modifier = Modifier.padding(top = 8.dp).animateItem())
                        }
                    }

                    item(key = "count", contentType = "count") {
                        Column(Modifier.padding(top = 10.dp, bottom = 12.dp)) {
                            Text(
                                if (state.loading) "LOADING APPS…"
                                else "${state.apps.size} ${if (state.apps.size == 1) "APP" else "APPS"}  ·  ${rememberFileSize(state.totalBytes)}",
                                style = SectionLabelStyle,
                                color = iosColors.tertiaryLabel,
                                modifier = Modifier.padding(start = 6.dp),
                            )
                            Spacer(Modifier.height(10.dp))
                            // Package types as chips, and the sort button at the end of the row.
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Row(
                                    Modifier
                                        .weight(1f)
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    PackageType.entries.forEach { type ->
                                        TypeChip(type, selected = type == settings.packageType) { vm.setPackageType(type) }
                                    }
                                }
                                Spacer(Modifier.width(10.dp))
                                SortButton(settings.sortBy, settings.sortAscending, vm::setSort)
                            }
                        }
                    }

                    when {
                        state.loading -> items(6, contentType = { "skeleton" }) { i ->
                            SkeletonRow(shape = groupItemShape(i == 0, i == 5))
                        }

                        state.error != null && state.apps.isEmpty() -> item {
                            EmptyState(
                                icon = Icons.Rounded.CloudOff,
                                title = "Couldn't Load Apps",
                                message = "Something went wrong. Please try again.",
                            ) { PrimaryButton("Try Again", onClick = vm::retry, height = 44.dp) }
                        }

                        state.apps.isEmpty() && query.isNotBlank() -> item {
                            EmptyState(
                                icon = Icons.Rounded.SearchOff,
                                title = "No Results",
                                message = "Nothing matches “${query.trim()}”",
                            ) {
                                PrimaryButton(
                                    if (settings.filter != AppFilter.ALL) "Search All Apps" else "Clear Search",
                                    onClick = {
                                        if (settings.filter != AppFilter.ALL) vm.setFilter(AppFilter.ALL) else onQueryChange("")
                                    },
                                    height = 44.dp,
                                )
                            }
                        }

                        state.apps.isEmpty() && settings.packageType != PackageType.ALL -> item {
                            EmptyState(
                                icon = Icons.Rounded.Layers,
                                title = "No ${settings.packageType.label}",
                                message = "None of these apps match. Try another filter.",
                            ) {
                                PrimaryButton("Show All Types", onClick = { vm.setPackageType(PackageType.ALL) }, height = 44.dp)
                            }
                        }

                        state.apps.isEmpty() -> item {
                            EmptyState(icon = Icons.Rounded.Apps, title = "No Apps Here", message = "Pull down to refresh.")
                        }

                        else -> itemsIndexed(state.apps, key = { _, app -> app.packageName }, contentType = { _, _ -> "app" }) { i, app ->
                            AppRow(
                                app = app,
                                first = i == 0,
                                last = i == state.apps.lastIndex,
                                sortBy = settings.sortBy,
                                selected = app.packageName in selection,
                                autoBackup = app.packageName in autoBackupApps,
                                selectionMode = inSelection,
                                query = state.query,
                                onShare = { onShare(app.packageName) },
                                onClick = {
                                    if (inSelection) vm.toggleSelection(app.packageName) else onOpenApp(app.packageName)
                                },
                                onLongClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    vm.toggleSelection(app.packageName)
                                },
                                onQuickExtract = { onExtract(listOf(app.packageName)) },
                            )
                        }
                    }
                }
            }
        }

        // Beside the glass source, not in it: its bubble is glass, which must not be its own backdrop.
        if (!state.loading) {
            FastScroller(
                listState = listState,
                apps = state.apps,
                firstAppIndex = if (showTip) 2 else 1, // (tip), count
                sortBy = settings.sortBy,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(rememberKeyboardPadding(top = topPad + 8.dp, bottom = dockTop + 12.dp)),
            )
        }

        GlassTopBar(
            title = "Apps",
            collapsed = collapsed,
            // As on iOS, Select All moves up here while selecting, leaving the toolbar for actions.
            actions = if (inSelection) {
                {
                    val all = state.apps.isNotEmpty() && state.apps.all { it.packageName in selection }
                    PillButton(if (all) "Deselect All" else "Select All", onClick = vm::selectAllVisible)
                }
            } else {
                null
            },
            bottom = {
                SegmentedControl(
                    options = listOf(AppFilter.USER, AppFilter.SYSTEM, AppFilter.ALL),
                    selected = settings.filter,
                    onSelect = vm::setFilter,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 10.dp),
                ) { option, active ->
                    SegmentLabel(
                        when (option) {
                            AppFilter.USER -> "Installed"
                            AppFilter.SYSTEM -> "System"
                            AppFilter.ALL -> "All"
                        },
                        active,
                    )
                }
            },
        )

        AnimatedVisibility(
            visible = showScrollTop,
            enter = fadeIn() + scaleIn(spring(dampingRatio = 0.6f, stiffness = 500f), initialScale = 0.7f),
            exit = fadeOut() + scaleOut(targetScale = 0.8f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(rememberKeyboardPadding(top = 0.dp, bottom = dockTop + 12.dp)),
        ) {
            ScrollTopButton {
                wantsScrollTop = false
                scope.launch {
                    // Jump most of the way instantly, then glide the last stretch.
                    if (listState.firstVisibleItemIndex > 20) listState.scrollToItem(12)
                    listState.animateScrollToItem(0)
                }
            }
        }
    }
}

/**
 * One package type as a chip. The chosen one is filled with the accent tint, so a shortened list
 * always explains itself.
 */
@Composable
private fun TypeChip(type: PackageType, selected: Boolean, onClick: () -> Unit) {
    val p = iosColors
    val accent = MaterialTheme.colorScheme.primary
    val source = remember { MutableInteractionSource() }
    val fill by animateColorAsState(
        // Unselected: a faint fill in dark mode; a white pill like the cards in light mode.
        if (selected) accent.copy(alpha = if (p.dark) 0.18f else 0.12f) else if (p.dark) p.tertiaryFill else p.cell,
        tween(180),
        label = "chipFill",
    )
    val content by animateColorAsState(if (selected) accent else p.secondaryLabel, tween(180), label = "chipContent")
    Row(
        Modifier
            .height(34.dp)
            .pressScale(source, 0.94f)
            .clip(CircleShape)
            .background(fill)
            .border(1.dp, if (selected) accent.copy(alpha = 0.35f) else p.separator, CircleShape)
            .selectable(selected, interactionSource = source, indication = null, role = Role.RadioButton, onClick = onClick)
            .padding(start = 10.dp, end = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            when (type) {
                PackageType.ALL -> Icons.Rounded.Apps
                PackageType.SPLIT -> Icons.Rounded.Layers
                PackageType.SINGLE -> Icons.Rounded.Android
            },
            contentDescription = null,
            tint = content,
            modifier = Modifier.size(16.dp),
        )
        Spacer(Modifier.width(6.dp))
        Text(
            if (type == PackageType.ALL) "All" else type.label,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = if (selected) accent else p.label,
            maxLines = 1,
        )
    }
}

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

/** A small glass capsule centred above the search field, clearly apart from the rows' buttons. */
@Composable
private fun ScrollTopButton(onClick: () -> Unit) {
    val source = remember { MutableInteractionSource() }
    Row(
        Modifier
            .height(38.dp)
            .pressScale(source, 0.9f)
            .glass(CircleShape)
            .clickable(source, indication = null, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = "Scroll to top" }
            .padding(start = 12.dp, end = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Rounded.ArrowUpward, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(17.dp))
        Spacer(Modifier.width(6.dp))
        Text("Top", style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun TipCard(onDismiss: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier
            .fillMaxWidth()
            .clip(GroupShape)
            .background(cellColor())
            .border(1.dp, iosColors.separator, GroupShape)
            .padding(start = 16.dp, top = 14.dp, bottom = 14.dp, end = 12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        IconTile(Icons.Rounded.TouchApp, MaterialTheme.colorScheme.primary, size = 34.dp)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text("Quick Tips", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(2.dp))
            Text(
                "Tap an app to see details, swipe it right to share, or touch and hold to select several.",
                style = MaterialTheme.typography.bodySmall,
                color = iosColors.secondaryLabel,
            )
        }
        Spacer(Modifier.width(8.dp))
        CloseButton(onDismiss, description = "Dismiss tip")
    }
}

/** A round button at the end of the type chips that opens the sort menu. */
@Composable
private fun SortButton(sortBy: SortBy, ascending: Boolean, onSort: (SortBy) -> Unit) {
    val p = iosColors
    val accent = MaterialTheme.colorScheme.primary
    var open by remember { mutableStateOf(false) }
    val source = remember { MutableInteractionSource() }
    Box {
        Box(
            Modifier
                .size(34.dp)
                .pressScale(source, 0.9f)
                .clip(CircleShape)
                .background(if (p.dark) p.tertiaryFill else p.cell)
                .border(1.dp, p.separator, CircleShape)
                .clickable(source, indication = null, role = Role.Button, onClickLabel = "Sort") { open = true }
                .semantics { contentDescription = "Sort, ${sortBy.label}, ${directionLabel(sortBy, ascending)}" },
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.AutoMirrored.Rounded.Sort, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
        }
        // The shared menu panel, so it matches the type menu and every other menu in the app.
        IosMenu(
            open,
            onDismiss = { open = false },
            title = "Sort By",
            footer = "Choose the current sort again to reverse it.",
            width = 260.dp,
        ) {
            SortBy.entries.forEachIndexed { i, option ->
                val active = option == sortBy
                if (i > 0) Box(Modifier.padding(start = 46.dp).fillMaxWidth().height(0.5.dp).background(p.separator))
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable(role = Role.RadioButton) {
                            onSort(option)
                            open = false
                        }
                        .semantics { this.selected = active }
                        .padding(horizontal = 16.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // iOS menus mark the current choice with a leading checkmark.
                    Box(Modifier.width(30.dp)) {
                        if (active) Icon(Icons.Rounded.Check, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                    }
                    Column(Modifier.weight(1f)) {
                        Text(option.label, style = MaterialTheme.typography.bodyLarge)
                        if (active) {
                            Text(directionLabel(option, ascending), style = MaterialTheme.typography.bodySmall, color = p.secondaryLabel)
                        }
                    }
                    if (active) {
                        Icon(
                            if (ascending) Icons.Rounded.ArrowUpward else Icons.Rounded.ArrowDownward,
                            contentDescription = directionLabel(option, ascending),
                            tint = accent,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                    Icon(
                        option.icon(),
                        contentDescription = null,
                        tint = if (active) accent else p.tertiaryLabel,
                        modifier = Modifier.size(19.dp),
                    )
                }
            }
        }
    }
}

private fun SortBy.icon(): ImageVector = when (this) {
    SortBy.NAME -> Icons.Rounded.SortByAlpha
    SortBy.SIZE -> Icons.Rounded.Storage
    SortBy.INSTALLED -> Icons.Rounded.Event
    SortBy.UPDATED -> Icons.Rounded.Update
}

private fun directionLabel(sortBy: SortBy, ascending: Boolean): String = when (sortBy) {
    SortBy.NAME -> if (ascending) "A to Z" else "Z to A"
    SortBy.SIZE -> if (ascending) "Smallest first" else "Largest first"
    SortBy.INSTALLED, SortBy.UPDATED -> if (ascending) "Oldest first" else "Newest first"
}

/**
 * One app: a row of the inset grouped list (outer corners rounded, hairline divider under the text).
 * Swipe right to share, like an iOS leading swipe action. Only rightward drags are claimed, so a
 * leftward swipe still moves the pager to the next tab and vertical drags still scroll the list.
 * In selection mode, iOS edit-mode circles slide in on the left.
 */
@Composable
private fun AppRow(
    app: AppInfo,
    first: Boolean,
    last: Boolean,
    selected: Boolean,
    /** Auto-backup is on: a small green arrow after the version, as in Settings. */
    autoBackup: Boolean,
    selectionMode: Boolean,
    query: String,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onQuickExtract: () -> Unit,
    onShare: () -> Unit,
    sortBy: SortBy,
    modifier: Modifier = Modifier,
) {
    val p = iosColors
    val colors = MaterialTheme.colorScheme
    val density = LocalDensity.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val thresholdPx = with(density) { SwipeThreshold.toPx() }
    var dragX by remember { mutableFloatStateOf(0f) }
    val swiping by remember { derivedStateOf { dragX > 0.5f } }
    val armed by remember { derivedStateOf { dragX >= thresholdPx } }
    val currentOnShare by rememberUpdatedState(onShare)

    val cell = cellColor()
    val selectedTint = colors.primary.copy(alpha = if (p.dark) 0.22f else 0.10f)
    val titleHighlight = colors.primary.copy(alpha = 0.18f)
    val separator = p.separator
    val shape = groupItemShape(first, last)

    Box(modifier.clip(shape).groupEdge(first, last, separator)) {
        if (swiping) {
            Row(
                Modifier
                    .matchParentSize()
                    .background(if (armed) colors.primary else colors.primary.copy(alpha = 0.75f))
                    .padding(start = 22.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    Icons.Rounded.Share,
                    contentDescription = null,
                    tint = colors.onPrimary,
                    modifier = Modifier
                        .size(22.dp)
                        .graphicsLayer {
                            val s = (dragX / thresholdPx).coerceIn(0.6f, 1.1f)
                            scaleX = s
                            scaleY = s
                        },
                )
                Spacer(Modifier.width(8.dp))
                Text("Share", style = MaterialTheme.typography.labelLarge, color = colors.onPrimary)
            }
        }
        Row(
            Modifier
                .fillMaxWidth()
                .graphicsLayer { translationX = dragX }
                .background(cell)
                .then(if (selected) Modifier.background(selectedTint) else Modifier)
                .drawBehind {
                    if (!first) {
                        val x = (if (selectionMode) RowTextInset + 36.dp else RowTextInset).toPx()
                        drawRect(separator, topLeft = Offset(x, 0f), size = Size(size.width - x, 0.5.dp.toPx()))
                    }
                }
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
                .padding(start = 16.dp, end = 14.dp, top = 11.dp, bottom = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (selectionMode) {
                SelectCircle(selected)
                Spacer(Modifier.width(12.dp))
            }
            AppIcon(app.packageName, app.iconKey, 44.dp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                RowText(app.label, query, titleHighlight, RowTitleStyle, p.label)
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
                        "${versionLabel(app).take(18)}  ·  $detail"
                    }
                    RowText(
                        subtitle,
                        if (packageHit) query else "",
                        titleHighlight,
                        MaterialTheme.typography.bodySmall,
                        p.secondaryLabel,
                        Modifier.weight(1f, fill = false),
                    )
                    if (autoBackup) {
                        Spacer(Modifier.width(5.dp))
                        Icon(
                            Icons.Rounded.Autorenew,
                            contentDescription = "Auto-backup on",
                            tint = p.green,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                    // Only split apps are tagged; a plain APK is the norm and needs no label.
                    if (app.isSplit) {
                        Spacer(Modifier.width(6.dp))
                        FormatTag(packageFormat(app))
                    }
                }
            }
            if (!selectionMode) {
                Spacer(Modifier.width(10.dp))
                PillButton(
                    "",
                    onClick = onQuickExtract,
                    icon = Icons.Rounded.Download,
                    modifier = Modifier.semantics { contentDescription = "Extract ${app.label}" },
                )
            }
        }
    }
}

private val RowTitleStyle = AppTypography.bodyLarge.copy(fontWeight = FontWeight.Medium)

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
    val colors = MaterialTheme.colorScheme
    val p = iosColors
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

    val idleColor = p.label.copy(alpha = 0.35f)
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
                        if (dragging) colors.primary else idleColor,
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
                    .glass(CircleShape)
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    lastLabel,
                    style = if (sortBy == SortBy.NAME) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.labelLarge,
                    color = colors.primary,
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

/** The iOS edit-mode selection circle. */
@Composable
private fun SelectCircle(selected: Boolean) {
    val colors = MaterialTheme.colorScheme
    val p = iosColors
    Box(
        Modifier
            .size(24.dp)
            .clip(CircleShape)
            .then(
                if (selected) Modifier.background(colors.primary)
                else Modifier.border(1.5.dp, p.tertiaryLabel, CircleShape),
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (selected) Icon(Icons.Rounded.Check, contentDescription = null, tint = colors.onPrimary, modifier = Modifier.size(16.dp))
    }
}
