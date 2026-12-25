package be.kichi.personaui.components.input

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.computedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import be.kichi.personaui.components.chrome.PersonaSectionRibbon
import be.kichi.personaui.components.chrome.PersonaSectionRibbonStyle
import be.kichi.personaui.core.primitive.PersonaText
import be.kichi.personaui.core.shape.PersonaCutouts
import be.kichi.personaui.core.shape.SlantedCutoutShape
import be.kichi.personaui.core.surface.PersonaSurface
import be.kichi.personaui.core.theme.PersonaBorderStyle
import be.kichi.personaui.core.theme.PersonaShadowSpec
import be.kichi.personaui.core.theme.PersonaTheme

/**
 * Foundation-only Persona text input built on [BasicTextField] with [TextFieldState].
 *
 * Features an optional angled top label ribbon, slanted paper cutout box with focus/error border
 * snapping, custom `accentPrimary` cursor & selection handles, and supporting/error text.
 */
@Composable
public fun PersonaTextField(
    state: TextFieldState,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    supportingText: String? = null,
    isError: Boolean = false,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    lineLimits: TextFieldLineLimits = TextFieldLineLimits.SingleLine,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    interactionSource: MutableInteractionSource? = null,
) {
    val colors = PersonaTheme.colors
    val typography = PersonaTheme.typography
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val isFocused by resolvedInteraction.collectIsFocusedAsState()

    val selectionColors = remember(colors.accentPrimary) {
        TextSelectionColors(
            handleColor = colors.accentPrimary,
            backgroundColor = colors.accentPrimary.copy(alpha = 0.25f),
        )
    }
    val isEmpty by remember(state) { computedStateOf { state.text.isEmpty() } }

    PersonaTextFieldFrame(
        modifier = modifier,
        label = label,
        supportingText = supportingText,
        isError = isError,
        isFocused = isFocused,
        enabled = enabled,
    ) {
        CompositionLocalProvider(LocalTextSelectionColors provides selectionColors) {
            BasicTextField(
                state = state,
                modifier = Modifier.fillMaxWidth(),
                enabled = enabled,
                readOnly = readOnly,
                textStyle = typography.title.copy(
                    color = if (enabled) colors.ink else colors.onPaperMuted,
                ),
                keyboardOptions = keyboardOptions,
                lineLimits = lineLimits,
                interactionSource = resolvedInteraction,
                cursorBrush = SolidColor(if (isError) colors.danger else colors.accentPrimary),
                decorator = { innerTextField ->
                    PersonaTextFieldDecorator(
                        isEmpty = isEmpty,
                        placeholder = placeholder,
                        leadingIcon = leadingIcon,
                        trailingIcon = trailingIcon,
                        innerTextField = innerTextField,
                    )
                },
            )
        }
    }
}

@Composable
private fun PersonaTextFieldFrame(
    label: String?,
    supportingText: String?,
    isError: Boolean,
    isFocused: Boolean,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    fieldContent: @Composable () -> Unit,
) {
    val colors = PersonaTheme.colors
    val borders = PersonaTheme.borders

    val borderColor = when {
        !enabled -> colors.onPaperMuted
        isError -> colors.danger
        isFocused -> colors.accentPrimary
        else -> colors.borderOnLight
    }
    val borderWidth = if (isFocused || isError) borders.bold else borders.standard
    val errorSemantics = if (isError) {
        Modifier.semantics { error(supportingText ?: "Invalid input") }
    } else {
        Modifier
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(errorSemantics),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (label != null) {
            PersonaSectionRibbon(
                title = label,
                style = if (isFocused || isError) {
                    PersonaSectionRibbonStyle.DarkBordered
                } else {
                    PersonaSectionRibbonStyle.PaperOnDark
                },
                rotationDegrees = -1.2f,
            )
        }

        PersonaSurface(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 52.dp),
            shape = SlantedCutoutShape(PersonaCutouts.RisingSubtle),
            backgroundColor = if (enabled) colors.surfacePaper else colors.surfacePaper.copy(alpha = 0.7f),
            contentColor = colors.ink,
            borderStyle = PersonaBorderStyle.Uniform(width = borderWidth, color = borderColor),
            shadow = if (isFocused) PersonaShadowSpec.Standard else PersonaShadowSpec.Subtle,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            fieldContent()
        }

        if (supportingText != null) {
            Spacer(modifier = Modifier.height(1.dp))
            PersonaText(
                text = supportingText,
                style = PersonaTheme.typography.caption,
                color = if (isError) colors.danger else colors.onDarkMuted,
                modifier = Modifier.padding(horizontal = 6.dp),
            )
        }
    }
}

@Composable
private fun PersonaTextFieldDecorator(
    isEmpty: Boolean,
    placeholder: String?,
    leadingIcon: (@Composable () -> Unit)?,
    trailingIcon: (@Composable () -> Unit)?,
    innerTextField: @Composable () -> Unit,
) {
    val colors = PersonaTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leadingIcon != null) {
            leadingIcon()
            Spacer(modifier = Modifier.width(10.dp))
        }
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart,
        ) {
            if (isEmpty && placeholder != null) {
                PersonaText(
                    text = placeholder,
                    style = PersonaTheme.typography.body,
                    color = colors.onPaperMuted,
                )
            }
            innerTextField()
        }
        if (trailingIcon != null) {
            Spacer(modifier = Modifier.width(10.dp))
            trailingIcon()
        }
    }
}
