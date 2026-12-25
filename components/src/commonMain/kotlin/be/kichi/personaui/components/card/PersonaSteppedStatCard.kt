package be.kichi.personaui.components.card

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import be.kichi.personaui.core.primitive.PersonaRansomStyle
import be.kichi.personaui.core.primitive.PersonaRansomText
import be.kichi.personaui.core.primitive.PersonaText
import be.kichi.personaui.core.shape.PersonaCutouts
import be.kichi.personaui.core.shape.PersonaSteppedPanelShape
import be.kichi.personaui.core.shape.SlantedCutoutShape
import be.kichi.personaui.core.surface.PersonaSurface
import be.kichi.personaui.core.theme.PersonaBorderStyle
import be.kichi.personaui.core.theme.PersonaShadowSpec
import be.kichi.personaui.core.theme.PersonaTheme
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

/** Key-value telemetry entry inside [PersonaSteppedStatCard]. */
@Immutable
public data class PersonaStatRowItem(
    public val label: String,
    public val value: String,
    public val accentValue: Boolean = false,
)

/**
 * Computes a clean P5R staircase profile matching the given [rowCount].
 */
internal fun defaultSteppedFractions(rowCount: Int): ImmutableList<Float> {
    if (rowCount <= 1) return listOf(0.96f).toImmutableList()
    return List(rowCount) { idx ->
        when (idx % 3) {
            0 -> 0.89f
            1 -> 0.99f
            else -> 0.92f
        }
    }.toImmutableList()
}

/**
 * Multi-tier cascading Persona 5 status panel (inspired by Ren's status HUD):
 * combines an overlapping stark-paper header ribbon (`title` + optional `levelTag` / `subtitle`)
 * with a staircase-notched [PersonaSteppedPanelShape] key-value telemetry body.
 */
@Composable
public fun PersonaSteppedStatCard(
    title: String,
    rows: ImmutableList<PersonaStatRowItem>,
    modifier: Modifier = Modifier,
    levelTag: String? = null,
    subtitle: String? = null,
    rowWidthFractions: ImmutableList<Float>? = null,
    footer: (@Composable () -> Unit)? = null,
) {
    val colors = PersonaTheme.colors
    val typography = PersonaTheme.typography
    val spacing = PersonaTheme.spacing
    val fractions = remember(rows.size, rowWidthFractions) {
        rowWidthFractions ?: defaultSteppedFractions(rows.size.coerceAtLeast(2))
    }

    Box(modifier = modifier.fillMaxWidth()) {
        // Tier 2: Stepped dark-ink staircase stat body
        PersonaSurface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp),
            shape = PersonaSteppedPanelShape(rowWidthFractions = fractions),
            backgroundColor = colors.surfaceDark,
            contentColor = colors.onDark,
            borderStyle = PersonaBorderStyle.Uniform(
                width = PersonaTheme.borders.bold,
                color = colors.borderOnDark,
            ),
            shadow = PersonaShadowSpec.Bold,
            applySafeInsets = false,
            contentPadding = PaddingValues(start = 18.dp, end = 26.dp, top = 22.dp, bottom = 14.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(spacing.xs),
            ) {
                rows.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        PersonaText(
                            text = row.label,
                            style = typography.label,
                            color = colors.onDarkMuted,
                        )
                        PersonaText(
                            text = "•",
                            style = typography.caption,
                            color = colors.accentPrimary,
                        )
                        PersonaText(
                            text = row.value,
                            style = typography.title,
                            color = if (row.accentValue) colors.accentSecondary else colors.onDark,
                            tabularNumbers = true,
                        )
                    }
                }

                if (footer != null) {
                    Box(modifier = Modifier.padding(top = spacing.xs)) {
                        footer()
                    }
                }
            }
        }

        // Tier 1: Cascading stark-paper header ribbon overlapping top edge
        PersonaSurface(
            modifier = Modifier
                .zIndex(1f)
                .offset(x = 8.dp, y = 0.dp),
            shape = SlantedCutoutShape(PersonaCutouts.TitleRibbon),
            backgroundColor = colors.surfacePaper,
            contentColor = colors.ink,
            borderStyle = PersonaBorderStyle.Uniform(
                width = PersonaTheme.borders.bold,
                color = colors.borderOnLight,
            ),
            shadow = PersonaShadowSpec.Standard,
            applySafeInsets = false,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (!levelTag.isNullOrBlank()) {
                    PersonaSurface(
                        shape = SlantedCutoutShape(PersonaCutouts.SectionRibbon),
                        backgroundColor = colors.accentPrimary,
                        contentColor = colors.onAccentPrimary,
                        borderStyle = PersonaBorderStyle.None,
                        shadow = PersonaShadowSpec.None,
                        applySafeInsets = false,
                        contentPadding = PaddingValues(horizontal = 7.dp, vertical = 2.dp),
                    ) {
                        PersonaText(
                            text = levelTag,
                            style = typography.caption,
                            color = colors.onAccentPrimary,
                            tabularNumbers = true,
                        )
                    }
                }
                PersonaRansomText(
                    text = title,
                    style = PersonaRansomStyle.InvertedAccent,
                    textStyle = typography.title,
                    color = colors.ink,
                    paperColor = colors.surfaceDark,
                    inkColor = colors.onDark,
                )
                if (!subtitle.isNullOrBlank()) {
                    PersonaText(
                        text = subtitle,
                        style = typography.caption,
                        color = colors.onPaperMuted,
                        tabularNumbers = true,
                    )
                }
            }
        }
    }
}
