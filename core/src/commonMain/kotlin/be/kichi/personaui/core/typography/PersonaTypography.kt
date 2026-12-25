package be.kichi.personaui.core.typography

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

/**
 * Typographic scale tailored for high-impact tilted ribbons, tabular financial metrics,
 * and crisp compact metadata inside slanted panels.
 */
@Immutable
public data class PersonaTypography(
    public val displayRibbon: TextStyle,
    public val metricHero: TextStyle,
    public val metricCard: TextStyle,
    public val sectionRibbon: TextStyle,
    public val title: TextStyle,
    public val body: TextStyle,
    public val label: TextStyle,
    public val caption: TextStyle,
) {
    public companion object {
        private const val TabularFiguresFeature: String = "tnum"

        public fun default(
            displayFontFamily: FontFamily = FontFamily.SansSerif,
            bodyFontFamily: FontFamily = FontFamily.SansSerif,
        ): PersonaTypography = PersonaTypography(
            displayRibbon = TextStyle(
                fontFamily = displayFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 28.sp,
                lineHeight = 32.sp,
                letterSpacing = (-0.02).em,
            ),
            metricHero = TextStyle(
                fontFamily = displayFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 32.sp,
                lineHeight = 36.sp,
                letterSpacing = (-0.02).em,
                fontFeatureSettings = TabularFiguresFeature,
            ),
            metricCard = TextStyle(
                fontFamily = bodyFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 20.sp,
                lineHeight = 24.sp,
                letterSpacing = (-0.01).em,
                fontFeatureSettings = TabularFiguresFeature,
            ),
            sectionRibbon = TextStyle(
                fontFamily = displayFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 15.sp,
                lineHeight = 18.sp,
                letterSpacing = (-0.01).em,
            ),
            title = TextStyle(
                fontFamily = bodyFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 17.sp,
                lineHeight = 22.sp,
            ),
            body = TextStyle(
                fontFamily = bodyFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                lineHeight = 20.sp,
            ),
            label = TextStyle(
                fontFamily = bodyFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                lineHeight = 16.sp,
                fontFeatureSettings = TabularFiguresFeature,
            ),
            caption = TextStyle(
                fontFamily = bodyFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                lineHeight = 15.sp,
            ),
        )
    }
}

/**
 * Remembers the default [PersonaTypography] backed by the bundled SIL OFL [PersonaFonts].
 */
@Composable
public fun rememberPersonaTypography(): PersonaTypography {
    val display = PersonaFonts.displayFontFamily()
    val body = PersonaFonts.bodyFontFamily()
    return remember(display, body) {
        PersonaTypography.default(
            displayFontFamily = display,
            bodyFontFamily = body,
        )
    }
}
