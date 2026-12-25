package be.kichi.personaui.core.texture

import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/**
 * Configuration for a procedural 45-degree Ben-Day halftone dot screen overlay.
 */
@Immutable
public data class HalftoneSpec(
    public val color: Color = Color.Unspecified,
    public val dotRadius: Dp = 1.6.dp,
    public val spacing: Dp = 6.dp,
    public val alpha: Float = 0.30f,
) {
    init {
        require(dotRadius > 0.dp) { "dotRadius must be > 0.dp" }
        require(spacing > 0.dp) { "spacing must be > 0.dp" }
        require(alpha in 0f..1f) { "alpha must be in 0f..1f" }
    }

    public companion object {
        public val Subtle: HalftoneSpec = HalftoneSpec(dotRadius = 1.2.dp, spacing = 7.dp, alpha = 0.22f)
        public val Standard: HalftoneSpec = HalftoneSpec(dotRadius = 1.6.dp, spacing = 6.dp, alpha = 0.32f)
        public val Bold: HalftoneSpec = HalftoneSpec(dotRadius = 2.1.dp, spacing = 5.5.dp, alpha = 0.42f)
    }
}

/**
 * Draws a cached, KMP-safe Ben-Day halftone dot pattern over the composable clipped to [shape].
 */
public fun Modifier.halftoneOverlay(
    spec: HalftoneSpec,
    shape: Shape = RectangleShape,
    fallbackColor: Color = Color.Black,
): Modifier = drawWithCache {
    val resolvedColor = if (spec.color == Color.Unspecified) fallbackColor else spec.color
    val brush = createHalftoneShaderBrush(
        color = resolvedColor,
        dotRadius = spec.dotRadius,
        spacing = spec.spacing,
        alpha = spec.alpha,
    )
    val outline = shape.createOutline(size, layoutDirection, this)

    onDrawWithContent {
        drawContent()
        drawOutline(outline = outline, brush = brush)
    }
}

 /**
 * Creates a cached, KMP-safe repeatable 45° Ben-Day halftone [ShaderBrush] for custom
 * `drawWithCache` canvases.
 */
public fun Density.createHalftoneShaderBrush(
    color: Color,
    dotRadius: Dp,
    spacing: Dp,
    alpha: Float,
): ShaderBrush {
    val spacingPx = spacing.toPx().coerceAtLeast(3f)
    val tileSize = (spacingPx * 2f).roundToInt().coerceAtLeast(4)
    val quarter = tileSize * 0.25f
    val threeQuarter = tileSize * 0.75f
    val maxRadius = (tileSize * 0.24f).coerceAtLeast(0.75f)
    val radiusPx = dotRadius.toPx().coerceIn(0.75f, maxRadius)

    val tile = ImageBitmap(width = tileSize, height = tileSize)
    val canvas = Canvas(tile)
    val paint = Paint().apply {
        this.color = color.copy(alpha = (color.alpha * alpha).coerceIn(0f, 1f))
        isAntiAlias = true
    }

    canvas.drawCircle(Offset(quarter, quarter), radiusPx, paint)
    canvas.drawCircle(Offset(threeQuarter, threeQuarter), radiusPx, paint)

    return ShaderBrush(ImageShader(tile, TileMode.Repeated, TileMode.Repeated))
}
