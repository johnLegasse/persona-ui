package be.kichi.personaui.core.shape

import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import be.kichi.personaui.core.motion.SafeEaseOutBack
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.floats.plusOrMinus
import io.kotest.matchers.floats.shouldBeGreaterThanOrEqual
import io.kotest.matchers.floats.shouldBeLessThanOrEqual
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import kotlin.test.Test

internal class CutoutGeometryTest {

    private val density = Density(density = 1f, fontScale = 1f)

    @Test
    fun `safeContentInsets computes maximum offset per edge`() {
        val spec = CutoutSpec(
            topStartOffsetY = 10.dp,
            topEndOffsetY = 4.dp,
            bottomStartOffsetY = 2.dp,
            bottomEndOffsetY = 8.dp,
            topStartOffsetX = 6.dp,
            topEndOffsetX = 12.dp,
            bottomStartOffsetX = 9.dp,
            bottomEndOffsetX = 3.dp,
        )

        val insets = spec.safeContentInsets()
        insets.calculateStartPadding(LayoutDirection.Ltr) shouldBe 9.dp
        insets.calculateTopPadding() shouldBe 10.dp
        insets.calculateEndPadding(LayoutDirection.Ltr) shouldBe 12.dp
        insets.calculateBottomPadding() shouldBe 8.dp
    }

    @Test
    fun `toPolygonVertices clamps large offsets so tiny containers never self-intersect`() {
        val extreme = CutoutSpec(
            topStartOffsetY = 200.dp,
            topEndOffsetY = 200.dp,
            bottomStartOffsetY = 200.dp,
            bottomEndOffsetY = 200.dp,
            topStartOffsetX = 200.dp,
            topEndOffsetX = 200.dp,
            bottomStartOffsetX = 200.dp,
            bottomEndOffsetX = 200.dp,
            maxOffsetFraction = 0.35f,
        )

        val vertices = extreme.toPolygonVertices(
            size = Size(width = 100f, height = 40f),
            density = density,
            layoutDirection = LayoutDirection.Ltr,
        )

        vertices shouldHaveSize 4
        // Top-left (35, 14), top-right (65, 14), bottom-right (65, 26), bottom-left (35, 26)
        vertices[0].x shouldBe (35f plusOrMinus 1e-3f)
        vertices[1].x shouldBe (65f plusOrMinus 1e-3f)
        vertices[0].y shouldBe (14f plusOrMinus 1e-3f)
        vertices[3].y shouldBe (26f plusOrMinus 1e-3f)
        // Guarantees strictly positive inner span (non-self-intersecting)
        (vertices[1].x - vertices[0].x) shouldBeGreaterThanOrEqual 30f
        (vertices[3].y - vertices[0].y) shouldBeGreaterThanOrEqual 12f
    }

    @Test
    fun `toPolygonVertices mirrors start and end offsets in RTL`() {
        val spec = CutoutSpec(topStartOffsetY = 12.dp, topEndOffsetY = 0.dp)
        val ltr = spec.toPolygonVertices(Size(200f, 100f), density, LayoutDirection.Ltr)
        val rtl = spec.toPolygonVertices(Size(200f, 100f), density, LayoutDirection.Rtl)

        ltr[0].y shouldBe (12f plusOrMinus 1e-3f)
        ltr[1].y shouldBe (0f plusOrMinus 1e-3f)

        rtl[0].y shouldBe (0f plusOrMinus 1e-3f)
        rtl[1].y shouldBe (12f plusOrMinus 1e-3f)
    }

    @Test
    fun `PersonaJitter is deterministic per seedKey and bounded`() {
        val base = PersonaCutouts.RisingSubtle
        val a1 = PersonaJitter.jitterCutout(base, seedKey = "row-accounts", maxJitterY = 2.dp, maxJitterX = 2.dp)
        val a2 = PersonaJitter.jitterCutout(base, seedKey = "row-accounts", maxJitterY = 2.dp, maxJitterX = 2.dp)
        val b = PersonaJitter.jitterCutout(base, seedKey = "row-settings", maxJitterY = 2.dp, maxJitterX = 2.dp)

        a1 shouldBe a2
        a1 shouldNotBe b
        a1.topStartOffsetY.value shouldBeGreaterThanOrEqual (base.topStartOffsetY.value - 2f)
        a1.topStartOffsetY.value shouldBeLessThanOrEqual (base.topStartOffsetY.value + 2f)

        val angle1 = PersonaJitter.angleDegrees("badge-1", minDegrees = -4f, maxDegrees = 4f)
        val angle2 = PersonaJitter.angleDegrees("badge-1", minDegrees = -4f, maxDegrees = 4f)
        angle1 shouldBe angle2
        angle1 shouldBeGreaterThanOrEqual -4f
        angle1 shouldBeLessThanOrEqual 4f
    }

    @Test
    fun `alternating preset switches cleanly by parity`() {
        PersonaCutouts.alternating(0) shouldBe PersonaCutouts.MenuTileRising
        PersonaCutouts.alternating(1) shouldBe PersonaCutouts.MenuTileFalling
        PersonaCutouts.alternating(2) shouldBe PersonaCutouts.MenuTileRising
    }

    @Test
    fun `SafeEaseOutBack handles boundary and out-of-range fractions without throwing`() {
        SafeEaseOutBack.transform(-0.2f) shouldBe (0f plusOrMinus 1e-3f)
        SafeEaseOutBack.transform(0f) shouldBe (0f plusOrMinus 1e-3f)
        SafeEaseOutBack.transform(1f) shouldBe (1f plusOrMinus 1e-3f)
        SafeEaseOutBack.transform(1.5f) shouldBe (1f plusOrMinus 1e-3f)
    }
}
