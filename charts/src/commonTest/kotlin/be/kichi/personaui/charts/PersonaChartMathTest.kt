package be.kichi.personaui.charts

import androidx.compose.ui.geometry.Offset
import be.kichi.personaui.charts.gauge.computeProgressBarState
import be.kichi.personaui.charts.line.computeLineYBounds
import be.kichi.personaui.charts.line.computeYAxisTicks
import be.kichi.personaui.charts.line.findNearestLinePointIndex
import be.kichi.personaui.charts.line.projectLinePoints
import be.kichi.personaui.charts.pie.PersonaPieSlice
import be.kichi.personaui.charts.pie.computePieSegments
import be.kichi.personaui.charts.pie.findPieSliceAtPoint
import be.kichi.personaui.charts.sparkline.computeSparklinePoints
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.floats.plusOrMinus
import io.kotest.matchers.shouldBe
import kotlin.test.Test

internal class PersonaChartMathTest {

    @Test
    fun `progress bar handles negative normal overflow and non-finite inputs`() {
        computeProgressBarState(-0.3f).let {
            it.visualFraction shouldBe 0f
            it.isOverflow shouldBe false
            it.percentRounded shouldBe 0
        }
        computeProgressBarState(0.76f).let {
            it.visualFraction shouldBe (0.76f plusOrMinus 1e-4f)
            it.isOverflow shouldBe false
            it.percentRounded shouldBe 76
        }
        computeProgressBarState(1.04f).let {
            it.visualFraction shouldBe 1f
            it.isOverflow shouldBe true
            it.percentRounded shouldBe 104
        }
        computeProgressBarState(Float.NaN).visualFraction shouldBe 0f
    }

    @Test
    fun `sparkline projects empty single-point flat and rising series cleanly`() {
        computeSparklinePoints(emptyList(), 100f, 50f).shouldBeEmpty()

        val single = computeSparklinePoints(listOf(42f), 100f, 50f)
        single shouldHaveSize 1
        single[0] shouldBe Offset(50f, 25f)

        val flat = computeSparklinePoints(listOf(10f, 10f, 10f), 100f, 50f)
        flat shouldHaveSize 3
        flat.forEach { it.y shouldBe (25f plusOrMinus 1e-3f) }

        val rising = computeSparklinePoints(listOf(-10f, 0f, 10f), 100f, 50f, padding = 5f)
        rising shouldHaveSize 3
        rising[0] shouldBe Offset(5f, 45f)
        rising[1] shouldBe Offset(50f, 25f)
        rising[2] shouldBe Offset(95f, 5f)
    }

    @Test
    fun `line chart computes bounds ticks projection and nearest point hit-testing`() {
        val bounds = computeLineYBounds(listOf(100f, 250f, 180f), explicitMin = 0f, explicitMax = 300f)
        bounds.min shouldBe 0f
        bounds.max shouldBe 300f

        val ticks = computeYAxisTicks(0f, 300f, 4)
        ticks shouldBe listOf(300f, 200f, 100f, 0f)

        val projected = projectLinePoints(
            values = listOf(0f, 150f, 300f),
            plotLeft = 10f,
            plotTop = 10f,
            plotWidth = 200f,
            plotHeight = 100f,
            minY = 0f,
            maxY = 300f,
        )
        projected shouldHaveSize 3
        projected[0] shouldBe Offset(10f, 110f)
        projected[1] shouldBe Offset(110f, 60f)
        projected[2] shouldBe Offset(210f, 10f)

        findNearestLinePointIndex(touchX = 0f, points = projected) shouldBe 0
        findNearestLinePointIndex(touchX = 95f, points = projected) shouldBe 1
        findNearestLinePointIndex(touchX = 240f, points = projected) shouldBe 2
        findNearestLinePointIndex(touchX = 50f, points = emptyList()) shouldBe null
    }

    @Test
    fun `pie chart normalizes sweeps to 360 and hit-tests all four quadrants plus donut hole`() {
        val slices = listOf(
            PersonaPieSlice("q1", "Q1", 25f),
            PersonaPieSlice("q2", "Q2", 25f),
            PersonaPieSlice("q3", "Q3", 25f),
            PersonaPieSlice("q4", "Q4", 25f),
            PersonaPieSlice("zero", "Zero", 0f),
            PersonaPieSlice("neg", "Neg", -5f),
        )
        val segments = computePieSegments(slices)
        segments shouldHaveSize 4
        segments.sumOf { it.sweepAngle.toDouble() }.toFloat() shouldBe (360f plusOrMinus 1e-3f)
        segments.forEach { it.percentage shouldBe 25 }

        val center = Offset(100f, 100f)
        // Center hole miss
        findPieSliceAtPoint(Offset(100f, 100f), center, outerRadius = 80f, innerRadius = 20f, segments) shouldBe null
        // Outside outer radius miss
        findPieSliceAtPoint(Offset(190f, 100f), center, outerRadius = 80f, innerRadius = 0f, segments) shouldBe null

        // Q1: top-right (0..90 deg from 12 o'clock)
        findPieSliceAtPoint(Offset(140f, 60f), center, outerRadius = 80f, innerRadius = 0f, segments) shouldBe 0
        // Q2: bottom-right (90..180 deg)
        findPieSliceAtPoint(Offset(140f, 140f), center, outerRadius = 80f, innerRadius = 0f, segments) shouldBe 1
        // Q3: bottom-left (180..270 deg)
        findPieSliceAtPoint(Offset(60f, 140f), center, outerRadius = 80f, innerRadius = 0f, segments) shouldBe 2
        // Q4: top-left (270..360 deg)
        findPieSliceAtPoint(Offset(60f, 60f), center, outerRadius = 80f, innerRadius = 0f, segments) shouldBe 3

        computePieSegments(emptyList()).shouldBeEmpty()
    }
}
