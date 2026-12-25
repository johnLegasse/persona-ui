package be.kichi.personaui.core.graphics

import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.takeOrElse

/**
 * Parses an SVG path data string into a pure Compose [Path] normalized to origin `(0, 0)` and
 * scaled to [width] x [height] in pixels.
 *
 * If [width] or [height] are [Dp.Unspecified], the intrinsic SVG bounds are treated as [Dp].
 * Works across all Compose Multiplatform targets without Android-only graphics APIs.
 */
public fun String.parsePersonaSvgPath(
    density: Density,
    width: Dp = Dp.Unspecified,
    height: Dp = Dp.Unspecified,
): Path = with(density) {
    val path = PathParser().parsePathString(this@parsePersonaSvgPath).toPath()
    val bounds = path.getBounds()
    if (bounds.width <= 0f || bounds.height <= 0f) return path

    val targetWidthPx = width.takeOrElse { bounds.width.dp }.toPx()
    val targetHeightPx = height.takeOrElse { bounds.height.dp }.toPx()
    val scaleX = targetWidthPx / bounds.width
    val scaleY = targetHeightPx / bounds.height

    val matrix = Matrix().apply {
        scale(x = scaleX, y = scaleY)
        translate(x = -bounds.left, y = -bounds.top)
    }
    path.transform(matrix)
    path
}
