package be.kichi.personaui.components.card

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import be.kichi.personaui.core.shape.CutoutSpec
import be.kichi.personaui.core.shape.PersonaCutouts
import be.kichi.personaui.core.shape.SlantedCutoutShape
import be.kichi.personaui.core.surface.PersonaSurface
import be.kichi.personaui.core.texture.HalftoneSpec
import be.kichi.personaui.core.theme.PersonaBorderStyle
import be.kichi.personaui.core.theme.PersonaShadowSpec
import be.kichi.personaui.core.theme.PersonaTheme

/**
 * High-contrast semantic surface tone for [PersonaCard].
 */
@Immutable
public enum class PersonaCardTone {
    Paper,
    AccentPrimary,
    AccentSecondary,
    Dark,
}

/**
 * General-purpose Persona slanted cutout card wrapping [PersonaSurface] with semantic tone
 * defaults that preserve WCAG AA contrast across every built-in and custom palette.
 */
@Composable
public fun PersonaCard(
    modifier: Modifier = Modifier,
    tone: PersonaCardTone = PersonaCardTone.Paper,
    cutoutSpec: CutoutSpec = PersonaCutouts.RisingSubtle,
    borderStyle: PersonaBorderStyle? = null,
    shadow: PersonaShadowSpec = PersonaShadowSpec.Standard,
    halftone: HalftoneSpec? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    applySafeInsets: Boolean = true,
    contentAlignment: Alignment = Alignment.TopStart,
    content: @Composable BoxScope.() -> Unit,
) {
    val resolved = resolveCardToneStyle(tone = tone, borderOverride = borderStyle)
    PersonaSurface(
        modifier = modifier,
        shape = SlantedCutoutShape(cutoutSpec),
        backgroundColor = resolved.backgroundColor,
        contentColor = resolved.contentColor,
        borderStyle = resolved.borderStyle,
        shadow = shadow,
        halftone = halftone,
        contentPadding = contentPadding,
        applySafeInsets = applySafeInsets,
        contentAlignment = contentAlignment,
        content = content,
    )
}

/**
 * Clickable overload of [PersonaCard].
 */
@Composable
public fun PersonaCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tone: PersonaCardTone = PersonaCardTone.Paper,
    cutoutSpec: CutoutSpec = PersonaCutouts.RisingSubtle,
    borderStyle: PersonaBorderStyle? = null,
    shadow: PersonaShadowSpec = PersonaShadowSpec.Standard,
    halftone: HalftoneSpec? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    applySafeInsets: Boolean = true,
    contentAlignment: Alignment = Alignment.TopStart,
    role: Role? = Role.Button,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val resolved = resolveCardToneStyle(tone = tone, borderOverride = borderStyle)
    PersonaSurface(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = SlantedCutoutShape(cutoutSpec),
        backgroundColor = resolved.backgroundColor,
        contentColor = resolved.contentColor,
        borderStyle = resolved.borderStyle,
        shadow = shadow,
        halftone = halftone,
        contentPadding = contentPadding,
        applySafeInsets = applySafeInsets,
        contentAlignment = contentAlignment,
        role = role,
        interactionSource = interactionSource,
        content = content,
    )
}

private data class ResolvedCardTone(
    val backgroundColor: Color,
    val contentColor: Color,
    val borderStyle: PersonaBorderStyle,
)

@Composable
private fun resolveCardToneStyle(
    tone: PersonaCardTone,
    borderOverride: PersonaBorderStyle?,
): ResolvedCardTone {
    val colors = PersonaTheme.colors
    val borders = PersonaTheme.borders
    return when (tone) {
        PersonaCardTone.Paper -> ResolvedCardTone(
            backgroundColor = colors.surfacePaper,
            contentColor = colors.ink,
            borderStyle = borderOverride ?: PersonaBorderStyle.Uniform(borders.standard, colors.borderOnLight),
        )

        PersonaCardTone.AccentPrimary -> ResolvedCardTone(
            backgroundColor = colors.accentPrimary,
            contentColor = colors.onAccentPrimary,
            borderStyle = borderOverride ?: PersonaBorderStyle.Uniform(borders.standard, colors.borderOnDark),
        )

        PersonaCardTone.AccentSecondary -> ResolvedCardTone(
            backgroundColor = colors.accentSecondary,
            contentColor = colors.onAccentSecondary,
            borderStyle = borderOverride ?: PersonaBorderStyle.Uniform(borders.standard, colors.borderOnLight),
        )

        PersonaCardTone.Dark -> ResolvedCardTone(
            backgroundColor = colors.surfaceDark,
            contentColor = colors.onDark,
            borderStyle = borderOverride ?: PersonaBorderStyle.Uniform(borders.thin, colors.borderOnDark),
        )
    }
}
