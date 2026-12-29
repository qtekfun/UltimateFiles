package com.alforjadigital.ultimatefiles.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import com.alforjadigital.ultimatefiles.core.model.AccentColor

/** The colour of one panel: its tab and folder take [container], the items selected in it [strong]. */
@Immutable
data class PanelTone(val container: Color, val onContainer: Color, val strong: Color, val onStrong: Color) {
    /** For the AMOLED theme: closer to black, so that a panel does not light up the whole screen. */
    fun dimmed(): PanelTone = copy(container = lerp(container, Color.Black, 0.45f))
}

private enum class Hue(val light: PanelTone, val dark: PanelTone) {
    GREEN(
        PanelTone(Color(0xFFA7F0CF), Color(0xFF00382A), Color(0xFF0F5C47), Color.White),
        PanelTone(Color(0xFF1B6650), Color(0xFFD6FAE9), Color(0xFF8DE4BF), Color(0xFF00382A)),
    ),
    CYAN(
        PanelTone(Color(0xFFA3E9F1), Color(0xFF00363D), Color(0xFF006570), Color.White),
        PanelTone(Color(0xFF0B5C66), Color(0xFFC4F3F9), Color(0xFF4DD0E1), Color(0xFF00363D)),
    ),
    BLUE(
        PanelTone(Color(0xFFBBD5FF), Color(0xFF0A2A52), Color(0xFF1E5AA8), Color.White),
        PanelTone(Color(0xFF1F4F8F), Color(0xFFD6E3FF), Color(0xFFA8C8FF), Color(0xFF08305F)),
    ),
    PURPLE(
        PanelTone(Color(0xFFDEC8FB), Color(0xFF2A1048), Color(0xFF6A3FA0), Color.White),
        PanelTone(Color(0xFF573687), Color(0xFFEEDCFF), Color(0xFFD3B8F5), Color(0xFF3A1C66)),
    ),
    SLATE(
        PanelTone(Color(0xFFC9D8DF), Color(0xFF101D23), Color(0xFF37474F), Color.White),
        PanelTone(Color(0xFF3F525B), Color(0xFFD6E4EB), Color(0xFFB0BEC5), Color(0xFF1C2A31)),
    ),
    AMBER(
        PanelTone(Color(0xFFFFD98A), Color(0xFF3F2A00), Color(0xFF7A5200), Color.White),
        PanelTone(Color(0xFF6B4900), Color(0xFFFFE6B8), Color(0xFFFFCF73), Color(0xFF3F2A00)),
    ),
    ROSE(
        PanelTone(Color(0xFFFFC9CF), Color(0xFF4A0E17), Color(0xFF9C2F40), Color.White),
        PanelTone(Color(0xFF7A2C39), Color(0xFFFFDADE), Color(0xFFFFB2BC), Color(0xFF561220)),
    ),
}

private const val TONE_COUNT = 5

/** The colours panels are told apart by: the accent for the first one, then others that do not look like it. */
fun panelTones(accent: AccentColor, dark: Boolean): List<PanelTone> {
    val first = Hue.valueOf(accent.name)
    return (listOf(first) + listOf(Hue.AMBER, Hue.PURPLE, Hue.ROSE, Hue.BLUE, Hue.GREEN))
        .distinct()
        .take(TONE_COUNT)
        .map { if (dark) it.dark else it.light }
}

/**
 * Which of [toneCount] colours each open panel gets. A panel keeps the one its id points to, unless a panel before it
 * already has it; colours only repeat once all are in use.
 */
fun assignTones(panelIds: List<Int>, toneCount: Int): List<Int> {
    val used = mutableSetOf<Int>()
    return panelIds.map { id ->
        val own = id.mod(toneCount)
        val tone = if (own in used) (0 until toneCount).firstOrNull { it !in used } ?: own else own
        tone.also(used::add)
    }
}

val LocalPanelTones = staticCompositionLocalOf { panelTones(AccentColor.GREEN, dark = false) }

/** The colour of the panel this is drawn in; outside the panels, that of the accent. */
val LocalPanelTone = staticCompositionLocalOf { panelTones(AccentColor.GREEN, dark = false).first() }
