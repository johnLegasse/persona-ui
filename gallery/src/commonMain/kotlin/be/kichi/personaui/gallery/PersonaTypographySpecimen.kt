package be.kichi.personaui.gallery

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import be.kichi.personaui.core.color.PersonaPalettePreset
import be.kichi.personaui.core.preview.PersonaDevicePreviews
import be.kichi.personaui.core.preview.PersonaPreview
import be.kichi.personaui.core.primitive.PersonaText
import be.kichi.personaui.core.theme.PersonaTheme

/**
 * Typography scale specimen exercising [PersonaTheme] and [PersonaText] across built-in palettes.
 */
@Composable
public fun PersonaTypographySpecimen(
    modifier: Modifier = Modifier,
    palette: PersonaPalettePreset = PersonaPalettePreset.PhantomCrimson,
) {
    PersonaTheme(colors = palette.toColors()) {
        val colors = PersonaTheme.colors
        val typography = PersonaTheme.typography

        Column(
            modifier = modifier
                .fillMaxSize()
                .background(colors.canvas)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            PersonaText(
                text = "My Finances",
                style = typography.displayRibbon,
                color = colors.ink,
                modifier = Modifier
                    .background(colors.surfacePaper)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            )

            PersonaText(
                text = "$4,320.50",
                style = typography.metricHero,
                color = colors.onDark,
            )

            PersonaText(
                text = "Monthly Budget • $3,000 (104%)",
                style = typography.title,
                color = colors.onAccentSecondary,
                tabularNumbers = true,
                modifier = Modifier
                    .background(colors.accentSecondary)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
            )

            PersonaText(
                text = "Food & Dining — $1,050 / $1,000",
                style = typography.label,
                color = colors.onAccentPrimary,
                modifier = Modifier
                    .background(colors.accentPrimary)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
            )

            PersonaText(
                text = "Manage your accounts • Mon, Apr 21",
                style = typography.caption,
                color = colors.onDarkMuted,
            )
        }
    }
}

@PersonaPreview
@Composable
private fun PersonaTypographySpecimenPreview() {
    PersonaTypographySpecimen()
}

@PersonaDevicePreviews
@Composable
private fun PersonaTypographySpecimenDevicePreviews() {
    PersonaTypographySpecimen()
}
