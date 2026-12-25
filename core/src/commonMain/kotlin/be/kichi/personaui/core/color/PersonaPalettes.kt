package be.kichi.personaui.core.color

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import kotlinx.collections.immutable.persistentListOf

/**
 * Named built-in palette presets for convenient theme switching and previews.
 */
@Immutable
public enum class PersonaPalettePreset {
    PhantomCrimson,
    VelvetBlue,
    MidnightYellow,
    ;

    public fun toColors(): PersonaColors = when (this) {
        PhantomCrimson -> PersonaPalettes.PhantomCrimson
        VelvetBlue -> PersonaPalettes.VelvetBlue
        MidnightYellow -> PersonaPalettes.MidnightYellow
    }
}

/**
 * Built-in high-contrast multi-palette presets verified for WCAG AA (>= 4.5:1) text contrast.
 */
public object PersonaPalettes {

    /**
     * Default Persona-5-inspired Phantom Crimson palette: pitch void, crisp paper white,
     * crimson brand accent, and signal yellow highlight.
     */
    public val PhantomCrimson: PersonaColors = PersonaColors(
        canvas = Color(0xFF0A0A0A),
        canvasElevated = Color(0xFF1A1A1A),
        surfacePaper = Color(0xFFF8F8F6),
        surfaceDark = Color(0xFF0D0D0D),
        ink = Color(0xFF000000),
        onDark = Color(0xFFFFFFFF),
        onDarkMuted = Color(0xFFB8B8C0),
        onPaperMuted = Color(0xFF52525B),
        accentPrimary = Color(0xFFE60012),
        onAccentPrimary = Color(0xFFFFFFFF),
        accentSecondary = Color(0xFFFFD400),
        onAccentSecondary = Color(0xFF000000),
        positive = Color(0xFF0F7A36),
        onPositive = Color(0xFFFFFFFF),
        danger = Color(0xFFE60012),
        onDanger = Color(0xFFFFFFFF),
        borderOnLight = Color(0xFF000000),
        borderOnDark = Color(0xFFFFFFFF),
        shadowColor = Color(0xFF000000),
        halftoneOnAccent = Color(0xFF7A000A),
        halftoneOnCanvas = Color(0xFF6B6B73),
        chartSeries = persistentListOf(
            Color(0xFFE60012),
            Color(0xFF1D74F5),
            Color(0xFFFACC15),
            Color(0xFF9CA3AF),
            Color(0xFF0F7A36),
            Color(0xFF7C3AED),
        ),
    )

    /**
     * Persona-3-Reload-inspired Velvet Blue palette: midnight abyss, crisp ice paper,
     * vivid cobalt primary, and electric aether cyan highlight.
     */
    public val VelvetBlue: PersonaColors = PersonaColors(
        canvas = Color(0xFF060B18),
        canvasElevated = Color(0xFF0F1C36),
        surfacePaper = Color(0xFFF4F8FF),
        surfaceDark = Color(0xFF081226),
        ink = Color(0xFF040812),
        onDark = Color(0xFFF4F8FF),
        onDarkMuted = Color(0xFFA9BCD8),
        onPaperMuted = Color(0xFF475569),
        accentPrimary = Color(0xFF0060DF),
        onAccentPrimary = Color(0xFFFFFFFF),
        accentSecondary = Color(0xFF00E5FF),
        onAccentSecondary = Color(0xFF040812),
        positive = Color(0xFF007D5E),
        onPositive = Color(0xFFFFFFFF),
        danger = Color(0xFFD90429),
        onDanger = Color(0xFFFFFFFF),
        borderOnLight = Color(0xFF040812),
        borderOnDark = Color(0xFFF4F8FF),
        shadowColor = Color(0xFF020612),
        halftoneOnAccent = Color(0xFF00327A),
        halftoneOnCanvas = Color(0xFF4A648C),
        chartSeries = persistentListOf(
            Color(0xFF0060DF),
            Color(0xFF00D4FF),
            Color(0xFFD90429),
            Color(0xFF10B981),
            Color(0xFFF59E0B),
            Color(0xFF94A3B8),
        ),
    )

    /**
     * Persona-4-Golden-inspired Midnight Yellow palette: warm noir ink, newsprint paper,
     * bold midnight gold primary (paired with dark ink foreground), and TV-static red highlight.
     */
    public val MidnightYellow: PersonaColors = PersonaColors(
        canvas = Color(0xFF12110C),
        canvasElevated = Color(0xFF211F16),
        surfacePaper = Color(0xFFFFFDF5),
        surfaceDark = Color(0xFF16150E),
        ink = Color(0xFF0D0C08),
        onDark = Color(0xFFFFFDF5),
        onDarkMuted = Color(0xFFC7C2B0),
        onPaperMuted = Color(0xFF57534E),
        accentPrimary = Color(0xFFFFCC00),
        onAccentPrimary = Color(0xFF0D0C08),
        accentSecondary = Color(0xFFD61F1F),
        onAccentSecondary = Color(0xFFFFFFFF),
        positive = Color(0xFF0F7A36),
        onPositive = Color(0xFFFFFFFF),
        danger = Color(0xFFD61F1F),
        onDanger = Color(0xFFFFFFFF),
        borderOnLight = Color(0xFF0D0C08),
        borderOnDark = Color(0xFFFFFDF5),
        shadowColor = Color(0xFF080704),
        halftoneOnAccent = Color(0xFF9E7B00),
        halftoneOnCanvas = Color(0xFF78715C),
        chartSeries = persistentListOf(
            Color(0xFFF5B800),
            Color(0xFFD61F1F),
            Color(0xFF0EA5E9),
            Color(0xFF0F7A36),
            Color(0xFFF97316),
            Color(0xFFA8A29E),
        ),
    )
}
