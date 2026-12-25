package be.kichi.personaui.components.input

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import be.kichi.personaui.core.feedback.PersonaFeedbackEvent
import be.kichi.personaui.core.primitive.PersonaText
import be.kichi.personaui.core.shape.PersonaCutouts
import be.kichi.personaui.core.shape.SlantedCutoutShape
import be.kichi.personaui.core.surface.PersonaSurface
import be.kichi.personaui.core.theme.PersonaBorderStyle
import be.kichi.personaui.core.theme.PersonaShadowSpec
import be.kichi.personaui.core.theme.PersonaTheme

private val NumericKeypadRows: List<List<String>> = listOf(
    listOf("1", "2", "3"),
    listOf("4", "5", "6"),
    listOf("7", "8", "9"),
    listOf("clear", "0", "backspace"),
)

/**
 * Slanted dark Persona PIN / passcode display field featuring rotated 45-degree diamond fill
 * indicators (or masked/plain tabular digits when [isVisible] is `true`), active & error border
 * highlights, optional [title], and an inline slanted visibility toggle plate.
 */
@Composable
public fun PersonaPinField(
    value: String,
    isVisible: Boolean,
    onToggleVisibility: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    isActive: Boolean = true,
    isError: Boolean = false,
    onClick: (() -> Unit)? = null,
    length: Int = 4,
    showLabel: String = "Show",
    hideLabel: String = "Hide",
) {
    val colors = PersonaTheme.colors
    val borders = PersonaTheme.borders
    val borderColor = when {
        isError -> colors.danger
        isActive -> colors.accentSecondary
        else -> colors.borderOnDark
    }
    val borderWidth = if (isActive || isError) borders.bold else borders.thin
    val shadow = if (isActive) PersonaShadowSpec.Standard else PersonaShadowSpec.Subtle

    val surfaceContent: @Composable () -> Unit = {
        if (title != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(PersonaTheme.spacing.xs),
                ) {
                    PersonaText(
                        text = title,
                        style = PersonaTheme.typography.caption,
                        color = when {
                            isError -> colors.danger
                            isActive -> colors.accentSecondary
                            else -> colors.onDarkMuted
                        },
                    )
                    PersonaPinDotsRow(
                        value = value,
                        length = length,
                        isVisible = isVisible,
                        isError = isError,
                    )
                }

                PersonaPinVisibilityToggle(
                    isVisible = isVisible,
                    showLabel = showLabel,
                    hideLabel = hideLabel,
                    onToggle = onToggleVisibility,
                )
            }
        } else {
            Box(
                modifier = Modifier.fillMaxWidth(),
            ) {
                PersonaPinDotsRow(
                    value = value,
                    length = length,
                    isVisible = isVisible,
                    isError = isError,
                    modifier = Modifier.align(Alignment.Center),
                )

                PersonaPinVisibilityToggle(
                    isVisible = isVisible,
                    showLabel = showLabel,
                    hideLabel = hideLabel,
                    onToggle = onToggleVisibility,
                    modifier = Modifier.align(Alignment.CenterEnd),
                )
            }
        }
    }

    if (onClick != null) {
        PersonaSurface(
            onClick = onClick,
            modifier = modifier,
            shape = SlantedCutoutShape(PersonaCutouts.RisingSubtle),
            backgroundColor = colors.surfaceDark,
            contentColor = colors.onDark,
            borderStyle = PersonaBorderStyle.Uniform(width = borderWidth, color = borderColor),
            shadow = shadow,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        ) {
            surfaceContent()
        }
    } else {
        PersonaSurface(
            modifier = modifier,
            shape = SlantedCutoutShape(PersonaCutouts.RisingSubtle),
            backgroundColor = colors.surfaceDark,
            contentColor = colors.onDark,
            borderStyle = PersonaBorderStyle.Uniform(width = borderWidth, color = borderColor),
            shadow = shadow,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        ) {
            surfaceContent()
        }
    }
}

/**
 * Tactile 3x4 slanted Persona numeric keypad with tabular digit plates, muted clear plate, and
 * `accentPrimary` backspace plate wired to [PersonaTheme.feedback].
 */
@Composable
public fun PersonaNumericKeypad(
    onKeyClick: (String) -> Unit,
    onBackspaceClick: () -> Unit,
    onClearClick: () -> Unit,
    modifier: Modifier = Modifier,
    clearLabel: String = "C",
    backspaceLabel: String = "⌫",
) {
    val colors = PersonaTheme.colors
    val feedback = PersonaTheme.feedback
    val spacing = PersonaTheme.spacing.sm

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(spacing),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        for (row in NumericKeypadRows) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                for (key in row) {
                    when (key) {
                        "clear" -> {
                            PersonaSurface(
                                onClick = {
                                    feedback.trigger(PersonaFeedbackEvent.Cancel)
                                    onClearClick()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(58.dp),
                                shape = SlantedCutoutShape(PersonaCutouts.SectionRibbon),
                                backgroundColor = colors.canvasElevated,
                                contentColor = colors.onDarkMuted,
                                borderStyle = PersonaBorderStyle.Uniform(
                                    width = PersonaTheme.borders.thin,
                                    color = colors.onDarkMuted.copy(alpha = 0.6f),
                                ),
                                shadow = PersonaShadowSpec.None,
                                contentPadding = PaddingValues(0.dp),
                                applySafeInsets = false,
                                contentAlignment = Alignment.Center,
                                role = Role.Button,
                            ) {
                                PersonaText(
                                    text = clearLabel,
                                    style = PersonaTheme.typography.title,
                                    color = colors.onDarkMuted,
                                )
                            }
                        }

                        "backspace" -> {
                            PersonaSurface(
                                onClick = {
                                    feedback.trigger(PersonaFeedbackEvent.Cancel)
                                    onBackspaceClick()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(58.dp),
                                shape = SlantedCutoutShape(PersonaCutouts.SectionRibbon),
                                backgroundColor = colors.accentPrimary,
                                contentColor = colors.onAccentPrimary,
                                borderStyle = PersonaBorderStyle.Uniform(
                                    width = PersonaTheme.borders.standard,
                                    color = colors.borderOnDark,
                                ),
                                shadow = PersonaShadowSpec.Subtle,
                                contentPadding = PaddingValues(0.dp),
                                applySafeInsets = false,
                                contentAlignment = Alignment.Center,
                                role = Role.Button,
                            ) {
                                PersonaText(
                                    text = backspaceLabel,
                                    style = PersonaTheme.typography.metricCard,
                                    color = colors.onAccentPrimary,
                                )
                            }
                        }

                        else -> {
                            PersonaKeypadDigitButton(
                                key = key,
                                onClick = onKeyClick,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PersonaKeypadDigitButton(
    key: String,
    onClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PersonaTheme.colors
    val feedback = PersonaTheme.feedback
    val handleClick = remember(key, onClick, feedback) {
        {
            feedback.trigger(PersonaFeedbackEvent.Select)
            onClick(key)
        }
    }

    PersonaSurface(
        onClick = handleClick,
        modifier = modifier.height(58.dp),
        shape = SlantedCutoutShape(PersonaCutouts.SectionRibbon),
        backgroundColor = colors.surfaceDark,
        contentColor = colors.onDark,
        borderStyle = PersonaBorderStyle.Uniform(
            width = PersonaTheme.borders.standard,
            color = colors.borderOnDark,
        ),
        shadow = PersonaShadowSpec.Subtle,
        contentPadding = PaddingValues(0.dp),
        applySafeInsets = false,
        contentAlignment = Alignment.Center,
        role = Role.Button,
    ) {
        PersonaText(
            text = key,
            style = PersonaTheme.typography.metricCard,
            color = colors.onDark,
            tabularNumbers = true,
        )
    }
}

@Composable
private fun PersonaPinDotsRow(
    value: String,
    length: Int,
    isVisible: Boolean,
    isError: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = PersonaTheme.colors
    Row(
        modifier = modifier.height(34.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        for (i in 0 until length) {
            val isFilled = i < value.length
            Box(
                modifier = Modifier.size(width = 28.dp, height = 34.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (isVisible && isFilled) {
                    PersonaText(
                        text = value[i].toString(),
                        style = PersonaTheme.typography.metricCard,
                        color = if (isError) colors.danger else colors.onDark,
                        tabularNumbers = true,
                        textAlign = TextAlign.Center,
                    )
                } else {
                    val fillColor = when {
                        isFilled && isError -> colors.danger
                        isFilled -> colors.accentPrimary
                        else -> colors.canvasElevated
                    }
                    val strokeColor = when {
                        isError -> colors.danger
                        isFilled -> colors.borderOnDark
                        else -> colors.onDarkMuted
                    }
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .graphicsLayer { rotationZ = 45f }
                            .background(fillColor, RectangleShape)
                            .border(width = 1.5.dp, color = strokeColor, shape = RectangleShape),
                    )
                }
            }
        }
    }
}

@Composable
private fun PersonaPinVisibilityToggle(
    isVisible: Boolean,
    showLabel: String,
    hideLabel: String,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PersonaTheme.colors
    val feedback = PersonaTheme.feedback
    PersonaSurface(
        onClick = {
            feedback.trigger(PersonaFeedbackEvent.Select)
            onToggle()
        },
        modifier = modifier,
        shape = SlantedCutoutShape(PersonaCutouts.SectionRibbon),
        backgroundColor = colors.surfacePaper,
        contentColor = colors.ink,
        borderStyle = PersonaBorderStyle.Uniform(
            width = PersonaTheme.borders.thin,
            color = colors.borderOnLight,
        ),
        shadow = PersonaShadowSpec.None,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
        applySafeInsets = false,
        role = Role.Button,
    ) {
        PersonaText(
            text = if (isVisible) hideLabel else showLabel,
            style = PersonaTheme.typography.label,
            color = colors.ink,
        )
    }
}
