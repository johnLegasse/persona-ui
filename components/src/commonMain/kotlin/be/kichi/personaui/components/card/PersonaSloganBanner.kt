package be.kichi.personaui.components.card

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import be.kichi.personaui.core.primitive.PersonaText
import be.kichi.personaui.core.shape.CutoutSpec
import be.kichi.personaui.core.shape.PersonaCutouts
import be.kichi.personaui.core.shape.SlantedCutoutShape
import be.kichi.personaui.core.surface.PersonaSurface
import be.kichi.personaui.core.theme.PersonaBorderStyle
import be.kichi.personaui.core.theme.PersonaShadowSpec
import be.kichi.personaui.core.theme.PersonaTheme

/**
 * Editorial quote / footer vignette pairing an angled dark white-bordered callout box
 * (*"Plan smart. Live better."*) with an optional trailing decorative [artwork] slot such as
 * a cityscape silhouette (Ref Screen 4).
 */
@Composable
public fun PersonaSloganBanner(
    slogan: String,
    modifier: Modifier = Modifier,
    cutoutSpec: CutoutSpec = PersonaCutouts.TaperedRight,
    rotationDegrees: Float = -2.5f,
    artwork: (@Composable BoxScope.() -> Unit)? = null,
) {
    val colors = PersonaTheme.colors
    val typography = PersonaTheme.typography
    val spacing = PersonaTheme.spacing

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Bottom,
    ) {
        PersonaSurface(
            modifier = Modifier
                .graphicsLayer { rotationZ = rotationDegrees },
            shape = SlantedCutoutShape(cutoutSpec),
            backgroundColor = colors.surfaceDark,
            contentColor = colors.onDark,
            borderStyle = PersonaBorderStyle.Uniform(
                width = PersonaTheme.borders.thin,
                color = colors.borderOnDark,
            ),
            shadow = PersonaShadowSpec.Standard,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        ) {
            PersonaText(
                text = slogan,
                style = typography.sectionRibbon,
            )
        }

        if (artwork != null) {
            Spacer(modifier = Modifier.width(spacing.sm))
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.BottomEnd,
                content = artwork,
            )
        }
    }
}
