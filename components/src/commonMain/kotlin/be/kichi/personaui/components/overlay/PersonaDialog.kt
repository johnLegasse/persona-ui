package be.kichi.personaui.components.overlay

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.zIndex
import be.kichi.personaui.components.chrome.PersonaTitleRibbon
import be.kichi.personaui.core.motion.personaCutIn
import be.kichi.personaui.core.surface.PersonaSurface
import be.kichi.personaui.core.theme.PersonaBorderStyle
import be.kichi.personaui.core.theme.PersonaShadowSpec
import be.kichi.personaui.core.theme.PersonaTheme

/**
 * High-contrast Persona modal dialog featuring a diagonal cut-in reveal, overlapping tilted
 * [PersonaTitleRibbon], slanted paper panel with bold ink border & hard shadow, and action row.
 *
 * Built on KMP-compatible Compose UI [Dialog] with built-in Back/Escape key and scrim dismissal.
 * When hosting inside a custom in-tree overlay or Navigation 3 dialog scene, use
 * [PersonaDialogCard] directly.
 */
@Composable
public fun PersonaDialog(
    title: String,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    titleBackgroundColor: Color = PersonaTheme.colors.accentPrimary,
    titleContentColor: Color = PersonaTheme.colors.onAccentPrimary,
    dismissOnBackPress: Boolean = true,
    dismissOnClickOutside: Boolean = true,
    confirmButton: (@Composable () -> Unit)? = null,
    dismissButton: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            dismissOnBackPress = dismissOnBackPress,
            dismissOnClickOutside = dismissOnClickOutside,
        ),
    ) {
        PersonaDialogCard(
            title = title,
            modifier = modifier,
            titleBackgroundColor = titleBackgroundColor,
            titleContentColor = titleContentColor,
            dismissButton = dismissButton,
            confirmButton = confirmButton,
            content = content,
        )
    }
}

/**
 * Windowless Persona dialog surface pairing a diagonal cut-in reveal, overlapping tilted
 * [PersonaTitleRibbon], slanted paper body with bold ink border & hard shadow, and trailing
 * action row. Useful inside custom in-tree dialog hosts (such as Navigation 3 dialog scenes) or
 * previews where a separate platform [Dialog] window is undesirable.
 */
@Composable
public fun PersonaDialogCard(
    title: String,
    modifier: Modifier = Modifier,
    titleBackgroundColor: Color = PersonaTheme.colors.accentPrimary,
    titleContentColor: Color = PersonaTheme.colors.onAccentPrimary,
    dismissButton: (@Composable () -> Unit)? = null,
    confirmButton: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = PersonaTheme.colors
    val spacing = PersonaTheme.spacing

    Box(
        modifier = modifier
            .widthIn(min = 280.dp, max = 440.dp)
            .fillMaxWidth()
            .personaCutIn(visible = true, slideOffsetX = (-24).dp, slideOffsetY = 16.dp),
    ) {
        PersonaSurface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 22.dp),
            shape = PersonaTheme.shapes.dialog,
            backgroundColor = colors.surfacePaper,
            contentColor = colors.ink,
            borderStyle = PersonaBorderStyle.Uniform(
                width = PersonaTheme.borders.bold,
                color = colors.borderOnLight,
            ),
            shadow = PersonaShadowSpec.Bold,
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 26.dp,
                bottom = 18.dp,
            ),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(spacing.md),
            ) {
                content()

                if (dismissButton != null || confirmButton != null) {
                    Spacer(modifier = Modifier.height(spacing.xs))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(spacing.sm, Alignment.End),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        dismissButton?.invoke()
                        confirmButton?.invoke()
                    }
                }
            }
        }

        PersonaTitleRibbon(
            title = title,
            rotationDegrees = -3f,
            backgroundColor = titleBackgroundColor,
            contentColor = titleContentColor,
            borderStyle = PersonaBorderStyle.Uniform(
                width = PersonaTheme.borders.standard,
                color = colors.borderOnDark,
            ),
            textStyle = PersonaTheme.typography.title,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
            modifier = Modifier
                .zIndex(1f)
                .offset(x = 10.dp, y = 0.dp),
        )
    }
}
