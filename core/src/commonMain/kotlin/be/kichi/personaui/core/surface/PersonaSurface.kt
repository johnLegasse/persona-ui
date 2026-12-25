package be.kichi.personaui.core.surface

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import be.kichi.personaui.core.shape.NotchedRibbonShape
import be.kichi.personaui.core.shape.PersonaCutoutShape
import be.kichi.personaui.core.shape.SpeechBubbleShape
import be.kichi.personaui.core.shape.TailEdge
import be.kichi.personaui.core.texture.HalftoneSpec
import be.kichi.personaui.core.texture.createHalftoneShaderBrush
import be.kichi.personaui.core.theme.LocalPersonaContentColor
import be.kichi.personaui.core.theme.PersonaBorderStyle
import be.kichi.personaui.core.theme.PersonaShadowSpec
import be.kichi.personaui.core.theme.PersonaTheme

/**
 * Draws a Persona-styled polygon surface behind a composable using [drawWithCache]:
 * 1. Zero-blur hard offset polygon shadow ([shadow])
 * 2. Clipped surface fill ([backgroundColor]) + optional procedural Ben-Day [halftone]
 * 3. Either a crisp mitered ink border ([PersonaBorderStyle.Uniform]) or stacked asymmetric
 *    hand-cut polygons ([PersonaBorderStyle.Layered])
 */
public fun Modifier.personaSurface(
    shape: Shape,
    backgroundColor: Color,
    borderStyle: PersonaBorderStyle = PersonaBorderStyle.Uniform(),
    shadow: PersonaShadowSpec = PersonaShadowSpec.Standard,
    halftone: HalftoneSpec? = null,
    defaultBorderColor: Color = Color.Black,
    defaultShadowColor: Color = Color.Black,
): Modifier = drawWithCache {
    val outline = shape.createOutline(size, layoutDirection, this)
    val shadowOffsetXPx = shadow.offsetX.toPx()
    val shadowOffsetYPx = shadow.offsetY.toPx()
    val resolvedShadowColor = shadow.color.takeOrElse { defaultShadowColor }

    val halftoneBrush = halftone?.let { spec ->
        val dotColor = spec.color.takeOrElse { defaultBorderColor }
        createHalftoneShaderBrush(
            color = dotColor,
            dotRadius = spec.dotRadius,
            spacing = spec.spacing,
            alpha = spec.alpha,
        )
    }

    val layeredPaths = buildLayeredPaths(
        shape = shape,
        borderStyle = borderStyle,
        size = size,
        density = this,
        layoutDirection = layoutDirection,
        defaultBorderColor = defaultBorderColor,
    )

    val uniformBorder = (borderStyle as? PersonaBorderStyle.Uniform)?.let { uniform ->
        val strokePx = uniform.width.toPx()
        if (strokePx > 0f) {
            CachedUniformBorder(
                color = uniform.color.takeOrElse { defaultBorderColor },
                stroke = Stroke(width = strokePx, join = StrokeJoin.Miter),
            )
        } else {
            null
        }
    }

    onDrawBehind {
        if (shadow.isEnabled) {
            translate(left = shadowOffsetXPx, top = shadowOffsetYPx) {
                drawOutline(outline = outline, color = resolvedShadowColor)
            }
        }

        if (layeredPaths != null) {
            drawPath(path = layeredPaths.outerPath, color = layeredPaths.outerColor)
            if (layeredPaths.middlePath != null && layeredPaths.middleColor != null) {
                drawPath(path = layeredPaths.middlePath, color = layeredPaths.middleColor)
            }
            drawPath(path = layeredPaths.innerPath, color = backgroundColor)
            halftoneBrush?.let { brush ->
                drawPath(path = layeredPaths.innerPath, brush = brush)
            }
        } else {
            drawOutline(outline = outline, color = backgroundColor)
            halftoneBrush?.let { brush ->
                drawOutline(outline = outline, brush = brush)
            }
            uniformBorder?.let { border ->
                drawOutline(outline = outline, color = border.color, style = border.stroke)
            }
        }
    }
}

/**
 * Foundational slanted cutout surface container for Persona UI.
 *
 * Automatically adds inscribed safe padding for [PersonaCutoutShape] geometries (when
 * [applySafeInsets] is `true`) plus any [PersonaBorderStyle.Layered] frame thickness so child
 * text and icons never clip against slanted edges.
 */
@Composable
public fun PersonaSurface(
    modifier: Modifier = Modifier,
    shape: Shape = PersonaTheme.shapes.card,
    backgroundColor: Color = PersonaTheme.colors.surfacePaper,
    contentColor: Color = PersonaTheme.colors.ink,
    borderStyle: PersonaBorderStyle = PersonaBorderStyle.Uniform(
        width = PersonaTheme.borders.standard,
        color = PersonaTheme.colors.borderOnLight,
    ),
    shadow: PersonaShadowSpec = PersonaShadowSpec.Standard,
    halftone: HalftoneSpec? = null,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    applySafeInsets: Boolean = true,
    contentAlignment: Alignment = Alignment.TopStart,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = PersonaTheme.colors
    val layoutDirection = LocalLayoutDirection.current
    val resolvedPadding = computeTotalPadding(
        shape = shape,
        borderStyle = borderStyle,
        contentPadding = contentPadding,
        applySafeInsets = applySafeInsets,
        layoutDirection = layoutDirection,
    )

    CompositionLocalProvider(LocalPersonaContentColor provides contentColor) {
        Box(
            modifier = modifier
                .personaSurface(
                    shape = shape,
                    backgroundColor = backgroundColor,
                    borderStyle = borderStyle,
                    shadow = shadow,
                    halftone = halftone,
                    defaultBorderColor = colors.borderOnLight,
                    defaultShadowColor = colors.shadowColor,
                )
                .clip(shape)
                .padding(resolvedPadding),
            contentAlignment = contentAlignment,
            content = content,
        )
    }
}

/**
 * Clickable overload of [PersonaSurface] wired with [LocalIndication] (clipped cleanly inside
 * [shape] while the hard offset [shadow] extends outside).
 */
@Composable
public fun PersonaSurface(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = PersonaTheme.shapes.card,
    backgroundColor: Color = PersonaTheme.colors.surfacePaper,
    contentColor: Color = PersonaTheme.colors.ink,
    borderStyle: PersonaBorderStyle = PersonaBorderStyle.Uniform(
        width = PersonaTheme.borders.standard,
        color = PersonaTheme.colors.borderOnLight,
    ),
    shadow: PersonaShadowSpec = PersonaShadowSpec.Standard,
    halftone: HalftoneSpec? = null,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    applySafeInsets: Boolean = true,
    contentAlignment: Alignment = Alignment.TopStart,
    role: Role? = Role.Button,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = PersonaTheme.colors
    val layoutDirection = LocalLayoutDirection.current
    val resolvedInteractionSource = interactionSource ?: remember { MutableInteractionSource() }
    val resolvedPadding = computeTotalPadding(
        shape = shape,
        borderStyle = borderStyle,
        contentPadding = contentPadding,
        applySafeInsets = applySafeInsets,
        layoutDirection = layoutDirection,
    )

    CompositionLocalProvider(LocalPersonaContentColor provides contentColor) {
        Box(
            modifier = modifier
                .personaSurface(
                    shape = shape,
                    backgroundColor = backgroundColor,
                    borderStyle = borderStyle,
                    shadow = shadow,
                    halftone = halftone,
                    defaultBorderColor = colors.borderOnLight,
                    defaultShadowColor = colors.shadowColor,
                )
                .clip(shape)
                .clickable(
                    interactionSource = resolvedInteractionSource,
                    indication = LocalIndication.current,
                    enabled = enabled,
                    role = role,
                    onClick = onClick,
                )
                .padding(resolvedPadding),
            contentAlignment = contentAlignment,
            content = content,
        )
    }
}

private class CachedUniformBorder(
    val color: Color,
    val stroke: Stroke,
)

private class CachedLayeredPaths(
    val outerPath: Path,
    val outerColor: Color,
    val middlePath: Path?,
    val middleColor: Color?,
    val innerPath: Path,
)

private fun buildLayeredPaths(
    shape: Shape,
    borderStyle: PersonaBorderStyle,
    size: androidx.compose.ui.geometry.Size,
    density: androidx.compose.ui.unit.Density,
    layoutDirection: LayoutDirection,
    defaultBorderColor: Color,
): CachedLayeredPaths? {
    val layered = borderStyle as? PersonaBorderStyle.Layered ?: return null
    val cutoutShape = shape as? PersonaCutoutShape ?: return null
    val spec = cutoutShape.cutoutSpec

    val outerPath = spec.toPath(size, density, layoutDirection)
    val outerStart = layered.outerInsets.calculateStartPadding(layoutDirection)
    val outerTop = layered.outerInsets.calculateTopPadding()
    val outerEnd = layered.outerInsets.calculateEndPadding(layoutDirection)
    val outerBottom = layered.outerInsets.calculateBottomPadding()

    val middleInsets = layered.middleInsets
    val middlePath = middleInsets?.let {
        spec.toPath(
            size = size,
            density = density,
            layoutDirection = layoutDirection,
            insetStart = outerStart,
            insetTop = outerTop,
            insetEnd = outerEnd,
            insetBottom = outerBottom,
        )
    }

    val totalStart = outerStart + (middleInsets?.calculateStartPadding(layoutDirection) ?: 0.dp)
    val totalTop = outerTop + (middleInsets?.calculateTopPadding() ?: 0.dp)
    val totalEnd = outerEnd + (middleInsets?.calculateEndPadding(layoutDirection) ?: 0.dp)
    val totalBottom = outerBottom + (middleInsets?.calculateBottomPadding() ?: 0.dp)

    val innerPath = spec.toPath(
        size = size,
        density = density,
        layoutDirection = layoutDirection,
        insetStart = totalStart,
        insetTop = totalTop,
        insetEnd = totalEnd,
        insetBottom = totalBottom,
    )

    return CachedLayeredPaths(
        outerPath = outerPath,
        outerColor = layered.outerColor.takeOrElse { defaultBorderColor },
        middlePath = middlePath,
        middleColor = middleInsets?.let { layered.middleColor.takeOrElse { Color.White } },
        innerPath = innerPath,
    )
}

private fun computeTotalPadding(
    shape: Shape,
    borderStyle: PersonaBorderStyle,
    contentPadding: PaddingValues,
    applySafeInsets: Boolean,
    layoutDirection: LayoutDirection,
): PaddingValues {
    var start = contentPadding.calculateStartPadding(layoutDirection)
    var top = contentPadding.calculateTopPadding()
    var end = contentPadding.calculateEndPadding(layoutDirection)
    var bottom = contentPadding.calculateBottomPadding()

    if (applySafeInsets) {
        val safe = when (shape) {
            is NotchedRibbonShape -> shape.safeContentInsets()

            is SpeechBubbleShape -> {
                val base = shape.cutoutSpec.safeContentInsets()
                PaddingValues(
                    start = base.calculateStartPadding(layoutDirection) +
                        if (shape.tailEdge == TailEdge.Start) shape.tailWidth else 0.dp,
                    top = base.calculateTopPadding(),
                    end = base.calculateEndPadding(layoutDirection) +
                        if (shape.tailEdge == TailEdge.End) shape.tailWidth else 0.dp,
                    bottom = base.calculateBottomPadding(),
                )
            }

            is PersonaCutoutShape -> shape.cutoutSpec.safeContentInsets()

            else -> null
        }
        if (safe != null) {
            start += safe.calculateStartPadding(layoutDirection)
            top += safe.calculateTopPadding()
            end += safe.calculateEndPadding(layoutDirection)
            bottom += safe.calculateBottomPadding()
        }

        if (borderStyle is PersonaBorderStyle.Layered) {
            start += borderStyle.outerInsets.calculateStartPadding(layoutDirection)
            top += borderStyle.outerInsets.calculateTopPadding()
            end += borderStyle.outerInsets.calculateEndPadding(layoutDirection)
            bottom += borderStyle.outerInsets.calculateBottomPadding()
            borderStyle.middleInsets?.let { mid ->
                start += mid.calculateStartPadding(layoutDirection)
                top += mid.calculateTopPadding()
                end += mid.calculateEndPadding(layoutDirection)
                bottom += mid.calculateBottomPadding()
            }
        }
    }

    return PaddingValues(start = start, top = top, end = end, bottom = bottom)
}
