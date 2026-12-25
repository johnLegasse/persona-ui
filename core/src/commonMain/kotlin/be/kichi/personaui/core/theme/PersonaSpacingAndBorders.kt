package be.kichi.personaui.core.theme

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Spacing & diagonal comic gutter scale for Persona UI layouts.
 */
@Immutable
public data class PersonaSpacing(
    public val xxs: Dp = 2.dp,
    public val xs: Dp = 4.dp,
    public val sm: Dp = 8.dp,
    public val md: Dp = 12.dp,
    public val lg: Dp = 16.dp,
    public val xl: Dp = 24.dp,
    public val xxl: Dp = 32.dp,
    public val gutter: Dp = 6.dp,
) {
    public companion object {
        public val Default: PersonaSpacing = PersonaSpacing()
    }
}

/**
 * Comic ink border thickness scale.
 */
@Immutable
public data class PersonaBorders(
    public val hairline: Dp = 1.dp,
    public val thin: Dp = 1.5.dp,
    public val standard: Dp = 2.5.dp,
    public val bold: Dp = 3.5.dp,
) {
    public companion object {
        public val Default: PersonaBorders = PersonaBorders()
    }
}

/**
 * Zero-blur hard offset polygon shadow specification.
 */
@Immutable
public data class PersonaShadowSpec(
    public val offsetX: Dp = 4.dp,
    public val offsetY: Dp = 5.dp,
    public val color: Color = Color.Unspecified,
) {
    public val isEnabled: Boolean
        get() = offsetX != 0.dp || offsetY != 0.dp

    public companion object {
        public val None: PersonaShadowSpec = PersonaShadowSpec(offsetX = 0.dp, offsetY = 0.dp)
        public val Subtle: PersonaShadowSpec = PersonaShadowSpec(offsetX = 2.dp, offsetY = 3.dp)
        public val Standard: PersonaShadowSpec = PersonaShadowSpec(offsetX = 4.dp, offsetY = 5.dp)
        public val Bold: PersonaShadowSpec = PersonaShadowSpec(offsetX = 6.dp, offsetY = 7.dp)
    }
}

/**
 * Border rendering strategy for [be.kichi.personaui.core.surface.PersonaSurface].
 */
@Immutable
public sealed interface PersonaBorderStyle {
    /** No border drawn around the polygon. */
    @Immutable
    public data object None : PersonaBorderStyle

    /**
     * Crisp uniform mitered ink stroke around the polygon outline (clean analytical card style).
     */
    @Immutable
    public data class Uniform(
        public val width: Dp = 2.5.dp,
        public val color: Color = Color.Unspecified,
    ) : PersonaBorderStyle

    /**
     * Stacked asymmetric polygon layers drawn back-to-front (outer -> optional middle -> inner),
     * reproducing the hand-cut paper / variable ink-weight framing of Persona 5.
     */
    @Immutable
    public data class Layered(
        public val outerColor: Color = Color.Unspecified,
        public val outerInsets: PaddingValues = PaddingValues(start = 5.dp, top = 3.dp, end = 3.dp, bottom = 5.dp),
        public val middleColor: Color = Color.Unspecified,
        public val middleInsets: PaddingValues? = null,
    ) : PersonaBorderStyle
}
