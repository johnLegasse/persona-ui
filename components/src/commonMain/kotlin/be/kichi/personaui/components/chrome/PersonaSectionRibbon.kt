package be.kichi.personaui.components.chrome

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import be.kichi.personaui.core.primitive.PersonaText
import be.kichi.personaui.core.shape.PersonaCutoutShape
import be.kichi.personaui.core.surface.PersonaSurface
import be.kichi.personaui.core.theme.PersonaBorderStyle
import be.kichi.personaui.core.theme.PersonaShadowSpec
import be.kichi.personaui.core.theme.PersonaTheme

/**
 * Visual variants for [PersonaSectionRibbon].
 */
@Immutable
public enum class PersonaSectionRibbonStyle {
    /** High-contrast paper tape with bold ink border (e.g., *This Month*, *Top Categories*, *Categories*). */
    PaperOnDark,

    /** Pitch-dark tape framed by a crisp light border (e.g., *Recent Activity*). */
    DarkBordered,
}

/**
 * Compact slanted sticker-tape label anchored above section content.
 */
@Composable
public fun PersonaSectionRibbon(
    title: String,
    modifier: Modifier = Modifier,
    style: PersonaSectionRibbonStyle = PersonaSectionRibbonStyle.PaperOnDark,
    rotationDegrees: Float = -1.5f,
    shape: PersonaCutoutShape = PersonaTheme.shapes.sectionRibbon,
) {
    val colors = PersonaTheme.colors
    val borders = PersonaTheme.borders

    val backgroundColor = when (style) {
        PersonaSectionRibbonStyle.PaperOnDark -> colors.surfacePaper
        PersonaSectionRibbonStyle.DarkBordered -> colors.surfaceDark
    }
    val contentColor = when (style) {
        PersonaSectionRibbonStyle.PaperOnDark -> colors.ink
        PersonaSectionRibbonStyle.DarkBordered -> colors.onDark
    }
    val borderStyle = when (style) {
        PersonaSectionRibbonStyle.PaperOnDark -> PersonaBorderStyle.Uniform(
            width = borders.standard,
            color = colors.borderOnLight,
        )

        PersonaSectionRibbonStyle.DarkBordered -> PersonaBorderStyle.Uniform(
            width = borders.thin,
            color = colors.borderOnDark,
        )
    }

    PersonaSurface(
        modifier = modifier
            .graphicsLayer { rotationZ = rotationDegrees }
            .semantics { heading() },
        shape = shape,
        backgroundColor = backgroundColor,
        contentColor = contentColor,
        borderStyle = borderStyle,
        shadow = PersonaShadowSpec.Subtle,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
    ) {
        PersonaText(
            text = title,
            style = PersonaTheme.typography.sectionRibbon,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
