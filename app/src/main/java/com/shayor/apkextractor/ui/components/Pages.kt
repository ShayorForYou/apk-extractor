package com.shayor.apkextractor.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shayor.apkextractor.ui.theme.FrostPalette
import com.shayor.apkextractor.ui.theme.FrostShapes
import com.shayor.apkextractor.ui.theme.FrostType
import com.shayor.apkextractor.ui.theme.frost

/*
 * What the pages share: a header, and glass panels whose name sits in a pill on their top edge.
 */

/** Margin of a panel, the space inside it, and how far its name reaches above its edge. */
val PanelMargin = 14.dp
val PanelPadding = 12.dp
val PillHalf = 22.dp

/** The gap between two rows on the same panel. */
val RowGap = 8.dp

/** The page's icon and name on the left, with an optional quiet line [under] the name; its [actions], if any, across from them. */
@Composable
fun PageHeader(title: String, icon: @Composable () -> Unit, under: String? = null, actions: @Composable RowScope.() -> Unit = {}) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(start = 4.dp, end = 4.dp, top = 6.dp, bottom = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        icon()
        Column(Modifier.weight(1f)) {
            FrostText(title, Modifier.semantics { heading() }, FrostType.Title.copy(fontSize = 24.sp, lineHeight = 30.sp))
            if (under != null) FrostText(under, style = FrostType.Label, color = frost.muted)
        }
        actions()
    }
}

@Composable
fun PageHeader(title: String, icon: String, actions: @Composable RowScope.() -> Unit = {}) =
    PageHeader(title, { InkTile { Glyph(icon, size = 20.dp, color = frost.accentOnInk, weight = 1.5.dp) } }, actions = actions)

/** A black tile, the base of the app's mark and of the page icons. */
@Composable
fun InkTile(size: Dp = 36.dp, content: @Composable () -> Unit) {
    val p = frost
    Box(Modifier.size(size).frostTile(p, RoundedCornerShape(size / 3), p.ink), Alignment.Center) { content() }
}

/** The app's mark: an arrow lifting out of a tray. */
@Composable
fun Mark(size: Dp = 36.dp) = InkTile(size) {
    val p = frost
    val glyph = size * 0.56f
    val weight = size * 0.047f
    Glyph(MarkTray, size = glyph, color = p.onInk, weight = weight)
    Glyph(MarkArrow, size = glyph, color = p.accentOnInk, weight = weight)
}

const val MarkTray = "M5 13.5V16A3.5 3.5 0 0 0 8.5 19.5H15.5A3.5 3.5 0 0 0 19 16V13.5"
const val MarkArrow = "M12 14V5M8.5 8.5L12 5L15.5 8.5"

/** A panel with its [title] in a pill on the top edge. */
@Composable
fun FrostSection(title: String, modifier: Modifier = Modifier, top: Dp = 14.dp, content: @Composable ColumnScope.() -> Unit) {
    val p = frost
    Box(modifier.fillMaxWidth().padding(top = top)) {
        Column(
            Modifier.padding(top = 15.dp).fillMaxWidth().frostPanel(p, FrostShapes.Panel).clip(FrostShapes.Panel).padding(top = 22.dp, bottom = 8.dp),
            content = content,
        )
        FrostPill(Modifier.align(Alignment.TopCenter)) { PillTitle(title) }
    }
}

@Composable
fun PillTitle(text: String) = FrostText(text, Modifier.semantics { heading() }, FrostType.Meta)

/** A quiet line of help under a panel. */
@Composable
fun FrostFootnote(text: String, modifier: Modifier = Modifier) =
    FrostText(text, modifier.fillMaxWidth().padding(start = 18.dp, end = 18.dp, top = 10.dp), FrostType.Meta, frost.muted, maxLines = 4)

/** Content types of the items that open and close a panel in a lazy list; see [frostSections]. */
const val PanelHead = "head"
const val PanelTail = "tail"

/** Where a row sits inside a panel of a lazy list. */
fun Modifier.rowPlace() = padding(start = PanelPadding, end = PanelPadding, bottom = RowGap)

/** The pill that opens a panel in a lazy list; the panel's edge runs through its middle. */
@Composable
fun PanelHeadPill(modifier: Modifier = Modifier, content: @Composable () -> Unit) =
    Box(modifier.fillMaxWidth().padding(top = 2.dp).heightIn(min = PillHalf * 2), Alignment.Center) { content() }

/**
 * The glass panels behind a list's rows. Each runs from the middle of its [PanelHead] item to the
 * end of its [PanelTail] item, is drawn in one piece, and only as far as the screen reaches.
 * [firstHead] is the index of the first head.
 */
fun Modifier.frostSections(p: FrostPalette, list: LazyListState, firstHead: Int): Modifier = drawBehind {
    val info = list.layoutInfo
    val items = info.visibleItemsInfo
    val first = items.firstOrNull() ?: return@drawBehind
    val beyond = 80.dp.toPx()
    val start = info.beforeContentPadding
    // Past the first head, the topmost row belongs to a panel that starts above the screen.
    var top: Float? = if (first.index > firstHead) -beyond else null
    for (item in items) {
        when (item.contentType) {
            PanelHead -> top = start + item.offset + 2.dp.toPx() + PillHalf.toPx()
            PanelTail -> {
                top?.let { panel(p, it, (start + item.offset + item.size).toFloat()) }
                top = null
            }
        }
    }
    top?.let { panel(p, it, size.height + beyond) }
}

private fun DrawScope.panel(p: FrostPalette, top: Float, bottom: Float) {
    if (bottom <= top) return
    val left = PanelMargin.toPx()
    val area = Size(size.width - 2 * left, bottom - top)
    val path = Path().apply { addOutline(FrostShapes.Panel.createOutline(area, layoutDirection, this@panel)) }
    val end = Offset(area.width, area.height)
    translate(left, top) {
        drawPath(path, frostFill(p, end))
        drawPath(path, frostRim(p, end), style = Stroke(1.dp.toPx()))
    }
}
