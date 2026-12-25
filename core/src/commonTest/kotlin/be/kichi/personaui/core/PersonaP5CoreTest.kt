package be.kichi.personaui.core

import androidx.compose.ui.geometry.Size
import be.kichi.personaui.core.motion.SlashFrameCount
import be.kichi.personaui.core.motion.computeSelectionSlashVertices
import be.kichi.personaui.core.primitive.PersonaRansomStyle
import be.kichi.personaui.core.primitive.RansomTileVariant
import be.kichi.personaui.core.primitive.computeRansomGlyphSpecs
import be.kichi.personaui.core.shape.computeStarburstVertices
import be.kichi.personaui.core.shape.computeSteppedPanelVertices
import be.kichi.personaui.core.texture.PersonaSplatterZone
import be.kichi.personaui.core.texture.computeInkSplatterDots
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.floats.shouldBeGreaterThanOrEqual
import io.kotest.matchers.floats.shouldBeLessThanOrEqual
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import kotlin.test.Test

internal class PersonaP5CoreTest {

    @Test
    fun `ransom glyph computation is deterministic and respects explicit highlight index`() {
        val first = computeRansomGlyphSpecs(
            text = "PERSONA",
            style = PersonaRansomStyle.CommandHighlight,
            seed = 42,
            highlightIndex = 4,
        )
        val second = computeRansomGlyphSpecs(
            text = "PERSONA",
            style = PersonaRansomStyle.CommandHighlight,
            seed = 42,
            highlightIndex = 4,
        )

        first shouldBe second
        first shouldHaveSize 7
        first[4].tileVariant shouldBe RansomTileVariant.InkOnPaper
        first[0].tileVariant shouldBe RansomTileVariant.None
    }

    @Test
    fun `ransom glyph computation preserves whitespace with zero rotation`() {
        val specs = computeRansomGlyphSpecs(
            text = "1 MORE",
            style = PersonaRansomStyle.Impact,
            seed = 7,
        )

        specs shouldHaveSize 6
        specs[1].char shouldBe ' '
        specs[1].rotationDegrees shouldBe 0f
        specs[1].tileVariant shouldBe RansomTileVariant.None
        specs[0].scale shouldBeGreaterThanOrEqual 1.25f
    }

    @Test
    fun `starburst vertices stay strictly inside container bounds and match point count`() {
        val width = 200f
        val height = 140f
        val vertices = computeStarburstVertices(
            width = width,
            height = height,
            points = 12,
            innerRadiusRatio = 0.65f,
            rotationDegrees = -10f,
            jitterFraction = 0.12f,
            seed = 99,
        )

        vertices shouldHaveSize 24
        vertices.forEach { pt ->
            pt.x shouldBeGreaterThanOrEqual 0f
            pt.x shouldBeLessThanOrEqual width
            pt.y shouldBeGreaterThanOrEqual 0f
            pt.y shouldBeLessThanOrEqual height
        }
        computeStarburstVertices(0f, height, 12, 0.65f, 0f, 0f, 1) shouldHaveSize 0
    }

    @Test
    fun `stepped panel mirrors horizontally in RTL`() {
        val width = 300f
        val height = 180f
        val fractions = listOf(0.84f, 1.0f, 0.90f)

        val ltr = computeSteppedPanelVertices(width, height, fractions, 6f, 6f, 10f, 3f, isRtl = false)
        val rtl = computeSteppedPanelVertices(width, height, fractions, 6f, 6f, 10f, 3f, isRtl = true)

        ltr.size shouldBe rtl.size
        ltr.zip(rtl).forEach { (l, r) ->
            r.x shouldBe (width - l.x)
            r.y shouldBe l.y
        }
    }

    @Test
    fun `ink splatter dots are deterministic and bounded inside canvas`() {
        val width = 360f
        val height = 640f
        val first = computeInkSplatterDots(width, height, 18, 6f, PersonaSplatterZone.Corners, seed = 13)
        val second = computeInkSplatterDots(width, height, 18, 6f, PersonaSplatterZone.Corners, seed = 13)

        first shouldBe second
        first shouldHaveSize 18
        first.forEach { dot ->
            dot.x shouldBeGreaterThanOrEqual 0f
            dot.x shouldBeLessThanOrEqual width
            dot.y shouldBeGreaterThanOrEqual 0f
            dot.y shouldBeLessThanOrEqual height
        }
    }

    @Test
    fun `selection slash frames produce distinct non-empty quads across stepped cycle`() {
        val size = Size(240f, 52f)
        val frames = (0 until SlashFrameCount).map { frame ->
            computeSelectionSlashVertices(size, overhangPx = 12f, frameIndex = frame)
        }

        frames.forEach { f ->
            f.primary shouldHaveSize 4
            f.secondary shouldHaveSize 4
        }
        frames[0].primary shouldNotBe frames[1].primary
        frames[1].secondary shouldNotBe frames[2].secondary
    }
}
