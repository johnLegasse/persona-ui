package be.kichi.personaui.core.typography

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import be.kichi.personaui.core.resources.Res
import be.kichi.personaui.core.resources.archivo_black_regular
import be.kichi.personaui.core.resources.barlow_semi_condensed_bold
import be.kichi.personaui.core.resources.barlow_semi_condensed_extrabold
import be.kichi.personaui.core.resources.barlow_semi_condensed_medium
import be.kichi.personaui.core.resources.barlow_semi_condensed_semibold
import org.jetbrains.compose.resources.Font

/**
 * Bundled SIL OFL font families powering the default Persona UI typography.
 *
 * - Display / Ribbon headlines: Archivo Black
 * - Body, metadata & tabular numerals: Barlow Semi Condensed (Medium–ExtraBold)
 */
public object PersonaFonts {

    @Composable
    public fun displayFontFamily(): FontFamily {
        val black = Font(Res.font.archivo_black_regular, weight = FontWeight.Black)
        val extraBold = Font(Res.font.archivo_black_regular, weight = FontWeight.ExtraBold)
        val bold = Font(Res.font.archivo_black_regular, weight = FontWeight.Bold)
        return remember(black, extraBold, bold) {
            FontFamily(black, extraBold, bold)
        }
    }

    @Composable
    public fun bodyFontFamily(): FontFamily {
        val medium = Font(Res.font.barlow_semi_condensed_medium, weight = FontWeight.Medium)
        val semiBold = Font(Res.font.barlow_semi_condensed_semibold, weight = FontWeight.SemiBold)
        val bold = Font(Res.font.barlow_semi_condensed_bold, weight = FontWeight.Bold)
        val extraBold = Font(Res.font.barlow_semi_condensed_extrabold, weight = FontWeight.ExtraBold)
        return remember(medium, semiBold, bold, extraBold) {
            FontFamily(medium, semiBold, bold, extraBold)
        }
    }
}
