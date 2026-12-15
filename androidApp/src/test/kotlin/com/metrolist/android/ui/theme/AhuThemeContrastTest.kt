package com.metrolist.android.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.metrolist.shared.settings.ThemeMode
import org.junit.Assert.assertTrue
import org.junit.Test

/** WCAG contrast of the colour pairs that carry text and controls, for every flat theme. */
class AhuThemeContrastTest {
    private val flatModes =
        ThemeMode.entries.filterNot { it in setOf(ThemeMode.LIGHT, ThemeMode.DARK, ThemeMode.AUTO, ThemeMode.PURE_BLACK) }

    private fun ratio(
        a: Color,
        b: Color,
    ): Double {
        val l1 = a.luminance().toDouble() + 0.05
        val l2 = b.luminance().toDouble() + 0.05
        return maxOf(l1, l2) / minOf(l1, l2)
    }

    private data class Rule(
        val name: String,
        val minimum: Double,
        val pair: (AhuTokens) -> Pair<Color, Color>,
    )

    private val rules =
        listOf(
            Rule("text on background", TEXT) { it.text to it.background },
            Rule("text on layer 1", TEXT) { it.text to it.layer01 },
            Rule("text on layer 2", TEXT) { it.text to it.layer02 },
            Rule("secondary text on background", TEXT) { it.textSecondary to it.background },
            Rule("secondary text on layer 1", TEXT) { it.textSecondary to it.layer01 },
            Rule("text on the accent", TEXT) { it.onAccent to it.accent },
            Rule("accent on background", GRAPHIC) { it.accent to it.background },
            Rule("error on background", GRAPHIC) { it.error to it.background },
            // Ruled lines only separate rows; they are exempt from the 3:1 rule for controls, but must not vanish.
            Rule("border on background", LINE) { it.borderStrong to it.background },
        )

    /** Pairs that fall short today; each entry keeps a floor so that they cannot get worse unnoticed. */
    private val knownShortfalls: Map<Pair<ThemeMode, String>, Double> = emptyMap()

    @Test
    fun everyFlatThemeKeepsItsTextAndControlsReadable() {
        val failures = mutableListOf<String>()
        for (mode in flatModes) {
            val tokens = flatTokens(mode)
            for (rule in rules) {
                val (foreground, background) = rule.pair(tokens)
                val measured = ratio(foreground, background)
                val floor = knownShortfalls[mode to rule.name] ?: rule.minimum
                if (measured < floor) {
                    failures += "$mode: ${rule.name} is %.2f:1, needs %.1f:1".format(measured, floor)
                }
            }
        }
        assertTrue("Contrast below the limit:\n" + failures.joinToString("\n"), failures.isEmpty())
    }

    private companion object {
        const val TEXT = 4.5
        const val GRAPHIC = 3.0
        const val LINE = 1.5
    }
}
