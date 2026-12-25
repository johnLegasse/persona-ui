package be.kichi.personaui.components.input

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import be.kichi.personaui.components.chrome.PersonaSectionRibbon
import be.kichi.personaui.components.chrome.PersonaSectionRibbonStyle
import be.kichi.personaui.components.overlay.PersonaPopupMenu
import be.kichi.personaui.core.feedback.PersonaFeedbackEvent
import be.kichi.personaui.core.motion.personaSelectionSlash
import be.kichi.personaui.core.primitive.PersonaText
import be.kichi.personaui.core.shape.PersonaCutouts
import be.kichi.personaui.core.shape.SlantedCutoutShape
import be.kichi.personaui.core.surface.PersonaSurface
import be.kichi.personaui.core.theme.PersonaBorderStyle
import be.kichi.personaui.core.theme.PersonaShadowSpec
import be.kichi.personaui.core.theme.PersonaTheme
import kotlinx.collections.immutable.ImmutableList

/**
 * Selectable option entry for [PersonaDropdownField].
 */
@Immutable
public data class PersonaDropdownOption(
    public val id: String,
    public val label: String,
    public val subtitle: String? = null,
    public val enabled: Boolean = true,
)

/**
 * Surface contrast presets for [PersonaDropdownField].
 */
@Immutable
public enum class PersonaDropdownFieldStyle {
    /** High-contrast paper cutout select field (`surfacePaper` fill with `ink` text). */
    Paper,

    /** Obsidian cutout select field (`surfaceDark` fill with `onDark` text). */
    Dark,
}

/**
 * Resolves the currently selected [PersonaDropdownOption] matching [selectedId], or `null` if none.
 */
public fun resolveSelectedDropdownOption(
    options: List<PersonaDropdownOption>,
    selectedId: String?,
): PersonaDropdownOption? = selectedId?.let { targetId ->
    options.firstOrNull { it.id == targetId }
}

/**
 * Computes the next enabled [PersonaDropdownOption] when cycling by [direction] (`+1` or `-1`),
 * wrapping around and skipping disabled options. Returns `null` when no enabled option exists.
 */
public fun nextEnabledDropdownOption(
    options: List<PersonaDropdownOption>,
    currentId: String?,
    direction: Int = 1,
): PersonaDropdownOption? {
    if (options.isEmpty() || options.none { it.enabled }) return null
    val step = if (direction >= 0) 1 else -1
    val currentIndex = options.indexOfFirst { it.id == currentId }
    val startIndex = if (currentIndex == -1) {
        if (step > 0) 0 else options.lastIndex
    } else {
        (currentIndex + step).mod(options.size)
    }
    var probe = startIndex
    repeat(options.size) {
        val candidate = options[probe]
        if (candidate.enabled) return candidate
        probe = (probe + step).mod(options.size)
    }
    return null
}

/**
 * Foundation-only exposed dropdown select field pairing an optional angled [PersonaSectionRibbon]
 * label, slanted trigger plate with animated geometric chevron, and an anchored [PersonaPopupMenu]
 * whose active row highlights with the stepped [personaSelectionSlash] cursor.
 *
 * Works both uncontrolled (default) and controlled via [expanded] + [onExpandedChange].
 */
@Composable
public fun PersonaDropdownField(
    options: ImmutableList<PersonaDropdownOption>,
    selectedId: String?,
    onSelect: (PersonaDropdownOption) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String = "Select…",
    supportingText: String? = null,
    isError: Boolean = false,
    enabled: Boolean = true,
    style: PersonaDropdownFieldStyle = PersonaDropdownFieldStyle.Paper,
    leadingIcon: (@Composable () -> Unit)? = null,
    expanded: Boolean? = null,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val colors = PersonaTheme.colors
    val borders = PersonaTheme.borders
    val motion = PersonaTheme.motion
    val reducedMotion = PersonaTheme.reducedMotion
    val feedback = PersonaTheme.feedback
    val density = LocalDensity.current

    var internalExpanded by remember { mutableStateOf(false) }
    val isExpanded = (expanded ?: internalExpanded) && enabled
    val setExpanded: (Boolean) -> Unit = { next ->
        internalExpanded = next
        onExpandedChange?.invoke(next)
    }

    var anchorSize by remember { mutableStateOf(IntSize.Zero) }
    val selectedOption = remember(options, selectedId) {
        resolveSelectedDropdownOption(options, selectedId)
    }
    val palette = resolveDropdownPalette(
        style = style,
        enabled = enabled,
        isError = isError,
        isExpanded = isExpanded,
    )

    val chevronRotation: State<Float> = animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        animationSpec = if (reducedMotion) motion.fastTween(0) else motion.fastTween(motion.quickDurationMs),
        label = "PersonaDropdownChevronRotation",
    )

    val errorSemantics = if (isError) {
        Modifier.semantics { error(supportingText ?: "Invalid selection") }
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
                style = if (isExpanded || isError) {
                    PersonaSectionRibbonStyle.DarkBordered
                } else {
                    PersonaSectionRibbonStyle.PaperOnDark
                },
                rotationDegrees = -1.2f,
            )
        }

        Box(modifier = Modifier.fillMaxWidth()) {
            PersonaSurface(
                onClick = {
                    feedback.trigger(PersonaFeedbackEvent.Select)
                    setExpanded(!isExpanded)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 52.dp)
                    .onSizeChanged { anchorSize = it }
                    .semantics {
                        stateDescription = if (isExpanded) "Expanded" else "Collapsed"
                    },
                enabled = enabled,
                shape = SlantedCutoutShape(PersonaCutouts.RisingSubtle),
                backgroundColor = palette.backgroundColor,
                contentColor = palette.textColor,
                borderStyle = PersonaBorderStyle.Uniform(
                    width = if (isExpanded || isError) borders.bold else borders.standard,
                    color = palette.borderColor,
                ),
                shadow = if (isExpanded) PersonaShadowSpec.Standard else PersonaShadowSpec.Subtle,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                contentAlignment = Alignment.CenterStart,
                role = Role.DropdownList,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (leadingIcon != null) {
                        leadingIcon()
                        Spacer(modifier = Modifier.width(10.dp))
                    }

                    PersonaText(
                        text = selectedOption?.label ?: placeholder,
                        style = if (selectedOption != null) {
                            PersonaTheme.typography.title
                        } else {
                            PersonaTheme.typography.body
                        },
                        color = if (selectedOption != null) {
                            palette.textColor
                        } else {
                            palette.placeholderColor
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    DropdownChevronGlyph(
                        color = palette.chevronColor,
                        rotationProvider = { chevronRotation.value },
                    )
                }
            }

            val popupWidthDp = with(density) { anchorSize.width.toDp() }
            val popupOffsetY = anchorSize.height + with(density) { 4.dp.roundToPx() }
            PersonaPopupMenu(
                expanded = isExpanded,
                onDismissRequest = { setExpanded(false) },
                offset = IntOffset(x = 0, y = popupOffsetY),
                modifier = if (anchorSize.width > 0) {
                    Modifier.width(popupWidthDp)
                } else {
                    Modifier
                },
            ) {
                options.forEach { option ->
                    DropdownOptionRow(
                        option = option,
                        isSelected = option.id == selectedId,
                        onClick = {
                            feedback.trigger(PersonaFeedbackEvent.Select)
                            setExpanded(false)
                            onSelect(option)
                        },
                    )
                }
            }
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
private fun DropdownOptionRow(
    option: PersonaDropdownOption,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val colors = PersonaTheme.colors
    val interactionSource = remember(option.id) { MutableInteractionSource() }
    val titleColor = when {
        !option.enabled -> colors.onPaperMuted
        isSelected -> colors.onAccentPrimary
        else -> colors.ink
    }
    val subtitleColor = when {
        !option.enabled -> colors.onPaperMuted.copy(alpha = 0.7f)
        isSelected -> colors.onAccentPrimary.copy(alpha = 0.85f)
        else -> colors.onPaperMuted
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .personaSelectionSlash(
                active = isSelected && option.enabled,
                overhang = 4.dp,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                enabled = option.enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        PersonaText(
            text = option.label,
            style = PersonaTheme.typography.title,
            color = titleColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (option.subtitle != null) {
            PersonaText(
                text = option.subtitle,
                style = PersonaTheme.typography.caption,
                color = subtitleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun DropdownChevronGlyph(
    color: Color,
    rotationProvider: () -> Float,
    modifier: Modifier = Modifier,
) {
    Spacer(
        modifier = modifier
            .size(16.dp)
            .graphicsLayer { rotationZ = rotationProvider() }
            .drawWithCache {
                val stroke = Stroke(
                    width = 2.25.dp.toPx(),
                    cap = StrokeCap.Square,
                    join = StrokeJoin.Miter,
                )
                val path = Path().apply {
                    moveTo(size.width * 0.16f, size.height * 0.34f)
                    lineTo(size.width * 0.50f, size.height * 0.68f)
                    lineTo(size.width * 0.84f, size.height * 0.34f)
                }
                onDrawBehind {
                    drawPath(path = path, color = color, style = stroke)
                }
            },
    )
}

private data class DropdownPalette(
    val backgroundColor: Color,
    val textColor: Color,
    val placeholderColor: Color,
    val borderColor: Color,
    val chevronColor: Color,
)

@Composable
private fun resolveDropdownPalette(
    style: PersonaDropdownFieldStyle,
    enabled: Boolean,
    isError: Boolean,
    isExpanded: Boolean,
): DropdownPalette {
    val colors = PersonaTheme.colors
    return when (style) {
        PersonaDropdownFieldStyle.Paper -> DropdownPalette(
            backgroundColor = if (enabled) colors.surfacePaper else colors.surfacePaper.copy(alpha = 0.7f),
            textColor = if (enabled) colors.ink else colors.onPaperMuted,
            placeholderColor = colors.onPaperMuted,
            borderColor = when {
                !enabled -> colors.onPaperMuted
                isError -> colors.danger
                isExpanded -> colors.accentPrimary
                else -> colors.borderOnLight
            },
            chevronColor = if (isExpanded) colors.accentPrimary else colors.ink,
        )

        PersonaDropdownFieldStyle.Dark -> DropdownPalette(
            backgroundColor = if (enabled) colors.surfaceDark else colors.canvasElevated,
            textColor = if (enabled) colors.onDark else colors.onDarkMuted,
            placeholderColor = colors.onDarkMuted,
            borderColor = when {
                !enabled -> colors.onDarkMuted.copy(alpha = 0.5f)
                isError -> colors.danger
                isExpanded -> colors.accentPrimary
                else -> colors.borderOnDark
            },
            chevronColor = if (isExpanded) colors.accentPrimary else colors.onDark,
        )
    }
}
