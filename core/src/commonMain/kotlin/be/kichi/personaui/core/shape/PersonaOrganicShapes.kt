package be.kichi.personaui.core.shape

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Deterministic multi-point spiky comic starburst [Shape] (e.g., Persona 5's `Baton Pass RANK 3 MAX`
 * badge and `1 MORE!` impact explosion).
 *
 * Scales elliptically to the container bounds so wide badges stay crisp and legible.
 */
@Immutable
public data class PersonaStarburstShape(
    public val points: Int = 14,
    public val innerRadiusRatio: Float = 0.68f,
    public val rotationDegrees: Float = -12f,
    public val jitterFraction: Float = 0.10f,
    public val seed: Int = 0,
) : Shape {
    init {
        require(points >= 5) { "points must be >= 5" }
        require(innerRadiusRatio in 0.25f..0.92f) { "innerRadiusRatio must be in 0.25f..0.92f" }
        require(jitterFraction in 0f..0.3f) { "jitterFraction must be in 0f..0.3f" }
    }

    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val vertices = computeStarburstVertices(
            width = size.width,
            height = size.height,
            points = points,
            innerRadiusRatio = innerRadiusRatio,
            rotationDegrees = rotationDegrees,
            jitterFraction = jitterFraction,
            seed = seed,
        )
        val path = Path().apply {
            if (vertices.isNotEmpty()) {
                moveTo(vertices[0].x, vertices[0].y)
                for (i in 1 until vertices.size) {
                    lineTo(vertices[i].x, vertices[i].y)
                }
                close()
            }
        }
        return Outline.Generic(path)
    }
}

/** Pure vertex calculation for [PersonaStarburstShape], guaranteeing all points remain within bounds. */
internal fun computeStarburstVertices(
    width: Float,
    height: Float,
    points: Int,
    innerRadiusRatio: Float,
    rotationDegrees: Float,
    jitterFraction: Float,
    seed: Int,
): List<Offset> {
    if (width <= 0f || height <= 0f || points < 3) return emptyList()
    val totalVertices = points * 2
    val cx = width / 2f
    val cy = height / 2f
    val rx = cx
    val ry = cy
    val startRad = rotationDegrees * (PI / 180.0)
    val stepRad = (2.0 * PI) / totalVertices
    val rng = Random(seed xor (points * 7919))

    return List(totalVertices) { idx ->
        val isOuter = idx % 2 == 0
        val baseRatio = if (isOuter) 1f else innerRadiusRatio
        val jitter = if (jitterFraction > 0f) {
            ((rng.nextFloat() * 2f) - 1f) * jitterFraction
        } else {
            0f
        }
        val radiusFactor = (baseRatio + jitter).coerceIn(0.20f, 1.0f)
        val angle = startRad + idx * stepRad
        Offset(
            x = (cx + (cos(angle) * rx * radiusFactor).toFloat()).coerceIn(0f, width),
            y = (cy + (sin(angle) * ry * radiusFactor).toFloat()).coerceIn(0f, height),
        )
    }
}

/**
 * Multi-tier staircase-notched comic panel [Shape] (inspired by Persona 5's stepped
 * *Melee Atk / Ranged Atk / Defense* status frame).
 *
 * Each value in [rowWidthFractions] (`0.4f..1f`) defines the trailing width fraction of one
 * vertical band, creating crisp hand-cut staircase indentations along the trailing edge (mirrored in RTL).
 */
@Immutable
public data class PersonaSteppedPanelShape(
    public val rowWidthFractions: ImmutableList<Float> = DefaultRowFractions,
    public val topSlantY: Dp = 6.dp,
    public val bottomSlantY: Dp = 6.dp,
    public val leadingSkewX: Dp = 10.dp,
    public val stepInsetX: Dp = 3.dp,
) : Shape {
    init {
        require(rowWidthFractions.isNotEmpty()) { "rowWidthFractions must not be empty" }
        rowWidthFractions.forEach { frac ->
            require(frac in 0.4f..1.0f) { "Each rowWidthFraction must be in 0.4f..1.0f (got $frac)" }
        }
    }

    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline = with(density) {
        val vertices = computeSteppedPanelVertices(
            width = size.width,
            height = size.height,
            rowWidthFractions = rowWidthFractions,
            topSlantYPx = topSlantY.toPx().coerceAtMost(size.height * 0.2f),
            bottomSlantYPx = bottomSlantY.toPx().coerceAtMost(size.height * 0.2f),
            leadingSkewXPx = leadingSkewX.toPx().coerceAtMost(size.width * 0.2f),
            stepInsetXPx = stepInsetX.toPx().coerceAtMost(size.width * 0.08f),
            isRtl = layoutDirection == LayoutDirection.Rtl,
        )
        val path = Path().apply {
            if (vertices.isNotEmpty()) {
                moveTo(vertices[0].x, vertices[0].y)
                for (i in 1 until vertices.size) {
                    lineTo(vertices[i].x, vertices[i].y)
                }
                close()
            }
        }
        Outline.Generic(path)
    }

    public companion object {
        /** Default 3-tier P5R status staircase profile. */
        public val DefaultRowFractions: ImmutableList<Float> = persistentListOf(0.88f, 0.98f, 0.91f)
    }
}

internal fun computeSteppedPanelVertices(
    width: Float,
    height: Float,
    rowWidthFractions: List<Float>,
    topSlantYPx: Float,
    bottomSlantYPx: Float,
    leadingSkewXPx: Float,
    stepInsetXPx: Float,
    isRtl: Boolean,
): List<Offset> {
    if (width <= 0f || height <= 0f || rowWidthFractions.isEmpty()) return emptyList()
    val count = rowWidthFractions.size
    val usableTopY = topSlantYPx
    val usableBottomY = (height - bottomSlantYPx).coerceAtLeast(usableTopY + 1f)
    val bandHeight = (usableBottomY - usableTopY) / count.toFloat()

    val ltrPoints = buildList {
        // Top-left corner
        add(Offset(leadingSkewXPx * 0.4f, 0f))

        // Stepped trailing edge (top-to-bottom)
        rowWidthFractions.forEachIndexed { idx, frac ->
            val bandTopY = if (idx == 0) topSlantYPx else usableTopY + idx * bandHeight
            val bandBotY = if (idx == count - 1) height - bottomSlantYPx else usableTopY + (idx + 1) * bandHeight
            val rightX = (width * frac).coerceIn(leadingSkewXPx + 4f, width)
            val rightBotX = (rightX - stepInsetXPx).coerceIn(leadingSkewXPx + 4f, width)
            add(Offset(rightX, bandTopY))
            add(Offset(rightBotX, bandBotY))
        }

        // Bottom-left corner + subtle mid-left cut
        add(Offset(leadingSkewXPx, height))
        if (count >= 2) {
            add(Offset(leadingSkewXPx * 0.7f, height * 0.56f))
            add(Offset(0f, height * 0.50f))
        } else {
            add(Offset(0f, height * 0.50f))
        }
    }

    return if (isRtl) {
        ltrPoints.map { pt -> Offset(width - pt.x, pt.y) }
    } else {
        ltrPoints
    }
}

/**
 * Curved-sweep battle commentary banner [Shape] (inspired by Morgana & Futaba's sweeping
 * top-right dialogue banners in Persona 5 Royal).
 *
 * Features an arched lower sweep and a razor-sharp pointed tip on [tailEdge].
 */
@Immutable
public data class PersonaSweepRibbonShape(
    public val tailEdge: TailEdge = TailEdge.Start,
    public val tipWidth: Dp = 26.dp,
    public val sweepDepth: Dp = 12.dp,
    public val topSlopeY: Dp = 6.dp,
) : Shape {
    init {
        require(tipWidth >= 0.dp) { "tipWidth must be >= 0.dp" }
        require(sweepDepth >= 0.dp) { "sweepDepth must be >= 0.dp" }
        require(topSlopeY >= 0.dp) { "topSlopeY must be >= 0.dp" }
    }

    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline = with(density) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return Outline.Generic(Path())

        val isRtl = layoutDirection == LayoutDirection.Rtl
        val tipOnLeft = (tailEdge == TailEdge.Start && !isRtl) || (tailEdge == TailEdge.End && isRtl)
        val tipW = tipWidth.toPx().coerceAtMost(w * 0.28f)
        val sweep = sweepDepth.toPx().coerceAtMost(h * 0.35f)
        val topSlope = topSlopeY.toPx().coerceAtMost(h * 0.25f)

        val path = Path().apply {
            if (tipOnLeft) {
                moveTo(0f, h * 0.54f)
                quadraticTo(tipW * 0.55f, topSlope * 0.4f, tipW, topSlope)
                lineTo(w, 0f)
                lineTo(w - tipW * 0.25f, h - sweep * 0.45f)
                quadraticTo(w * 0.55f, h + sweep * 0.35f, tipW * 0.7f, h - sweep * 0.65f)
                close()
            } else {
                moveTo(0f, 0f)
                lineTo(w - tipW, topSlope)
                quadraticTo(w - tipW * 0.55f, topSlope * 0.4f, w, h * 0.54f)
                lineTo(w - tipW * 0.7f, h - sweep * 0.65f)
                quadraticTo(w * 0.45f, h + sweep * 0.35f, tipW * 0.25f, h - sweep * 0.45f)
                close()
            }
        }
        Outline.Generic(path)
    }
}
