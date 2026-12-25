package be.kichi.personaui.components.control

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import be.kichi.personaui.core.primitive.PersonaText
import be.kichi.personaui.core.shape.CutoutSpec
import be.kichi.personaui.core.shape.PersonaStarburstShape
import be.kichi.personaui.core.shape.SlantedCutoutShape
import be.kichi.personaui.core.surface.PersonaSurface
import be.kichi.personaui.core.theme.PersonaBorderStyle
import be.kichi.personaui.core.theme.PersonaShadowSpec
import be.kichi.personaui.core.theme.PersonaTheme

/**
 * Semantic color styles for [PersonaFab] and [PersonaExtendedFab].
 */
@Immutable
public enum class PersonaFabStyle {
    /** High-impact brand FAB (`accentPrimary` fill + layered white/ink frame). */
    Primary,

    /** Vivid highlight FAB (`accentSecondary` fill + bold ink frame). */
    Secondary,

    /** Crisp paper FAB (`surfacePaper` fill + bold ink frame). */
    Paper,

    /** Obsidian FAB (`surfaceDark` fill + crisp light frame). */
    Dark,
}

/**
 * Geometric silhouette variants for [PersonaFab].
 */
@Immutable
public enum class PersonaFabShape {
    /** Signature slanted Persona cutout polygon. */
    Cutout,

    /** Dramatic 12-point Persona 5 starburst seal. */
    Starburst,
}

/**
 * Size presets for [PersonaFab].
 */
@Immutable
public enum class PersonaFabSize(
    public val containerSize: Dp,
    public val iconSize: Dp,
) {
    Small(containerSize = 48.dp, iconSize = 20.dp),
    Standard(containerSize = 56.dp, iconSize = 24.dp),
    Large(containerSize = 68.dp, iconSize = 28.dp),
}

private val FabCutoutSpec = CutoutSpec(
    topStartOffsetY = 5.dp,
    topEndOffsetY = 0.dp,
    bottomStartOffsetY = 0.dp,
    bottomEndOffsetY = 5.dp,
    topStartOffsetX = 4.dp,
    bottomEndOffsetX = 4.dp,
)

private val ExtendedFabCutoutSpec = CutoutSpec(
    topStartOffsetY = 4.dp,
    topEndOffsetY = 0.dp,
    bottomStartOffsetY = 0.dp,
    bottomEndOffsetY = 4.dp,
    topStartOffsetX = 8.dp,
    bottomEndOffsetX = 8.dp,
)

private val StarburstFabShape = PersonaStarburstShape(
    points = 12,
    innerRadiusRatio = 0.78f,
    seed = 17,
)

private val FabPressOffsetDp = 2.dp
private val ExtendedFabMinHeight = 56.dp

/**
 * Skewed Persona floating action button with zero-blur hard offset shadow that snaps down on
 * press, optional P5R [PersonaFabShape.Starburst] silhouette, and full accessibility semantics.
 */
@Composable
public fun PersonaFab(
    onClick: () -> Unit,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    style: PersonaFabStyle = PersonaFabStyle.Primary,
    size: PersonaFabSize = PersonaFabSize.Standard,
    shape: PersonaFabShape = PersonaFabShape.Cutout,
    interactionSource: MutableInteractionSource? = null,
    icon: @Composable () -> Unit,
) {
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val isPressed by resolvedInteraction.collectIsPressedAsState()
    val palette = resolveFabPalette(style = style, enabled = enabled)
    val resolvedShape: Shape = remember(shape) {
        when (shape) {
            PersonaFabShape.Cutout -> SlantedCutoutShape(FabCutoutSpec)
            PersonaFabShape.Starburst -> StarburstFabShape
        }
    }
    val semanticsModifier = if (contentDescription != null) {
        Modifier.semantics { this.contentDescription = contentDescription }
    } else {
        Modifier
    }

    PersonaSurface(
        onClick = onClick,
        modifier = modifier
            .size(size.containerSize)
            .graphicsLayer {
                if (isPressed && enabled) {
                    val shift = FabPressOffsetDp.toPx()
                    translationX = shift
                    translationY = shift
                }
            }
            .then(semanticsModifier),
        enabled = enabled,
        shape = resolvedShape,
        backgroundColor = palette.containerColor,
        contentColor = palette.contentColor,
        borderStyle = palette.borderStyle,
        shadow = when {
            !enabled -> PersonaShadowSpec.None
            isPressed -> PersonaShadowSpec.Subtle
            else -> PersonaShadowSpec.Bold
        },
        contentPadding = PaddingValues(0.dp),
        applySafeInsets = false,
        contentAlignment = Alignment.Center,
        role = Role.Button,
        interactionSource = resolvedInteraction,
    ) {
        Box(
            modifier = Modifier.size(size.iconSize),
            contentAlignment = Alignment.Center,
        ) {
            icon()
        }
    }
}

/**
 * Skewed Persona extended floating action button pairing a leading [icon], high-contrast label
 * [text] that collapses cleanly when [expanded] is `false`, optional signature trailing chevron,
 * and hard offset press-snap physics.
 */
@Composable
public fun PersonaExtendedFab(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    expanded: Boolean = true,
    style: PersonaFabStyle = PersonaFabStyle.Primary,
    showTrailingChevron: Boolean = false,
    contentDescription: String? = null,
    interactionSource: MutableInteractionSource? = null,
    icon: @Composable () -> Unit,
) {
    val reducedMotion = PersonaTheme.reducedMotion
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val isPressed by resolvedInteraction.collectIsPressedAsState()
    val palette = resolveFabPalette(style = style, enabled = enabled)
    val resolvedShape = remember { SlantedCutoutShape(ExtendedFabCutoutSpec) }
    val resolvedContentDescription = contentDescription ?: if (!expanded) text else null
    val semanticsModifier = if (resolvedContentDescription != null) {
        Modifier.semantics { this.contentDescription = resolvedContentDescription }
    } else {
        Modifier
    }

    PersonaSurface(
        onClick = onClick,
        modifier = modifier
            .defaultMinSize(minWidth = ExtendedFabMinHeight, minHeight = ExtendedFabMinHeight)
            .graphicsLayer {
                if (isPressed && enabled) {
                    val shift = FabPressOffsetDp.toPx()
                    translationX = shift
                    translationY = shift
                }
            }
            .then(semanticsModifier),
        enabled = enabled,
        shape = resolvedShape,
        backgroundColor = palette.containerColor,
        contentColor = palette.contentColor,
        borderStyle = palette.borderStyle,
        shadow = when {
            !enabled -> PersonaShadowSpec.None
            isPressed -> PersonaShadowSpec.Subtle
            else -> PersonaShadowSpec.Bold
        },
        contentPadding = PaddingValues(
            horizontal = if (expanded) 18.dp else 14.dp,
            vertical = 12.dp,
        ),
        applySafeInsets = false,
        contentAlignment = Alignment.Center,
        role = Role.Button,
        interactionSource = resolvedInteraction,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            icon()

            if (reducedMotion) {
                if (expanded) {
                    ExtendedFabLabelContent(
                        text = text,
                        showTrailingChevron = showTrailingChevron,
                        chevronColor = palette.chevronColor,
                    )
                }
            } else {
                AnimatedVisibility(
                    visible = expanded,
                    enter = expandHorizontally(expandFrom = Alignment.Start) + fadeIn(),
                    exit = shrinkHorizontally(shrinkTowards = Alignment.Start) + fadeOut(),
                ) {
                    ExtendedFabLabelContent(
                        text = text,
                        showTrailingChevron = showTrailingChevron,
                        chevronColor = palette.chevronColor,
                    )
                }
            }
        }
    }
}

@Composable
private fun ExtendedFabLabelContent(
    text: String,
    showTrailingChevron: Boolean,
    chevronColor: Color,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Spacer(modifier = Modifier.width(PersonaTheme.spacing.sm))
        PersonaText(
            text = text,
            style = PersonaTheme.typography.title,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (showTrailingChevron) {
            Spacer(modifier = Modifier.width(PersonaTheme.spacing.sm))
            FabDirectionalChevron(
                color = chevronColor,
                modifier = Modifier.size(width = 14.dp, height = 16.dp),
            )
        }
    }
}

@Composable
private fun FabDirectionalChevron(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Spacer(
        modifier = modifier.drawWithCache {
            val w = size.width
            val h = size.height
            val path = Path().apply {
                moveTo(w * 0.08f, h * 0.06f)
                lineTo(w * 0.96f, h * 0.50f)
                lineTo(w * 0.08f, h * 0.94f)
                lineTo(w * 0.08f, h * 0.68f)
                lineTo(w * 0.46f, h * 0.50f)
                lineTo(w * 0.08f, h * 0.32f)
                close()
            }
            onDrawBehind {
                drawPath(path = path, color = color)
            }
        },
    )
}

private data class FabPalette(
    val containerColor: Color,
    val contentColor: Color,
    val borderStyle: PersonaBorderStyle,
    val chevronColor: Color,
)

@Composable
private fun resolveFabPalette(
    style: PersonaFabStyle,
    enabled: Boolean,
): FabPalette {
    val colors = PersonaTheme.colors
    val borders = PersonaTheme.borders
    if (!enabled) {
        return FabPalette(
            containerColor = colors.canvasElevated,
            contentColor = colors.onDarkMuted,
            borderStyle = PersonaBorderStyle.Uniform(
                width = borders.standard,
                color = colors.onDarkMuted.copy(alpha = 0.5f),
            ),
            chevronColor = colors.onDarkMuted,
        )
    }

    return when (style) {
        PersonaFabStyle.Primary -> FabPalette(
            containerColor = colors.accentPrimary,
            contentColor = colors.onAccentPrimary,
            borderStyle = PersonaBorderStyle.Uniform(
                width = borders.bold,
                color = colors.borderOnDark,
            ),
            chevronColor = colors.ink,
        )

        PersonaFabStyle.Secondary -> FabPalette(
            containerColor = colors.accentSecondary,
            contentColor = colors.onAccentSecondary,
            borderStyle = PersonaBorderStyle.Uniform(
                width = borders.bold,
                color = colors.borderOnLight,
            ),
            chevronColor = colors.onAccentSecondary,
        )

        PersonaFabStyle.Paper -> FabPalette(
            containerColor = colors.surfacePaper,
            contentColor = colors.ink,
            borderStyle = PersonaBorderStyle.Uniform(
                width = borders.bold,
                color = colors.borderOnLight,
            ),
            chevronColor = colors.accentPrimary,
        )

        PersonaFabStyle.Dark -> FabPalette(
            containerColor = colors.surfaceDark,
            contentColor = colors.onDark,
            borderStyle = PersonaBorderStyle.Uniform(
                width = borders.bold,
                color = colors.borderOnDark,
            ),
            chevronColor = colors.accentPrimary,
        )
    }
}
