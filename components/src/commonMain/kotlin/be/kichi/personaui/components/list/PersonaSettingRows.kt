package be.kichi.personaui.components.list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import be.kichi.personaui.components.feedback.PersonaSkeleton
import be.kichi.personaui.components.input.PersonaSwitch
import be.kichi.personaui.core.feedback.PersonaFeedbackEvent
import be.kichi.personaui.core.primitive.PersonaText
import be.kichi.personaui.core.theme.LocalPersonaContentColor
import be.kichi.personaui.core.theme.PersonaTheme

/**
 * Standard Persona settings / preference row supporting an optional muted overline [label],
 * primary [title] (or [PersonaSkeleton] loading shimmer when [isLoading] is `true`), click
 * feedback, and an automatic trailing angular chevron (or custom [trailingContent]).
 *
 * Adapts automatically to both `surfacePaper` and `surfaceDark` parent containers via
 * [LocalPersonaContentColor].
 */
@Composable
public fun PersonaSettingRow(
    title: String,
    modifier: Modifier = Modifier,
    label: String? = null,
    isLoading: Boolean = false,
    onClick: (() -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
) {
    val colors = PersonaTheme.colors
    val contentColor = LocalPersonaContentColor.current
    val secondaryColor = if (contentColor == colors.ink) colors.onPaperMuted else colors.onDarkMuted
    val feedback = PersonaTheme.feedback
    val verticalPadding = if (label != null) 14.dp else 18.dp

    val clickModifier = if (onClick != null) {
        Modifier.clickable {
            feedback.trigger(PersonaFeedbackEvent.Select)
            onClick()
        }
    } else {
        Modifier
    }

    Row(
        modifier = modifier
            .then(clickModifier)
            .fillMaxWidth()
            .padding(horizontal = PersonaTheme.spacing.md, vertical = verticalPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            if (label != null) {
                PersonaText(
                    text = label,
                    style = PersonaTheme.typography.caption,
                    color = secondaryColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (isLoading) {
                PersonaSkeleton(
                    modifier = Modifier
                        .fillMaxWidth(0.55f)
                        .height(20.dp),
                )
            } else {
                PersonaText(
                    text = title,
                    style = PersonaTheme.typography.title,
                    color = contentColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        if (trailingContent != null) {
            trailingContent()
        } else if (onClick != null) {
            PersonaRightChevronGlyph(
                color = secondaryColor,
                modifier = Modifier
                    .padding(start = 8.dp)
                    .size(18.dp),
            )
        }
    }
}

/**
 * Accessible full-row preference switch combining merged `Role.Switch` row semantics, adaptive
 * border contrast for paper/dark containers, haptic feedback, and optional [supportingContent].
 */
@Composable
public fun PersonaToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    supportingContent: (@Composable () -> Unit)? = null,
) {
    val colors = PersonaTheme.colors
    val contentColor = LocalPersonaContentColor.current
    val switchBorderColor = if (contentColor == colors.ink) colors.borderOnLight else colors.borderOnDark
    val feedback = PersonaTheme.feedback
    val handleToggle: (Boolean) -> Unit = { newChecked ->
        feedback.trigger(PersonaFeedbackEvent.Select)
        onCheckedChange(newChecked)
    }

    Column(
        modifier = modifier
            .toggleable(
                value = checked,
                role = Role.Switch,
                onValueChange = handleToggle,
            )
            .fillMaxWidth()
            .padding(horizontal = PersonaTheme.spacing.md, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PersonaText(
                text = title,
                modifier = Modifier.weight(1f),
                color = contentColor,
                style = PersonaTheme.typography.title,
            )
            PersonaSwitch(
                checked = checked,
                onCheckedChange = null,
                borderColor = switchBorderColor,
            )
        }
        supportingContent?.invoke()
    }
}

@Composable
private fun PersonaRightChevronGlyph(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Spacer(
        modifier = modifier.drawWithCache {
            val w = size.width
            val h = size.height
            val path = Path().apply {
                moveTo(w * 0.34f, h * 0.18f)
                lineTo(w * 0.70f, h * 0.50f)
                lineTo(w * 0.34f, h * 0.82f)
            }
            val stroke = Stroke(
                width = (size.minDimension * 0.14f).coerceAtLeast(2f),
                cap = StrokeCap.Square,
                join = StrokeJoin.Miter,
            )
            onDrawBehind {
                drawPath(path = path, color = color, style = stroke)
            }
        },
    )
}
