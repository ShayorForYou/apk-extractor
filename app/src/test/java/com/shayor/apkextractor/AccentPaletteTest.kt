package com.shayor.apkextractor

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import com.shayor.apkextractor.ui.theme.AccentPairs
import com.shayor.apkextractor.ui.theme.contrast
import com.shayor.apkextractor.ui.theme.frostPalette
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AccentPaletteTest {
    private val extremes = listOf(0xFFFFFFFF, 0xFF000000, 0xFFFFFF66, 0xFFFFFF00, 0xFF00FF00, 0xFF0000FF, 0xFFFF0000, 0xFF808080).map { Color(it) }
    /** Single colours earlier versions offered; people may still have them. */
    private val singles = listOf(
        0xFF5862B0, 0xFF3E7CB1, 0xFF2F8A8A, 0xFF5E8A66, 0xFFB07A2A, 0xFFB5654A, 0xFFB4577A, 0xFF8566B8, 0xFF5B6B7C,
    ).map { Color(it) }
    private val choices: List<Pair<Color, Color?>> =
        AccentPairs.map { it.first to it.second } +
            singles.map { it to null } +
            extremes.flatMap { a -> extremes.map { b -> a to b } + (a to null) }

    @Test
    fun textAndIconsStayReadableWithAnyColors() {
        for ((a, b) in choices) for (dark in listOf(false, true)) for (black in listOf(false, true)) {
            val p = frostPalette(dark, black, a, b)
            val where = "$a + $b, dark=$dark, pureBlack=$black"
            assertTrue("small text: $where", contrast(p.link, p.base[1]) >= 4.5f)
            assertTrue("tags: $where", contrast(p.tagText, p.tagFill.compositeOver(p.base[1])) >= 4.5f)
            assertTrue("chip text: $where", contrast(p.onAccent, p.accent) >= 4.5f)
            assertTrue("icons on buttons: $where", contrast(p.accentOnInk, p.ink) >= 4.5f)
            assertTrue("lines: $where", contrast(p.accentLine, p.base[1]) >= 1.85f)
        }
    }

    @Test
    fun eachColorOfAPairHasItsOwnRole() {
        val (_, teal, coral) = AccentPairs[1]
        val pair = frostPalette(dark = false, pureBlack = false, teal, coral)
        assertEquals(frostPalette(dark = false, pureBlack = false, teal).link, pair.link)
        assertEquals(frostPalette(dark = false, pureBlack = false, coral).accent, pair.accent)
    }

    @Test
    fun secondColorAloneChangesNothing() {
        assertEquals(frostPalette(dark = true, pureBlack = false, null), frostPalette(dark = true, pureBlack = false, null, Color.Red))
    }
}
