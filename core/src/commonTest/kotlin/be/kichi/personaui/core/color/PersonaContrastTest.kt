package be.kichi.personaui.core.color

import androidx.compose.ui.graphics.Color
import io.kotest.assertions.withClue
import io.kotest.matchers.doubles.shouldBeGreaterThanOrEqual
import io.kotest.matchers.shouldBe
import kotlin.math.pow
import kotlin.test.Test

internal class PersonaContrastTest {

    @Test
    fun `all built-in palettes meet WCAG AA 4_5 contrast for foreground and background roles`() {
        PersonaPalettePreset.entries.forEach { preset ->
            val colors = preset.toColors()
            val pairs = listOf(
                "ink on surfacePaper" to (colors.ink to colors.surfacePaper),
                "onPaperMuted on surfacePaper" to (colors.onPaperMuted to colors.surfacePaper),
                "onDark on canvas" to (colors.onDark to colors.canvas),
                "onDark on canvasElevated" to (colors.onDark to colors.canvasElevated),
                "onDark on surfaceDark" to (colors.onDark to colors.surfaceDark),
                "onDarkMuted on canvas" to (colors.onDarkMuted to colors.canvas),
                "onDarkMuted on canvasElevated" to (colors.onDarkMuted to colors.canvasElevated),
                "onDarkMuted on surfaceDark" to (colors.onDarkMuted to colors.surfaceDark),
                "onAccentPrimary on accentPrimary" to (colors.onAccentPrimary to colors.accentPrimary),
                "onAccentSecondary on accentSecondary" to (colors.onAccentSecondary to colors.accentSecondary),
                "onPositive on positive" to (colors.onPositive to colors.positive),
                "positive on surfacePaper" to (colors.positive to colors.surfacePaper),
                "onDanger on danger" to (colors.onDanger to colors.danger),
                "danger on surfacePaper" to (colors.danger to colors.surfacePaper),
            )

            pairs.forEach { (label, pair) ->
                val ratio = wcagContrastRatio(pair.first, pair.second)
                withClue("${preset.name} — $label contrast ratio was $ratio") {
                    ratio shouldBeGreaterThanOrEqual 4.5
                }
            }
        }
    }

    @Test
    fun `lerp returns exact endpoints and smoothly interpolates midpoint`() {
        val start = PersonaPalettes.PhantomCrimson
        val end = PersonaPalettes.VelvetBlue

        lerp(start, end, 0f) shouldBe start
        lerp(start, end, 1f) shouldBe end

        val mid = lerp(start, end, 0.5f)
        mid.accentPrimary shouldBe androidx.compose.ui.graphics.lerp(start.accentPrimary, end.accentPrimary, 0.5f)
        mid.chartSeries.size shouldBe maxOf(start.chartSeries.size, end.chartSeries.size)
    }

    private fun wcagContrastRatio(foreground: Color, background: Color): Double {
        val l1 = relativeLuminance(foreground)
        val l2 = relativeLuminance(background)
        val lighter = maxOf(l1, l2)
        val darker = minOf(l1, l2)
        return (lighter + 0.05) / (darker + 0.05)
    }

    private fun relativeLuminance(color: Color): Double {
        fun linearize(channel: Float): Double {
            val c = channel.toDouble()
            return if (c <= 0.03928) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * linearize(color.red) +
            0.7152 * linearize(color.green) +
            0.0722 * linearize(color.blue)
    }
}
