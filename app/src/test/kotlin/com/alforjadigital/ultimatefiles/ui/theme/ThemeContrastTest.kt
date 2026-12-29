package com.alforjadigital.ultimatefiles.ui.theme

import com.alforjadigital.ultimatefiles.ui.browser.tileColor
import com.alforjadigital.ultimatefiles.core.util.FileKind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.alforjadigital.ultimatefiles.core.model.AccentColor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Text must keep at least 4.5:1 against what it sits on, whatever accent is chosen. */
class ThemeContrastTest {
    private fun contrast(a: Color, b: Color): Float {
        val (low, high) = listOf(a.luminance(), b.luminance()).sorted()
        return (high + 0.05f) / (low + 0.05f)
    }

    @Test
    fun `white icons are readable on every file tile`() {
        FileKind.entries.mapNotNull { it.tileColor() }.forEach { assertTrue("$it", contrast(Color.White, it) >= 4.5f) }
    }

    @Test
    fun `every accent keeps text readable in light and dark`() {
        for (accent in AccentColor.entries) {
            for (dark in listOf(false, true)) {
                val scheme = appColorScheme(accent, dark)
                val header = topBarColors(scheme, dark)
                val pairs = mapOf(
                    "button" to (scheme.onPrimary to scheme.primary),
                    "accent text" to (scheme.primary to scheme.surface),
                    "accent text on a card" to (scheme.primary to scheme.surfaceContainer),
                    "accent text on a dialog" to (scheme.primary to scheme.surfaceContainerHigh),
                    "selected row" to (scheme.onSecondaryContainer to scheme.secondaryContainer),
                    "header" to (header.content to header.container),
                )
                pairs.forEach { (name, pair) ->
                    val ratio = contrast(pair.first, pair.second)
                    assertTrue("$accent dark=$dark $name is $ratio", ratio >= 4.5f)
                }
            }
        }
    }

    @Test
    fun `every panel colour keeps text readable, dimmed for AMOLED too`() {
        for (accent in AccentColor.entries) {
            for (dark in listOf(false, true)) {
                val tones = panelTones(accent, dark)
                (if (dark) tones + tones.map { it.dimmed() } else tones).forEachIndexed { index, tone ->
                    assertTrue("$accent dark=$dark tone $index", contrast(tone.onContainer, tone.container) >= 4.5f)
                    assertTrue("$accent dark=$dark selected $index", contrast(tone.onStrong, tone.strong) >= 4.5f)
                }
                assertEquals(tones.size, tones.distinct().size)
            }
        }
    }

    @Test
    fun `panels keep their own colour and only repeat one when all are taken`() {
        assertEquals(listOf(0, 1), assignTones(listOf(0, 1), 5))
        assertEquals(listOf(1, 3), assignTones(listOf(1, 3), 5))
        // Panel 5 would share the colour of panel 0.
        assertEquals(listOf(0, 1), assignTones(listOf(0, 5), 5))
        assertEquals(5, assignTones((0..6).toList(), 5).distinct().size)
    }
}
