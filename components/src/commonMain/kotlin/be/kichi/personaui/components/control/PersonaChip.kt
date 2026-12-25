package be.kichi.personaui.components.control

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import be.kichi.personaui.core.primitive.PersonaText
import be.kichi.personaui.core.shape.PersonaCutoutShape
import be.kichi.personaui.core.surface.PersonaSurface
import be.kichi.personaui.core.theme.PersonaBorderStyle
import be.kichi.personaui.core.theme.PersonaShadowSpec
import be.kichi.personaui.core.theme.PersonaTheme

/**
 * Compact slanted selectable tag/filter chip that flips sharply between `surfacePaper` (unselected)
 * and `accentPrimary` (selected) while guaranteeing an accessible `>= 48.dp` vertical touch area.
 */
@Composable
public fun PersonaChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: PersonaCutoutShape = PersonaTheme.shapes.segment,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    interactionSource: MutableInteractionSource? = null,
) {
    val colors = PersonaTheme.colors
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }

    val backgroundColor = when {
        !enabled -> colors.canvasElevated
        selected -> colors.accentPrimary
        else -> colors.surfacePaper
    }
    val contentColor = when {
        !enabled -> colors.onDarkMuted
        selected -> colors.onAccentPrimary
        else -> colors.ink
    }
    val borderColor = when {
        !enabled -> colors.onDarkMuted.copy(alpha = 0.5f)
        selected -> colors.borderOnDark
        else -> colors.borderOnLight
    }

    Box(
        modifier = modifier.defaultMinSize(minHeight = 48.dp),
        contentAlignment = Alignment.Center,
    ) {
        PersonaSurface(
            onClick = onClick,
            modifier = Modifier
                .defaultMinSize(minHeight = 36.dp)
                .semantics { this.selected = selected },
            enabled = enabled,
            shape = shape,
            backgroundColor = backgroundColor,
            contentColor = contentColor,
            borderStyle = PersonaBorderStyle.Uniform(
                width = PersonaTheme.borders.thin,
                color = borderColor,
            ),
            shadow = if (selected && enabled) PersonaShadowSpec.Subtle else PersonaShadowSpec.None,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center,
            role = Role.Checkbox,
            interactionSource = resolvedInteraction,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                if (leadingIcon != null) {
                    leadingIcon()
                    Spacer(modifier = Modifier.width(6.dp))
                }
                PersonaText(
                    text = label,
                    style = PersonaTheme.typography.label,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (trailingIcon != null) {
                    Spacer(modifier = Modifier.width(6.dp))
                    trailingIcon()
                }
            }
        }
    }
}
