package be.kichi.personaui.components.list

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import be.kichi.personaui.components.layout.PersonaSlantedColumn
import be.kichi.personaui.components.layout.PersonaSlantedColumnScope
import be.kichi.personaui.core.primitive.PersonaText
import be.kichi.personaui.core.shape.CutoutSpec
import be.kichi.personaui.core.shape.PersonaCutouts
import be.kichi.personaui.core.shape.SlantedCutoutShape
import be.kichi.personaui.core.surface.PersonaSurface
import be.kichi.personaui.core.theme.PersonaBorderStyle
import be.kichi.personaui.core.theme.PersonaShadowSpec
import be.kichi.personaui.core.theme.PersonaTheme

/**
 * Vertical deck of alternating-angle full-width menu strips separated by crisp diagonal black
 * comic gutters (Ref Screen 4 *More*).
 */
@Composable
public fun PersonaMenuDeck(
    modifier: Modifier = Modifier,
    gutter: Dp = PersonaTheme.spacing.gutter,
    content: @Composable PersonaSlantedColumnScope.() -> Unit,
) {
    PersonaSlantedColumn(
        modifier = modifier.fillMaxWidth(),
        gutter = gutter,
        content = content,
    )
}

/**
 * Full-width slanted action tile designed for [PersonaMenuDeck] (Ref Screen 4: *Accounts*,
 * *Goals*, *Reports*, *Notifications*, *Settings*).
 *
 * Pressing the tile snaps its palette into an inverted `accentPrimary` / `onAccentPrimary` highlight
 * for authentic Persona 5 menu feedback while honoring accessible touch targets and `fontScale`.
 */
@Composable
public fun PersonaSlantedColumnScope.PersonaMenuTile(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    index: Int = 0,
    cutoutSpec: CutoutSpec = PersonaCutouts.alternating(index),
    enabled: Boolean = true,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    PersonaMenuTileContent(
        title = title,
        onClick = onClick,
        modifier = modifier.slantedItemCutout(cutoutSpec),
        subtitle = subtitle,
        cutoutSpec = cutoutSpec,
        enabled = enabled,
        leading = leading,
        trailing = trailing,
    )
}

/**
 * Standalone [PersonaMenuTile] usable outside [PersonaMenuDeck] (e.g., inside a `LazyColumn`).
 */
@Composable
public fun PersonaMenuTile(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    cutoutSpec: CutoutSpec = PersonaCutouts.MenuTileRising,
    enabled: Boolean = true,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    PersonaMenuTileContent(
        title = title,
        onClick = onClick,
        modifier = modifier,
        subtitle = subtitle,
        cutoutSpec = cutoutSpec,
        enabled = enabled,
        leading = leading,
        trailing = trailing,
    )
}

@Composable
private fun PersonaMenuTileContent(
    title: String,
    onClick: () -> Unit,
    subtitle: String?,
    cutoutSpec: CutoutSpec,
    enabled: Boolean,
    leading: (@Composable () -> Unit)?,
    trailing: (@Composable () -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val colors = PersonaTheme.colors
    val typography = PersonaTheme.typography
    val spacing = PersonaTheme.spacing
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val backgroundColor = when {
        !enabled -> colors.surfacePaper.copy(alpha = 0.65f)
        isPressed -> colors.accentPrimary
        else -> colors.surfacePaper
    }
    val contentColor = when {
        !enabled -> colors.onPaperMuted
        isPressed -> colors.onAccentPrimary
        else -> colors.ink
    }
    val subtitleColor = when {
        !enabled -> colors.onPaperMuted
        isPressed -> colors.onAccentPrimary.copy(alpha = 0.90f)
        else -> colors.onPaperMuted
    }
    val borderColor = if (isPressed && enabled) colors.borderOnDark else colors.borderOnLight

    PersonaSurface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 62.dp),
        enabled = enabled,
        shape = SlantedCutoutShape(cutoutSpec),
        backgroundColor = backgroundColor,
        contentColor = contentColor,
        borderStyle = PersonaBorderStyle.Uniform(
            width = PersonaTheme.borders.standard,
            color = borderColor,
        ),
        shadow = if (isPressed) PersonaShadowSpec.None else PersonaShadowSpec.Subtle,
        contentPadding = PaddingValues(horizontal = spacing.lg, vertical = spacing.sm),
        role = Role.Button,
        interactionSource = interactionSource,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leading != null) {
                Box(
                    modifier = Modifier.size(36.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    leading()
                }
                Spacer(modifier = Modifier.width(spacing.md))
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                PersonaText(
                    text = title,
                    style = typography.title,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (subtitle != null) {
                    PersonaText(
                        text = subtitle,
                        style = typography.caption,
                        color = subtitleColor,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            if (trailing != null) {
                Spacer(modifier = Modifier.width(spacing.sm))
                trailing()
            }
        }
    }
}
