package be.kichi.personaui.components.input

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.computedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import be.kichi.personaui.components.control.PersonaActionPlate
import be.kichi.personaui.core.feedback.PersonaFeedbackEvent
import be.kichi.personaui.core.primitive.PersonaText
import be.kichi.personaui.core.shape.PersonaCutouts
import be.kichi.personaui.core.shape.SlantedCutoutShape
import be.kichi.personaui.core.surface.PersonaSurface
import be.kichi.personaui.core.theme.PersonaBorderStyle
import be.kichi.personaui.core.theme.PersonaShadowSpec
import be.kichi.personaui.core.theme.PersonaTheme

/**
 * Surface contrast presets for [PersonaSearchBar].
 */
@Immutable
public enum class PersonaSearchBarStyle {
    /** High-contrast paper cutout bar (`surfacePaper` fill with `ink` typography). */
    Paper,

    /** Obsidian cutout bar (`surfaceDark` fill with `onDark` typography). */
    Dark,
}

/**
 * Tokenized case-insensitive search matcher.
 *
 * Splits [query] on whitespace and returns `true` when every token appears as a substring in at
 * least one non-null entry of [fields]. Blank queries always return `true`.
 */
public fun matchesSearchQuery(query: String, vararg fields: String?): Boolean {
    val trimmed = query.trim()
    if (trimmed.isEmpty()) return true
    val tokens = trimmed.split(Regex("\\s+")).filter { it.isNotEmpty() }
    if (tokens.isEmpty()) return true
    val nonNullFields = fields.filterNotNull()
    if (nonNullFields.isEmpty()) return false
    return tokens.all { token ->
        nonNullFields.any { field -> field.contains(token, ignoreCase = true) }
    }
}

/**
 * Foundation-only Persona slanted search bar built on [BasicTextField] + [TextFieldState].
 *
 * Includes a custom Foundation magnifying-glass glyph by default (no Material Icons dependency),
 * focus-reactive bold accent border & hard shadow, an automatic slanted clear button when text
 * is non-empty, IME Search action handling, and an optional [trailingContent] slot (e.g., filter
 * action plate or live result badge).
 */
@Composable
public fun PersonaSearchBar(
    state: TextFieldState,
    modifier: Modifier = Modifier,
    placeholder: String = "Search",
    enabled: Boolean = true,
    style: PersonaSearchBarStyle = PersonaSearchBarStyle.Paper,
    onSearch: ((String) -> Unit)? = null,
    onClear: (() -> Unit)? = null,
    clearContentDescription: String = "Clear search",
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    interactionSource: MutableInteractionSource? = null,
) {
    val colors = PersonaTheme.colors
    val borders = PersonaTheme.borders
    val typography = PersonaTheme.typography
    val feedback = PersonaTheme.feedback
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val isFocused by resolvedInteraction.collectIsFocusedAsState()
    val isEmpty by remember(state) { computedStateOf { state.text.isEmpty() } }

    val palette = resolveSearchBarPalette(style = style, enabled = enabled, isFocused = isFocused)
    val selectionColors = remember(colors.accentPrimary) {
        TextSelectionColors(
            handleColor = colors.accentPrimary,
            backgroundColor = colors.accentPrimary.copy(alpha = 0.25f),
        )
    }

    PersonaSurface(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 50.dp),
        shape = SlantedCutoutShape(PersonaCutouts.RisingSubtle),
        backgroundColor = palette.backgroundColor,
        contentColor = palette.textColor,
        borderStyle = PersonaBorderStyle.Uniform(
            width = if (isFocused) borders.bold else borders.standard,
            color = palette.borderColor,
        ),
        shadow = if (isFocused) PersonaShadowSpec.Standard else PersonaShadowSpec.Subtle,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        CompositionLocalProvider(LocalTextSelectionColors provides selectionColors) {
            BasicTextField(
                state = state,
                modifier = Modifier.fillMaxWidth(),
                enabled = enabled,
                textStyle = typography.title.copy(color = palette.textColor),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                onKeyboardAction = onSearch?.let { submit ->
                    { submit(state.text.toString()) }
                },
                lineLimits = TextFieldLineLimits.SingleLine,
                interactionSource = resolvedInteraction,
                cursorBrush = SolidColor(colors.accentPrimary),
                decorator = { innerTextField ->
                    SearchBarDecorator(
                        isEmpty = isEmpty,
                        enabled = enabled,
                        placeholder = placeholder,
                        palette = palette,
                        clearContentDescription = clearContentDescription,
                        onClearClick = {
                            feedback.trigger(PersonaFeedbackEvent.Select)
                            state.clearText()
                            onClear?.invoke()
                        },
                        leadingIcon = leadingIcon,
                        trailingContent = trailingContent,
                        innerTextField = innerTextField,
                    )
                },
            )
        }
    }
}

@Composable
private fun SearchBarDecorator(
    isEmpty: Boolean,
    enabled: Boolean,
    placeholder: String,
    palette: SearchBarPalette,
    clearContentDescription: String,
    onClearClick: () -> Unit,
    leadingIcon: (@Composable () -> Unit)?,
    trailingContent: (@Composable () -> Unit)?,
    innerTextField: @Composable () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leadingIcon != null) {
            leadingIcon()
        } else {
            SearchMagnifierGlyph(color = palette.iconColor)
        }

        Spacer(modifier = Modifier.width(10.dp))

        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart,
        ) {
            if (isEmpty && placeholder.isNotEmpty()) {
                PersonaText(
                    text = placeholder,
                    style = PersonaTheme.typography.body,
                    color = palette.placeholderColor,
                    maxLines = 1,
                )
            }
            innerTextField()
        }

        if (!isEmpty && enabled) {
            Spacer(modifier = Modifier.width(8.dp))
            PersonaActionPlate(
                onClick = onClearClick,
                contentDescription = clearContentDescription,
                backgroundColor = palette.clearBg,
                contentColor = palette.clearFg,
                borderColor = palette.clearBorder,
                minSize = 30.dp,
            ) {
                ClearCrossGlyph(color = palette.clearFg)
            }
        }

        if (trailingContent != null) {
            Spacer(modifier = Modifier.width(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                trailingContent()
            }
        }
    }
}

@Composable
private fun SearchMagnifierGlyph(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Spacer(
        modifier = modifier
            .size(18.dp)
            .drawWithCache {
                val strokeWidth = 2.25.dp.toPx()
                val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Square)
                val radius = size.minDimension * 0.30f
                val cx = size.width * 0.42f
                val cy = size.height * 0.42f
                val handleStart = Offset(cx + radius * 0.72f, cy + radius * 0.72f)
                val handleEnd = Offset(size.width * 0.90f, size.height * 0.90f)
                onDrawBehind {
                    drawCircle(
                        color = color,
                        radius = radius,
                        center = Offset(cx, cy),
                        style = stroke,
                    )
                    drawLine(
                        color = color,
                        start = handleStart,
                        end = handleEnd,
                        strokeWidth = strokeWidth,
                        cap = StrokeCap.Square,
                    )
                }
            },
    )
}

@Composable
private fun ClearCrossGlyph(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Spacer(
        modifier = modifier
            .size(12.dp)
            .drawWithCache {
                val strokeWidth = 2.dp.toPx()
                val inset = 2.dp.toPx()
                onDrawBehind {
                    drawLine(
                        color = color,
                        start = Offset(inset, inset),
                        end = Offset(size.width - inset, size.height - inset),
                        strokeWidth = strokeWidth,
                        cap = StrokeCap.Square,
                    )
                    drawLine(
                        color = color,
                        start = Offset(size.width - inset, inset),
                        end = Offset(inset, size.height - inset),
                        strokeWidth = strokeWidth,
                        cap = StrokeCap.Square,
                    )
                }
            },
    )
}

private data class SearchBarPalette(
    val backgroundColor: Color,
    val textColor: Color,
    val placeholderColor: Color,
    val iconColor: Color,
    val borderColor: Color,
    val clearBg: Color,
    val clearFg: Color,
    val clearBorder: Color,
)

@Composable
private fun resolveSearchBarPalette(
    style: PersonaSearchBarStyle,
    enabled: Boolean,
    isFocused: Boolean,
): SearchBarPalette {
    val colors = PersonaTheme.colors
    return when (style) {
        PersonaSearchBarStyle.Paper -> SearchBarPalette(
            backgroundColor = if (enabled) colors.surfacePaper else colors.surfacePaper.copy(alpha = 0.7f),
            textColor = if (enabled) colors.ink else colors.onPaperMuted,
            placeholderColor = colors.onPaperMuted,
            iconColor = if (isFocused) colors.accentPrimary else colors.ink,
            borderColor = when {
                !enabled -> colors.onPaperMuted
                isFocused -> colors.accentPrimary
                else -> colors.borderOnLight
            },
            clearBg = colors.surfaceDark,
            clearFg = colors.onDark,
            clearBorder = colors.borderOnLight,
        )

        PersonaSearchBarStyle.Dark -> SearchBarPalette(
            backgroundColor = if (enabled) colors.surfaceDark else colors.canvasElevated,
            textColor = if (enabled) colors.onDark else colors.onDarkMuted,
            placeholderColor = colors.onDarkMuted,
            iconColor = if (isFocused) colors.accentPrimary else colors.onDark,
            borderColor = when {
                !enabled -> colors.onDarkMuted.copy(alpha = 0.5f)
                isFocused -> colors.accentPrimary
                else -> colors.borderOnDark
            },
            clearBg = colors.accentPrimary,
            clearFg = colors.onAccentPrimary,
            clearBorder = colors.borderOnDark,
        )
    }
}
