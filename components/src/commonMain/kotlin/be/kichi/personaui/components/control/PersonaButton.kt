package be.kichi.personaui.components.control

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import be.kichi.personaui.core.primitive.PersonaText
import be.kichi.personaui.core.shape.PersonaCutoutShape
import be.kichi.personaui.core.surface.PersonaSurface
import be.kichi.personaui.core.theme.PersonaBorderStyle
import be.kichi.personaui.core.theme.PersonaShadowSpec
import be.kichi.personaui.core.theme.PersonaTheme

/**
 * Semantic visual variants for [PersonaButton].
 */
@Immutable
public enum class PersonaButtonVariant {
    /** High-impact brand CTA (`accentPrimary` fill + crisp contrast border, Ref Screen 3 *Adjust Budget*). */
    Primary,

    /** High-energy highlight CTA (`accentSecondary` fill + bold ink border). */
    Secondary,

    /** Crisp paper button (`surfacePaper` fill + bold ink border). */
    Paper,

    /** Dark void button framed by a crisp light outline. */
    OutlineDark,

    /** High-contrast destructive / alert CTA (`danger` fill + crisp contrast border). */
    Danger,
}

/**
 * Skewed parallelogram CTA button (Ref Screen 3 *Adjust Budget >*) featuring a crisp contrast
 * outline, zero-blur hard offset shadow that snaps down on press, optional leading icon, and
 * optional signature trailing directional chevron (`>`).
 */
@Composable
public fun PersonaButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: PersonaButtonVariant = PersonaButtonVariant.Primary,
    enabled: Boolean = true,
    showTrailingChevron: Boolean = false,
    shape: PersonaCutoutShape = PersonaTheme.shapes.button,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
    leadingIcon: (@Composable () -> Unit)? = null,
    interactionSource: MutableInteractionSource? = null,
) {
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val isPressed by resolvedInteraction.collectIsPressedAsState()
    val palette = resolveButtonPalette(variant = variant, enabled = enabled)

    PersonaSurface(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minWidth = 88.dp, minHeight = 50.dp),
        enabled = enabled,
        shape = shape,
        backgroundColor = palette.containerColor,
        contentColor = palette.contentColor,
        borderStyle = PersonaBorderStyle.Uniform(
            width = PersonaTheme.borders.standard,
            color = palette.borderColor,
        ),
        shadow = if (isPressed || !enabled) PersonaShadowSpec.None else PersonaShadowSpec.Standard,
        contentPadding = contentPadding,
        contentAlignment = Alignment.Center,
        role = Role.Button,
        interactionSource = resolvedInteraction,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (leadingIcon != null) {
                leadingIcon()
                Spacer(modifier = Modifier.width(PersonaTheme.spacing.sm))
            }

            PersonaText(
                text = text,
                style = PersonaTheme.typography.title,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            if (showTrailingChevron) {
                Spacer(modifier = Modifier.width(PersonaTheme.spacing.md))
                PersonaDirectionalChevron(
                    color = palette.chevronColor,
                    modifier = Modifier.size(width = 16.dp, height = 18.dp),
                )
            }
        }
    }
}

@Composable
private fun PersonaDirectionalChevron(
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

private data class ButtonPalette(
    val containerColor: Color,
    val contentColor: Color,
    val borderColor: Color,
    val chevronColor: Color,
)

@Composable
private fun resolveButtonPalette(
    variant: PersonaButtonVariant,
    enabled: Boolean,
): ButtonPalette {
    val colors = PersonaTheme.colors
    val active = when (variant) {
        PersonaButtonVariant.Primary -> ButtonPalette(
            containerColor = colors.accentPrimary,
            contentColor = colors.onAccentPrimary,
            borderColor = colors.borderOnDark,
            chevronColor = colors.ink,
        )

        PersonaButtonVariant.Secondary -> ButtonPalette(
            containerColor = colors.accentSecondary,
            contentColor = colors.onAccentSecondary,
            borderColor = colors.borderOnLight,
            chevronColor = colors.onAccentSecondary,
        )

        PersonaButtonVariant.Paper -> ButtonPalette(
            containerColor = colors.surfacePaper,
            contentColor = colors.ink,
            borderColor = colors.borderOnLight,
            chevronColor = colors.accentPrimary,
        )

        PersonaButtonVariant.OutlineDark -> ButtonPalette(
            containerColor = colors.surfaceDark,
            contentColor = colors.onDark,
            borderColor = colors.borderOnDark,
            chevronColor = colors.accentPrimary,
        )

        PersonaButtonVariant.Danger -> ButtonPalette(
            containerColor = colors.danger,
            contentColor = colors.onDanger,
            borderColor = colors.borderOnDark,
            chevronColor = colors.ink,
        )
    }

    if (enabled) return active

    return active.copy(
        containerColor = colors.canvasElevated,
        contentColor = colors.onDarkMuted,
        borderColor = colors.onDarkMuted.copy(alpha = 0.5f),
        chevronColor = colors.onDarkMuted,
    )
}
