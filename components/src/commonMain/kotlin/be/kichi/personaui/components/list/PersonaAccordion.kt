package be.kichi.personaui.components.list

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import be.kichi.personaui.components.card.PersonaCard
import be.kichi.personaui.components.card.PersonaCardTone
import be.kichi.personaui.core.feedback.PersonaFeedbackEvent
import be.kichi.personaui.core.shape.PersonaCutouts
import be.kichi.personaui.core.theme.PersonaShadowSpec
import be.kichi.personaui.core.theme.PersonaTheme

/**
 * Surface contrast tone for the collapsible body of [PersonaAccordion].
 */
@Immutable
public enum class PersonaAccordionStyle {
    /** High-contrast paper body panel framed below the dark slanted header. */
    PaperBody,

    /** Obsidian body panel framed below the dark slanted header. */
    DarkBody,
}

/**
 * Pure state reducer for single- or multi-expand accordion groups.
 *
 * When [exclusive] is `true`, opening [toggledId] collapses all other items (returning `setOf(toggledId)`),
 * and tapping the currently open item collapses it (`emptySet()`). When `false`, items toggle
 * independently.
 */
public fun toggleAccordionIds(
    expandedIds: Set<String>,
    toggledId: String,
    exclusive: Boolean = false,
): Set<String> = when {
    toggledId in expandedIds -> expandedIds - toggledId
    exclusive -> setOf(toggledId)
    else -> expandedIds + toggledId
}

/**
 * Animated expandable/collapsible Persona section combining [PersonaCollapsibleSectionHeader] with
 * a slanted [PersonaCard] body panel.
 *
 * Automatically triggers [PersonaFeedbackEvent.Select] on toggle, publishes expanded/collapsed
 * accessibility semantics, and switches to instant disclosure when [PersonaTheme.reducedMotion]
 * is enabled.
 */
@Composable
public fun PersonaAccordion(
    title: String,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    style: PersonaAccordionStyle = PersonaAccordionStyle.PaperBody,
    headerTrailingContent: (@Composable () -> Unit)? = null,
    bodyPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val feedback = PersonaTheme.feedback
    val reducedMotion = PersonaTheme.reducedMotion
    val bodyTone = when (style) {
        PersonaAccordionStyle.PaperBody -> PersonaCardTone.Paper
        PersonaAccordionStyle.DarkBody -> PersonaCardTone.Dark
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics {
                stateDescription = if (expanded) "Expanded" else "Collapsed"
            },
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        PersonaCollapsibleSectionHeader(
            badgeText = title,
            subtitle = subtitle,
            isExpanded = expanded,
            onToggle = {
                feedback.trigger(PersonaFeedbackEvent.Select)
                onExpandedChange(!expanded)
            },
            trailingContent = headerTrailingContent,
        )

        if (reducedMotion) {
            if (expanded) {
                AccordionBodyCard(
                    tone = bodyTone,
                    contentPadding = bodyPadding,
                    content = content,
                )
            }
        } else {
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut(),
            ) {
                AccordionBodyCard(
                    tone = bodyTone,
                    contentPadding = bodyPadding,
                    content = content,
                )
            }
        }
    }
}

@Composable
private fun AccordionBodyCard(
    tone: PersonaCardTone,
    contentPadding: PaddingValues,
    content: @Composable ColumnScope.() -> Unit,
) {
    PersonaCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp),
        tone = tone,
        cutoutSpec = PersonaCutouts.FallingSubtle,
        shadow = PersonaShadowSpec.Subtle,
        contentPadding = contentPadding,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            content = content,
        )
    }
}
