package be.kichi.personaui.core.theme

import androidx.compose.foundation.LocalIndication
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import be.kichi.personaui.core.color.PersonaColors
import be.kichi.personaui.core.color.PersonaPalettes
import be.kichi.personaui.core.feedback.LocalPersonaFeedback
import be.kichi.personaui.core.feedback.PersonaFeedbackController
import be.kichi.personaui.core.feedback.rememberPlatformPersonaFeedbackController
import be.kichi.personaui.core.indication.rememberPersonaIndication
import be.kichi.personaui.core.motion.PersonaMotion
import be.kichi.personaui.core.shape.PersonaShapes
import be.kichi.personaui.core.typography.PersonaTypography
import be.kichi.personaui.core.typography.rememberPersonaTypography

/** Active [PersonaColors] palette provided by [PersonaTheme]. */
public val LocalPersonaColors: ProvidableCompositionLocal<PersonaColors> =
    staticCompositionLocalOf { PersonaPalettes.PhantomCrimson }

/** Active [PersonaTypography] scale provided by [PersonaTheme]. */
public val LocalPersonaTypography: ProvidableCompositionLocal<PersonaTypography> =
    staticCompositionLocalOf { PersonaTypography.default() }

/** Active [PersonaShapes] catalog provided by [PersonaTheme]. */
public val LocalPersonaShapes: ProvidableCompositionLocal<PersonaShapes> =
    staticCompositionLocalOf { PersonaShapes.Default }

/** Active [PersonaSpacing] tokens provided by [PersonaTheme]. */
public val LocalPersonaSpacing: ProvidableCompositionLocal<PersonaSpacing> =
    staticCompositionLocalOf { PersonaSpacing.Default }

/** Active [PersonaBorders] stroke widths provided by [PersonaTheme]. */
public val LocalPersonaBorders: ProvidableCompositionLocal<PersonaBorders> =
    staticCompositionLocalOf { PersonaBorders.Default }

/** Active [PersonaMotion] springs and durations provided by [PersonaTheme]. */
public val LocalPersonaMotion: ProvidableCompositionLocal<PersonaMotion> =
    staticCompositionLocalOf { PersonaMotion.Default }

/** Whether kinetic animations and ambient particles should be reduced or frozen. */
public val LocalPersonaReducedMotion: ProvidableCompositionLocal<Boolean> =
    staticCompositionLocalOf { false }

/** Inherited foreground tint consumed by [be.kichi.personaui.core.primitive.PersonaText] and [be.kichi.personaui.core.primitive.PersonaIcon]. */
public val LocalPersonaContentColor: ProvidableCompositionLocal<Color> =
    compositionLocalOf { PersonaPalettes.PhantomCrimson.onDark }

/** Inherited typography style consumed by [be.kichi.personaui.core.primitive.PersonaText]. */
public val LocalPersonaTextStyle: ProvidableCompositionLocal<TextStyle> =
    compositionLocalOf { PersonaTypography.default().body }

/**
 * Root theme composable for Persona UI.
 *
 * Supplies multi-palette [colors], bundled [typography], parametric [shapes], [spacing],
 * [borders], [motion], [reducedMotion], and custom [LocalIndication] without Material 3.
 */
@Composable
public fun PersonaTheme(
    colors: PersonaColors = PersonaPalettes.PhantomCrimson,
    typography: PersonaTypography = rememberPersonaTypography(),
    shapes: PersonaShapes = PersonaShapes.Default,
    spacing: PersonaSpacing = PersonaSpacing.Default,
    borders: PersonaBorders = PersonaBorders.Default,
    reducedMotion: Boolean = rememberSystemReducedMotion(),
    motion: PersonaMotion = if (reducedMotion) PersonaMotion.Reduced else PersonaMotion.Default,
    feedback: PersonaFeedbackController = rememberPlatformPersonaFeedbackController(),
    content: @Composable () -> Unit,
) {
    val indication = rememberPersonaIndication(
        flashColor = colors.accentPrimary,
        focusBorderColor = colors.accentSecondary,
        reducedMotion = reducedMotion,
    )

    CompositionLocalProvider(
        LocalPersonaColors provides colors,
        LocalPersonaTypography provides typography,
        LocalPersonaShapes provides shapes,
        LocalPersonaSpacing provides spacing,
        LocalPersonaBorders provides borders,
        LocalPersonaMotion provides motion,
        LocalPersonaReducedMotion provides reducedMotion,
        LocalPersonaContentColor provides colors.onDark,
        LocalPersonaTextStyle provides typography.body,
        LocalPersonaFeedback provides feedback,
        LocalIndication provides indication,
        content = content,
    )
}

/**
 * Read-only accessors for the active [PersonaTheme] tokens.
 */
public object PersonaTheme {
    public val colors: PersonaColors
        @Composable
        @ReadOnlyComposable
        get() = LocalPersonaColors.current

    public val typography: PersonaTypography
        @Composable
        @ReadOnlyComposable
        get() = LocalPersonaTypography.current

    public val shapes: PersonaShapes
        @Composable
        @ReadOnlyComposable
        get() = LocalPersonaShapes.current

    public val spacing: PersonaSpacing
        @Composable
        @ReadOnlyComposable
        get() = LocalPersonaSpacing.current

    public val borders: PersonaBorders
        @Composable
        @ReadOnlyComposable
        get() = LocalPersonaBorders.current

    public val motion: PersonaMotion
        @Composable
        @ReadOnlyComposable
        get() = LocalPersonaMotion.current

    public val reducedMotion: Boolean
        @Composable
        @ReadOnlyComposable
        get() = LocalPersonaReducedMotion.current

    public val feedback: PersonaFeedbackController
        @Composable
        @ReadOnlyComposable
        get() = LocalPersonaFeedback.current
}

/**
 * Merges [value] onto the current [LocalPersonaTextStyle] for nested [be.kichi.personaui.core.primitive.PersonaText] calls.
 */
@Composable
public fun ProvidePersonaTextStyle(
    value: TextStyle,
    content: @Composable () -> Unit,
) {
    val mergedStyle = LocalPersonaTextStyle.current.merge(value)
    CompositionLocalProvider(
        LocalPersonaTextStyle provides mergedStyle,
        content = content,
    )
}

/**
 * Sets [color] as [LocalPersonaContentColor] for nested Persona primitives.
 */
@Composable
public fun ProvidePersonaContentColor(
    color: Color,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalPersonaContentColor provides color,
        content = content,
    )
}
