package be.kichi.personaui.core.shape

import androidx.compose.foundation.layout.PaddingValues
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

/**
 * Contract for Persona shapes that expose a [CutoutSpec] so [be.kichi.personaui.core.surface.PersonaSurface]
 * can compute safe content insets and layered asymmetric polygon borders automatically.
 */
@Immutable
public interface PersonaCutoutShape : Shape {
    public val cutoutSpec: CutoutSpec
}

/**
 * General-purpose slanted quadrilateral [Shape] driven by [CutoutSpec].
 */
@Immutable
public data class SlantedCutoutShape(
    override val cutoutSpec: CutoutSpec,
) : PersonaCutoutShape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline = Outline.Generic(cutoutSpec.toPath(size, density, layoutDirection))
}

/** Direction that a [ParallelogramShape] leans toward its top edge. */
@Immutable
public enum class SkewDirection {
    Right,
    Left,
}

/**
 * Strict parallel-sided skewed parallelogram [Shape] used for CTA buttons, segmented tabs,
 * and skewed progress gauges.
 */
@Immutable
public data class ParallelogramShape(
    public val skewX: Dp = 12.dp,
    public val skewDirection: SkewDirection = SkewDirection.Right,
    public val maxSkewFraction: Float = CutoutSpec.DefaultMaxOffsetFraction,
) : PersonaCutoutShape {
    init {
        require(skewX >= 0.dp) { "skewX must be >= 0.dp" }
    }

    override val cutoutSpec: CutoutSpec = when (skewDirection) {
        SkewDirection.Right -> CutoutSpec(
            topStartOffsetX = skewX,
            bottomEndOffsetX = skewX,
            maxOffsetFraction = maxSkewFraction,
        )

        SkewDirection.Left -> CutoutSpec(
            topEndOffsetX = skewX,
            bottomStartOffsetX = skewX,
            maxOffsetFraction = maxSkewFraction,
        )
    }

    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline = Outline.Generic(cutoutSpec.toPath(size, density, layoutDirection))
}

/** Edge where a [NotchedRibbonShape] places its triangular pointer notch. */
@Immutable
public enum class NotchEdge {
    Top,
    Bottom,
}

/**
 * Slanted ribbon or callout tag with an integrated triangular pointer notch along its
 * top or bottom slanted edge (e.g., chart value callout tooltips).
 */
@Immutable
public data class NotchedRibbonShape(
    override val cutoutSpec: CutoutSpec = PersonaCutouts.Rectangle,
    public val notchWidth: Dp = 12.dp,
    public val notchHeight: Dp = 7.dp,
    public val notchEdge: NotchEdge = NotchEdge.Bottom,
    public val notchFraction: Float = 0.5f,
) : PersonaCutoutShape {
    init {
        require(notchWidth >= 0.dp) { "notchWidth must be >= 0.dp" }
        require(notchHeight >= 0.dp) { "notchHeight must be >= 0.dp" }
        require(notchFraction in 0.1f..0.9f) { "notchFraction must be in 0.1f..0.9f" }
    }

    public fun safeContentInsets(): PaddingValues {
        val base = cutoutSpec.safeContentInsets()
        return when (notchEdge) {
            NotchEdge.Top -> PaddingValues(
                start = base.calculateLeftPadding(LayoutDirection.Ltr),
                top = base.calculateTopPadding() + notchHeight,
                end = base.calculateRightPadding(LayoutDirection.Ltr),
                bottom = base.calculateBottomPadding(),
            )

            NotchEdge.Bottom -> PaddingValues(
                start = base.calculateLeftPadding(LayoutDirection.Ltr),
                top = base.calculateTopPadding(),
                end = base.calculateRightPadding(LayoutDirection.Ltr),
                bottom = base.calculateBottomPadding() + notchHeight,
            )
        }
    }

    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline = with(density) {
        val notchH = notchHeight.toPx().coerceAtMost(size.height * 0.35f)
        val notchW = notchWidth.toPx().coerceAtMost(size.width * 0.4f)
        val topInset = if (notchEdge == NotchEdge.Top) notchHeight else 0.dp
        val bottomInset = if (notchEdge == NotchEdge.Bottom) notchHeight else 0.dp
        val v = cutoutSpec.toPolygonVertices(
            size = size,
            density = density,
            layoutDirection = layoutDirection,
            insetTop = topInset,
            insetBottom = bottomInset,
        )
        val effectiveFraction = if (layoutDirection == LayoutDirection.Rtl) 1f - notchFraction else notchFraction

        val path = Path().apply {
            moveTo(v[0].x, v[0].y)
            if (notchEdge == NotchEdge.Top && notchH > 0f && notchW > 0f) {
                addNotchAlongEdge(start = v[0], end = v[1], fraction = effectiveFraction, halfWidth = notchW / 2f, tipOffsetY = -notchH)
            }
            lineTo(v[1].x, v[1].y)
            lineTo(v[2].x, v[2].y)
            if (notchEdge == NotchEdge.Bottom && notchH > 0f && notchW > 0f) {
                addNotchAlongEdge(start = v[2], end = v[3], fraction = 1f - effectiveFraction, halfWidth = notchW / 2f, tipOffsetY = notchH)
            }
            lineTo(v[3].x, v[3].y)
            close()
        }
        Outline.Generic(path)
    }

    private fun Path.addNotchAlongEdge(
        start: Offset,
        end: Offset,
        fraction: Float,
        halfWidth: Float,
        tipOffsetY: Float,
    ) {
        val dx = end.x - start.x
        val dy = end.y - start.y
        val length = kotlin.math.hypot(dx, dy)
        if (length <= halfWidth * 2f) return
        val halfFraction = (halfWidth / length).coerceIn(0f, 0.45f)
        val fStart = (fraction - halfFraction).coerceIn(0f, 1f)
        val fEnd = (fraction + halfFraction).coerceIn(0f, 1f)
        val p1 = Offset(start.x + dx * fStart, start.y + dy * fStart)
        val pMid = Offset(start.x + dx * fraction, start.y + dy * fraction + tipOffsetY)
        val p2 = Offset(start.x + dx * fEnd, start.y + dy * fEnd)
        lineTo(p1.x, p1.y)
        lineTo(pMid.x, pMid.y)
        lineTo(p2.x, p2.y)
    }
}

/** Side where a [SpeechBubbleShape] places its dialogue tail. */
@Immutable
public enum class TailEdge {
    Start,
    End,
}

/**
 * Angled comic speech bubble polygon with an integrated side pointer tail.
 */
@Immutable
public data class SpeechBubbleShape(
    override val cutoutSpec: CutoutSpec = PersonaCutouts.RisingSubtle,
    public val tailEdge: TailEdge = TailEdge.Start,
    public val tailWidth: Dp = 14.dp,
    public val tailHeight: Dp = 14.dp,
    public val tailAnchorFraction: Float = 0.65f,
) : PersonaCutoutShape {
    init {
        require(tailWidth >= 0.dp) { "tailWidth must be >= 0.dp" }
        require(tailHeight >= 0.dp) { "tailHeight must be >= 0.dp" }
        require(tailAnchorFraction in 0.15f..0.85f) { "tailAnchorFraction must be in 0.15f..0.85f" }
    }

    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline = with(density) {
        val isRtl = layoutDirection == LayoutDirection.Rtl
        val tailOnLeft = (tailEdge == TailEdge.Start && !isRtl) || (tailEdge == TailEdge.End && isRtl)
        val startInset = if (tailEdge == TailEdge.Start) tailWidth else 0.dp
        val endInset = if (tailEdge == TailEdge.End) tailWidth else 0.dp
        val v = cutoutSpec.toPolygonVertices(
            size = size,
            density = density,
            layoutDirection = layoutDirection,
            insetStart = startInset,
            insetEnd = endInset,
        )
        val tailW = tailWidth.toPx().coerceAtMost(size.width * 0.3f)
        val tailH = tailHeight.toPx().coerceAtMost(size.height * 0.4f)

        val path = Path().apply {
            moveTo(v[0].x, v[0].y)
            lineTo(v[1].x, v[1].y)
            if (!tailOnLeft && tailW > 0f && tailH > 0f) {
                val anchorY = v[1].y + (v[2].y - v[1].y) * tailAnchorFraction
                val topY = (anchorY - tailH * 0.45f).coerceIn(v[1].y, v[2].y)
                val botY = (anchorY + tailH * 0.55f).coerceIn(v[1].y, v[2].y)
                val edgeX = (v[1].x + v[2].x) / 2f
                lineTo(edgeX, topY)
                lineTo((edgeX + tailW).coerceAtMost(size.width), anchorY)
                lineTo(edgeX, botY)
            }
            lineTo(v[2].x, v[2].y)
            lineTo(v[3].x, v[3].y)
            if (tailOnLeft && tailW > 0f && tailH > 0f) {
                val anchorY = v[0].y + (v[3].y - v[0].y) * tailAnchorFraction
                val topY = (anchorY - tailH * 0.45f).coerceIn(v[0].y, v[3].y)
                val botY = (anchorY + tailH * 0.55f).coerceIn(v[0].y, v[3].y)
                val edgeX = (v[0].x + v[3].x) / 2f
                lineTo(edgeX, botY)
                lineTo((edgeX - tailW).coerceAtLeast(0f), anchorY)
                lineTo(edgeX, topY)
            }
            close()
        }
        Outline.Generic(path)
    }
}

/**
 * Overflow clip shape inspired by `persona-im`'s `Avatar.kt`: lets foreground portraits or mascots
 * break upward past the top edge while clipping crisply along the slanted bottom edge.
 */
@Immutable
public data class PopOutClipShape(
    public val bottomStartOffsetY: Dp = 0.dp,
    public val bottomEndOffsetY: Dp = 8.dp,
    public val overflowTop: Dp = 64.dp,
    public val overflowHorizontal: Dp = 24.dp,
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline = with(density) {
        val isRtl = layoutDirection == LayoutDirection.Rtl
        val maxY = size.height * CutoutSpec.DefaultMaxOffsetFraction
        val blOffsetY = (if (isRtl) bottomEndOffsetY else bottomStartOffsetY).toPx().coerceIn(0f, maxY)
        val brOffsetY = (if (isRtl) bottomStartOffsetY else bottomEndOffsetY).toPx().coerceIn(0f, maxY)
        val topY = -overflowTop.toPx()
        val extraX = overflowHorizontal.toPx()

        val path = Path().apply {
            moveTo(-extraX, topY)
            lineTo(size.width + extraX, topY)
            lineTo(size.width + extraX, size.height - brOffsetY)
            lineTo(size.width, size.height - brOffsetY)
            lineTo(0f, size.height - blOffsetY)
            lineTo(-extraX, size.height - blOffsetY)
            close()
        }
        Outline.Generic(path)
    }
}

/**
 * Curated [CutoutSpec] presets matching the geometric vocabulary of Persona UI screens.
 */
public object PersonaCutouts {
    public val Rectangle: CutoutSpec = CutoutSpec()

    public val RisingSubtle: CutoutSpec = CutoutSpec(
        topStartOffsetY = 6.dp,
        bottomEndOffsetY = 4.dp,
    )

    public val RisingBold: CutoutSpec = CutoutSpec(
        topStartOffsetY = 12.dp,
        bottomEndOffsetY = 8.dp,
    )

    public val FallingSubtle: CutoutSpec = CutoutSpec(
        topEndOffsetY = 6.dp,
        bottomStartOffsetY = 4.dp,
    )

    public val FallingBold: CutoutSpec = CutoutSpec(
        topEndOffsetY = 12.dp,
        bottomStartOffsetY = 8.dp,
    )

    public val TaperedRight: CutoutSpec = CutoutSpec(
        topStartOffsetY = 8.dp,
        bottomStartOffsetY = 4.dp,
        topStartOffsetX = 4.dp,
        bottomEndOffsetX = 6.dp,
    )

    public val TaperedLeft: CutoutSpec = CutoutSpec(
        topEndOffsetY = 8.dp,
        bottomEndOffsetY = 4.dp,
        topEndOffsetX = 4.dp,
        bottomStartOffsetX = 6.dp,
    )

    public val TitleRibbon: CutoutSpec = CutoutSpec(
        topStartOffsetY = 10.dp,
        bottomEndOffsetY = 5.dp,
        topEndOffsetX = 10.dp,
        bottomStartOffsetX = 6.dp,
    )

    public val SectionRibbon: CutoutSpec = CutoutSpec(
        topStartOffsetY = 4.dp,
        bottomEndOffsetY = 3.dp,
        topEndOffsetX = 8.dp,
        bottomStartOffsetX = 4.dp,
    )

    public val MenuTileRising: CutoutSpec = CutoutSpec(
        topStartOffsetY = 7.dp,
        bottomEndOffsetY = 5.dp,
        topStartOffsetX = 6.dp,
        bottomEndOffsetX = 4.dp,
    )

    public val MenuTileFalling: CutoutSpec = CutoutSpec(
        topEndOffsetY = 7.dp,
        bottomStartOffsetY = 5.dp,
        topEndOffsetX = 6.dp,
        bottomStartOffsetX = 4.dp,
    )

    /**
     * Deterministic alternating cutout preset for stacked panels and menu decks.
     */
    public fun alternating(index: Int): CutoutSpec =
        if (index % 2 == 0) MenuTileRising else MenuTileFalling
}

/**
 * Theme-level default shapes consumed by Persona components.
 */
@Immutable
public data class PersonaShapes(
    public val card: PersonaCutoutShape = SlantedCutoutShape(PersonaCutouts.RisingSubtle),
    public val cardAlternate: PersonaCutoutShape = SlantedCutoutShape(PersonaCutouts.FallingSubtle),
    public val heroCard: PersonaCutoutShape = SlantedCutoutShape(PersonaCutouts.RisingBold),
    public val titleRibbon: PersonaCutoutShape = SlantedCutoutShape(PersonaCutouts.TitleRibbon),
    public val sectionRibbon: PersonaCutoutShape = SlantedCutoutShape(PersonaCutouts.SectionRibbon),
    public val button: PersonaCutoutShape = ParallelogramShape(skewX = 14.dp, skewDirection = SkewDirection.Right),
    public val segment: PersonaCutoutShape = ParallelogramShape(skewX = 8.dp, skewDirection = SkewDirection.Right),
    public val menuTile: PersonaCutoutShape = SlantedCutoutShape(PersonaCutouts.MenuTileRising),
    public val dialog: PersonaCutoutShape = SlantedCutoutShape(PersonaCutouts.TaperedRight),
    public val tooltip: PersonaCutoutShape = NotchedRibbonShape(cutoutSpec = PersonaCutouts.Rectangle),
) {
    public companion object {
        public val Default: PersonaShapes = PersonaShapes()
    }
}
