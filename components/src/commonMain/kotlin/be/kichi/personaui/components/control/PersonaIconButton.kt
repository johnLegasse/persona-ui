package be.kichi.personaui.components.control

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import be.kichi.personaui.core.shape.ParallelogramShape
import be.kichi.personaui.core.shape.PersonaCutouts
import be.kichi.personaui.core.shape.SlantedCutoutShape
import be.kichi.personaui.core.surface.PersonaSurface
import be.kichi.personaui.core.theme.LocalPersonaContentColor
import be.kichi.personaui.core.theme.PersonaBorderStyle
import be.kichi.personaui.core.theme.PersonaShadowSpec
import be.kichi.personaui.core.theme.PersonaTheme

/**
 * Presentation styles for [PersonaIconButton].
 */
@Immutable
public enum class PersonaIconButtonStyle {
    /** Borderless high-contrast icon action with angled focus/press highlight (Ref Screens 2 & 3). */
    Ghost,

    /** Slanted paper plate with bold ink border and micro shadow. */
    PaperPlate,

    /** Slanted `accentPrimary` plate with contrast border. */
    AccentPlate,

    /** Slanted dark void plate with crisp light border. */
    DarkPlate,
}

/**
 * Accessible (`>= 48.dp` touch target) Persona icon button supporting both frameless top-bar
 * actions (back arrow, filter sliders, inline edit pencil) and slanted backing plates.
 */
@Composable
public fun PersonaIconButton(
    onClick: () -> Unit,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    style: PersonaIconButtonStyle = PersonaIconButtonStyle.Ghost,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable () -> Unit,
) {
    val colors = PersonaTheme.colors
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val semanticsModifier = if (contentDescription != null) {
        Modifier.semantics { this.contentDescription = contentDescription }
    } else {
        Modifier
    }

    val isGhost = style == PersonaIconButtonStyle.Ghost
    val shape = if (isGhost) {
        ParallelogramShape(skewX = 6.dp)
    } else {
        SlantedCutoutShape(PersonaCutouts.SectionRibbon)
    }
    val (bgColor, fgColor, borderColor) = when (style) {
        PersonaIconButtonStyle.Ghost -> Triple(Color.Transparent, LocalPersonaContentColor.current, Color.Transparent)
        PersonaIconButtonStyle.PaperPlate -> Triple(colors.surfacePaper, colors.ink, colors.borderOnLight)
        PersonaIconButtonStyle.AccentPlate -> Triple(colors.accentPrimary, colors.onAccentPrimary, colors.borderOnDark)
        PersonaIconButtonStyle.DarkPlate -> Triple(colors.surfaceDark, colors.onDark, colors.borderOnDark)
    }

    val resolvedBg = when {
        isGhost -> Color.Transparent
        enabled -> bgColor
        else -> colors.canvasElevated
    }
    val resolvedBorder = when {
        isGhost -> PersonaBorderStyle.None
        enabled -> PersonaBorderStyle.Uniform(width = PersonaTheme.borders.thin, color = borderColor)
        else -> PersonaBorderStyle.Uniform(width = PersonaTheme.borders.thin, color = colors.onDarkMuted.copy(alpha = 0.5f))
    }

    PersonaSurface(
        onClick = onClick,
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .then(semanticsModifier),
        enabled = enabled,
        shape = shape,
        backgroundColor = resolvedBg,
        contentColor = if (enabled) fgColor else colors.onDarkMuted,
        borderStyle = resolvedBorder,
        shadow = if (enabled && !isGhost) PersonaShadowSpec.Subtle else PersonaShadowSpec.None,
        contentPadding = PaddingValues(if (isGhost) 0.dp else 6.dp),
        applySafeInsets = false,
        contentAlignment = Alignment.Center,
        role = Role.Button,
        interactionSource = resolvedInteraction,
    ) {
        content()
    }
}

/**
 * Compact slanted icon action plate (`36.dp` default) suited for dense card headers, quantity
 * steppers, and inline row actions where full `48.dp` [PersonaIconButton] chrome is too tall.
 */
@Composable
public fun PersonaActionPlate(
    onClick: () -> Unit,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    backgroundColor: Color = PersonaTheme.colors.surfaceDark,
    contentColor: Color = PersonaTheme.colors.onDark,
    borderColor: Color = PersonaTheme.colors.borderOnDark,
    minSize: Dp = 36.dp,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable () -> Unit,
) {
    val colors = PersonaTheme.colors
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val semanticsModifier = if (contentDescription != null) {
        Modifier.semantics { this.contentDescription = contentDescription }
    } else {
        Modifier
    }
    val resolvedBg = if (enabled) backgroundColor else colors.canvasElevated
    val resolvedFg = if (enabled) contentColor else colors.onDarkMuted
    val resolvedBorder = if (enabled) borderColor else colors.onDarkMuted.copy(alpha = 0.5f)

    PersonaSurface(
        onClick = onClick,
        modifier = modifier
            .defaultMinSize(minWidth = minSize, minHeight = minSize)
            .then(semanticsModifier),
        enabled = enabled,
        shape = SlantedCutoutShape(PersonaCutouts.SectionRibbon),
        backgroundColor = resolvedBg,
        contentColor = resolvedFg,
        borderStyle = PersonaBorderStyle.Uniform(
            width = PersonaTheme.borders.thin,
            color = resolvedBorder,
        ),
        shadow = PersonaShadowSpec.None,
        contentPadding = PaddingValues(6.dp),
        applySafeInsets = false,
        contentAlignment = Alignment.Center,
        role = Role.Button,
        interactionSource = resolvedInteraction,
    ) {
        content()
    }
}
