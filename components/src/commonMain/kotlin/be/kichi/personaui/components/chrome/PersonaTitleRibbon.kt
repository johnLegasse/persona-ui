package be.kichi.personaui.components.chrome

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import be.kichi.personaui.core.primitive.PersonaText
import be.kichi.personaui.core.shape.PersonaCutoutShape
import be.kichi.personaui.core.surface.PersonaSurface
import be.kichi.personaui.core.theme.PersonaBorderStyle
import be.kichi.personaui.core.theme.PersonaShadowSpec
import be.kichi.personaui.core.theme.PersonaTheme

/**
 * High-contrast tilted cutout banner displaying screen titles (*My Finances*, *Spending*,
 * *Budget*, *More*).
 */
@Composable
public fun PersonaTitleRibbon(
    title: String,
    modifier: Modifier = Modifier,
    rotationDegrees: Float = -2.5f,
    shape: PersonaCutoutShape = PersonaTheme.shapes.titleRibbon,
    backgroundColor: Color = PersonaTheme.colors.surfacePaper,
    contentColor: Color = PersonaTheme.colors.ink,
    borderStyle: PersonaBorderStyle = PersonaBorderStyle.Uniform(
        width = PersonaTheme.borders.bold,
        color = PersonaTheme.colors.borderOnLight,
    ),
    shadow: PersonaShadowSpec = PersonaShadowSpec.Standard,
    textStyle: TextStyle = PersonaTheme.typography.displayRibbon,
    contentPadding: PaddingValues = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
) {
    PersonaSurface(
        modifier = modifier
            .graphicsLayer { rotationZ = rotationDegrees }
            .semantics { heading() },
        shape = shape,
        backgroundColor = backgroundColor,
        contentColor = contentColor,
        borderStyle = borderStyle,
        shadow = shadow,
        contentPadding = contentPadding,
    ) {
        PersonaText(
            text = title,
            style = textStyle,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
