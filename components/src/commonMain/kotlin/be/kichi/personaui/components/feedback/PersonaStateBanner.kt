package be.kichi.personaui.components.feedback

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import be.kichi.personaui.components.callout.PersonaDialogueCallout
import be.kichi.personaui.components.control.PersonaButton
import be.kichi.personaui.components.control.PersonaButtonVariant
import be.kichi.personaui.core.primitive.PersonaText
import be.kichi.personaui.core.theme.PersonaTheme

/** Semantic mood for [PersonaStateBanner]. */
@Immutable
public enum class PersonaStateTone {
    Empty,
    Error,
    Offline,
}

/**
 * Turnkey Empty / Error / Offline screen state composing [PersonaDialogueCallout] (with optional
 * mascot artwork) and an optional recovery [PersonaButton].
 */
@Composable
public fun PersonaStateBanner(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    tone: PersonaStateTone = PersonaStateTone.Empty,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    mascot: (@Composable BoxScope.() -> Unit)? = null,
) {
    val colors = PersonaTheme.colors
    val typography = PersonaTheme.typography
    val spacing = PersonaTheme.spacing

    val backingColor = when (tone) {
        PersonaStateTone.Empty -> colors.accentSecondary
        PersonaStateTone.Error -> colors.danger
        PersonaStateTone.Offline -> colors.accentPrimary
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        PersonaDialogueCallout(
            backingShardColor = backingColor,
            mascot = mascot,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
                PersonaText(
                    text = title,
                    style = typography.sectionRibbon,
                    color = if (tone == PersonaStateTone.Error) colors.danger else colors.ink,
                )
                PersonaText(
                    text = message,
                    style = typography.body,
                    color = colors.ink,
                )
            }
        }

        if (actionLabel != null && onActionClick != null) {
            PersonaButton(
                text = actionLabel,
                onClick = onActionClick,
                variant = if (tone == PersonaStateTone.Error) {
                    PersonaButtonVariant.Danger
                } else {
                    PersonaButtonVariant.Primary
                },
                showTrailingChevron = true,
            )
        }
    }
}
