package be.kichi.personaui.gallery

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import be.kichi.personaui.core.color.PersonaPalettePreset
import be.kichi.personaui.core.preview.PersonaDevicePreviews
import be.kichi.personaui.core.preview.PersonaPreview
import be.kichi.personaui.core.primitive.PersonaText
import be.kichi.personaui.core.shape.NotchEdge
import be.kichi.personaui.core.shape.NotchedRibbonShape
import be.kichi.personaui.core.shape.ParallelogramShape
import be.kichi.personaui.core.shape.PersonaCutouts
import be.kichi.personaui.core.shape.PopOutClipShape
import be.kichi.personaui.core.shape.SlantedCutoutShape
import be.kichi.personaui.core.shape.SpeechBubbleShape
import be.kichi.personaui.core.surface.PersonaSurface
import be.kichi.personaui.core.texture.HalftoneSpec
import be.kichi.personaui.core.texture.PersonaBackdrop
import be.kichi.personaui.core.texture.PersonaBackdropPreset
import be.kichi.personaui.core.theme.PersonaBorderStyle
import be.kichi.personaui.core.theme.PersonaShadowSpec
import be.kichi.personaui.core.theme.PersonaTheme

/**
 * Visual showcase exercising multi-palette tokens, backdrops, halftones,
 * uniform & layered borders, slanted shapes, notched tooltips, speech bubbles, and pop-out clip.
 */
@Composable
public fun PersonaCoreShowcase(
    modifier: Modifier = Modifier,
    palette: PersonaPalettePreset = PersonaPalettePreset.PhantomCrimson,
    backdropPreset: PersonaBackdropPreset = PersonaBackdropPreset.CrimsonBurst,
) {
    PersonaTheme(colors = palette.toColors()) {
        val colors = PersonaTheme.colors
        val typography = PersonaTheme.typography
        val spacing = PersonaTheme.spacing

        PersonaBackdrop(
            preset = backdropPreset,
            modifier = modifier.fillMaxSize(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(spacing.lg),
                verticalArrangement = Arrangement.spacedBy(spacing.md),
            ) {
                PersonaSurface(
                    shape = PersonaTheme.shapes.titleRibbon,
                    backgroundColor = colors.surfacePaper,
                    contentColor = colors.ink,
                    borderStyle = PersonaBorderStyle.Uniform(
                        width = PersonaTheme.borders.bold,
                        color = colors.borderOnLight,
                    ),
                    shadow = PersonaShadowSpec.Standard,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                ) {
                    PersonaText(
                        text = palette.name,
                        style = typography.displayRibbon,
                    )
                }

                PersonaSurface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = PersonaTheme.shapes.heroCard,
                    backgroundColor = colors.surfacePaper,
                    contentColor = colors.ink,
                    shadow = PersonaShadowSpec.Bold,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        PersonaText(text = "Total Balance", style = typography.label, color = colors.onPaperMuted)
                        PersonaText(text = "$4,320.50", style = typography.metricHero)
                        PersonaText(text = "▲ +12.5%", style = typography.label, color = colors.positive)
                    }
                }

                PersonaSurface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = SlantedCutoutShape(PersonaCutouts.RisingSubtle),
                    backgroundColor = colors.accentSecondary,
                    contentColor = colors.onAccentSecondary,
                    halftone = HalftoneSpec.Subtle.copy(color = colors.ink),
                    shadow = PersonaShadowSpec.Standard,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    Column {
                        PersonaText(text = "Monthly Budget", style = typography.label)
                        PersonaText(text = "$3,000", style = typography.metricHero)
                    }
                }

                PersonaSurface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = SlantedCutoutShape(PersonaCutouts.TaperedRight),
                    backgroundColor = colors.surfaceDark,
                    contentColor = colors.onDark,
                    borderStyle = PersonaBorderStyle.Layered(
                        outerColor = colors.borderOnLight,
                        outerInsets = PaddingValues(start = 5.dp, top = 3.dp, end = 4.dp, bottom = 5.dp),
                        middleColor = colors.borderOnDark,
                        middleInsets = PaddingValues(start = 3.dp, top = 2.dp, end = 2.dp, bottom = 3.dp),
                    ),
                    shadow = PersonaShadowSpec.None,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                ) {
                    PersonaText(
                        text = "Layered 3-polygon hand-cut border",
                        style = typography.title,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.md),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PersonaSurface(
                        shape = NotchedRibbonShape(notchEdge = NotchEdge.Bottom),
                        backgroundColor = colors.surfacePaper,
                        contentColor = colors.ink,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        PersonaText(text = "$142.30", style = typography.metricCard)
                    }

                    PersonaSurface(
                        modifier = Modifier.weight(1f),
                        shape = SpeechBubbleShape(),
                        backgroundColor = colors.surfacePaper,
                        contentColor = colors.ink,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    ) {
                        PersonaText(
                            text = "You spent 34% more on dining this month!",
                            style = typography.body,
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.md),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 96.dp, height = 72.dp),
                        contentAlignment = Alignment.BottomCenter,
                    ) {
                        PersonaSurface(
                            modifier = Modifier.fillMaxSize(),
                            shape = SlantedCutoutShape(PersonaCutouts.RisingSubtle),
                            backgroundColor = colors.accentPrimary,
                            contentColor = colors.onAccentPrimary,
                            borderStyle = PersonaBorderStyle.Layered(
                                outerColor = colors.ink,
                                outerInsets = PaddingValues(start = 4.dp, top = 3.dp, end = 3.dp, bottom = 4.dp),
                                middleColor = colors.surfacePaper,
                                middleInsets = PaddingValues(2.dp),
                            ),
                            shadow = PersonaShadowSpec.None,
                            applySafeInsets = false,
                        ) {}
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(PopOutClipShape(bottomEndOffsetY = 6.dp))
                                .padding(horizontal = 16.dp),
                            contentAlignment = Alignment.BottomCenter,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(width = 44.dp, height = 84.dp)
                                    .background(colors.ink),
                            )
                        }
                    }

                    PersonaSurface(
                        onClick = {},
                        modifier = Modifier.weight(1f),
                        shape = ParallelogramShape(skewX = 14.dp),
                        backgroundColor = colors.accentPrimary,
                        contentColor = colors.onAccentPrimary,
                        borderStyle = PersonaBorderStyle.Uniform(
                            width = PersonaTheme.borders.standard,
                            color = colors.borderOnDark,
                        ),
                        shadow = PersonaShadowSpec.Standard,
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        PersonaText(text = "Adjust Budget  >", style = typography.title)
                    }
                }

                Spacer(modifier = Modifier.height(spacing.sm))
            }
        }
    }
}

@PersonaPreview
@Composable
private fun PersonaCoreShowcaseCrimsonPreview() {
    PersonaCoreShowcase(
        palette = PersonaPalettePreset.PhantomCrimson,
        backdropPreset = PersonaBackdropPreset.CrimsonBurst,
    )
}

@PersonaPreview
@Composable
private fun PersonaCoreShowcaseVelvetBluePreview() {
    PersonaCoreShowcase(
        palette = PersonaPalettePreset.VelvetBlue,
        backdropPreset = PersonaBackdropPreset.NoirShards,
    )
}

@PersonaPreview
@Composable
private fun PersonaCoreShowcaseMidnightYellowPreview() {
    PersonaCoreShowcase(
        palette = PersonaPalettePreset.MidnightYellow,
        backdropPreset = PersonaBackdropPreset.HighlightBurst,
    )
}

@PersonaDevicePreviews
@Composable
private fun PersonaCoreShowcaseResponsivePreview() {
    PersonaCoreShowcase(
        palette = PersonaPalettePreset.PhantomCrimson,
        backdropPreset = PersonaBackdropPreset.SlashDiagonal,
    )
}
