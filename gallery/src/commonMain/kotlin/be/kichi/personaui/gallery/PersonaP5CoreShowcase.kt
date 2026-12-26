package be.kichi.personaui.gallery

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import be.kichi.personaui.core.color.PersonaPalettePreset
import be.kichi.personaui.core.motion.personaSelectionSlash
import be.kichi.personaui.core.preview.PersonaDevicePreviews
import be.kichi.personaui.core.preview.PersonaPreview
import be.kichi.personaui.core.primitive.PersonaRansomStyle
import be.kichi.personaui.core.primitive.PersonaRansomText
import be.kichi.personaui.core.primitive.PersonaText
import be.kichi.personaui.core.shape.ParallelogramShape
import be.kichi.personaui.core.shape.PersonaStarburstShape
import be.kichi.personaui.core.shape.PersonaSteppedPanelShape
import be.kichi.personaui.core.shape.PersonaSweepRibbonShape
import be.kichi.personaui.core.shape.TailEdge
import be.kichi.personaui.core.surface.PersonaSurface
import be.kichi.personaui.core.texture.PersonaBackdrop
import be.kichi.personaui.core.texture.PersonaBackdropPreset
import be.kichi.personaui.core.texture.PersonaSplatterZone
import be.kichi.personaui.core.texture.personaInkSplatter
import be.kichi.personaui.core.theme.PersonaBorderStyle
import be.kichi.personaui.core.theme.PersonaShadowSpec
import be.kichi.personaui.core.theme.PersonaTheme
import kotlinx.collections.immutable.persistentListOf

/**
 * Visual showcase exercising the Persona 5 punk-zine core engine:
 * [PersonaBackdropPreset.StarSpiral], diagonal background watermark typography,
 * [personaInkSplatter], [PersonaRansomText] (all 4 styles), [PersonaStarburstShape],
 * [PersonaSteppedPanelShape], [PersonaSweepRibbonShape], and stepped-cadence
 * [personaSelectionSlash].
 */
@Composable
public fun PersonaP5CoreShowcase(
    modifier: Modifier = Modifier,
    palette: PersonaPalettePreset = PersonaPalettePreset.PhantomCrimson,
    reducedMotion: Boolean = false,
) {
    PersonaTheme(
        colors = palette.toColors(),
        reducedMotion = reducedMotion,
    ) {
        val colors = PersonaTheme.colors
        val typography = PersonaTheme.typography
        val spacing = PersonaTheme.spacing
        var activeRow by remember { mutableIntStateOf(0) }

        PersonaBackdrop(
            preset = PersonaBackdropPreset.StarSpiral,
            watermarkText = "WANTED",
            watermarkAlpha = 0.20f,
            watermarkColor = colors.accentPrimary,
            modifier = modifier.fillMaxSize(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .personaInkSplatter(
                        color = colors.surfacePaper.copy(alpha = 0.88f),
                        seed = 5,
                        count = 22,
                        zone = PersonaSplatterZone.Corners,
                    )
                    .verticalScroll(rememberScrollState()),
                contentAlignment = Alignment.TopCenter,
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 680.dp)
                        .fillMaxWidth()
                        .padding(horizontal = spacing.lg, vertical = spacing.lg),
                    verticalArrangement = Arrangement.spacedBy(spacing.md),
                ) {
                // 1. Ransom Headline (`ComMAnD`)
                PersonaRansomText(
                    text = "COMMAND",
                    style = PersonaRansomStyle.Headline,
                    textStyle = typography.displayRibbon,
                    seed = 5,
                )

                // 2. Curved Sweep Battle Banner
                PersonaSurface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = PersonaSweepRibbonShape(tailEdge = TailEdge.Start),
                    backgroundColor = colors.surfaceDark,
                    contentColor = colors.onDark,
                    borderStyle = PersonaBorderStyle.Uniform(
                        width = PersonaTheme.borders.bold,
                        color = colors.borderOnDark,
                    ),
                    shadow = PersonaShadowSpec.Standard,
                    applySafeInsets = false,
                    contentPadding = PaddingValues(start = 34.dp, end = 18.dp, top = 12.dp, bottom = 14.dp),
                ) {
                    PersonaText(
                        text = "All right! The first move is ours!",
                        style = typography.title,
                    )
                }

                // 3. InvertedAccent + CommandHighlight + Stepped Selection Slash Stack
                val commands = remember {
                    persistentListOf(
                        "PERSONA" to "Use a Skill",
                        "ATTACK" to "Use Melee Weapon",
                        "GUARD" to "Defend Yourself",
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    commands.forEachIndexed { idx, (label, subtitle) ->
                        val isActive = idx == activeRow
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .personaSelectionSlash(
                                    active = isActive,
                                    secondaryColor = Color(0xFF00E5FF),
                                )
                                .clickable { activeRow = idx },
                        ) {
                            PersonaSurface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = ParallelogramShape(skewX = 10.dp),
                                backgroundColor = if (isActive) Color.Transparent else colors.surfaceDark,
                                contentColor = colors.onDark,
                                borderStyle = if (isActive) {
                                    PersonaBorderStyle.None
                                } else {
                                    PersonaBorderStyle.Uniform(
                                        width = PersonaTheme.borders.thin,
                                        color = colors.borderOnDark.copy(alpha = 0.7f),
                                    )
                                },
                                shadow = PersonaShadowSpec.None,
                                applySafeInsets = false,
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 7.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    PersonaRansomText(
                                        text = label,
                                        style = PersonaRansomStyle.CommandHighlight,
                                        textStyle = typography.title,
                                        color = if (isActive) colors.onAccentPrimary else colors.onDark,
                                    )
                                    PersonaText(
                                        text = subtitle,
                                        style = typography.caption,
                                        color = if (isActive) colors.onAccentPrimary else colors.onDarkMuted,
                                    )
                                }
                            }
                        }
                    }
                }

                // 4. Stepped Staircase Status Panel + Spiky Starburst Badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.md),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PersonaSurface(
                        modifier = Modifier.weight(1f),
                        shape = PersonaSteppedPanelShape(
                            rowWidthFractions = persistentListOf(0.88f, 0.98f, 0.91f),
                        ),
                        backgroundColor = colors.surfaceDark,
                        contentColor = colors.onDark,
                        borderStyle = PersonaBorderStyle.Uniform(
                            width = PersonaTheme.borders.bold,
                            color = colors.borderOnDark,
                        ),
                        shadow = PersonaShadowSpec.Bold,
                        applySafeInsets = false,
                        contentPadding = PaddingValues(start = 18.dp, end = 24.dp, top = 12.dp, bottom = 12.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            PersonaRansomText(
                                text = "Pixie",
                                style = PersonaRansomStyle.InvertedAccent,
                                textStyle = typography.title,
                                color = colors.onDark,
                            )
                            PersonaText(text = "Melee Atk  •  316", style = typography.label, tabularNumbers = true)
                            PersonaText(text = "Ranged Atk •  216×8", style = typography.label, tabularNumbers = true)
                            PersonaText(text = "Defense    •  338", style = typography.label, tabularNumbers = true)
                        }
                    }

                    PersonaSurface(
                        modifier = Modifier.size(width = 114.dp, height = 104.dp),
                        shape = PersonaStarburstShape(points = 14, innerRadiusRatio = 0.68f, seed = 3),
                        backgroundColor = colors.surfaceDark,
                        contentColor = colors.onDark,
                        borderStyle = PersonaBorderStyle.Uniform(
                            width = PersonaTheme.borders.standard,
                            color = colors.borderOnDark,
                        ),
                        shadow = PersonaShadowSpec.Standard,
                        applySafeInsets = false,
                        contentPadding = PaddingValues(12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            PersonaText(text = "RANK", style = typography.caption, color = colors.accentSecondary)
                            PersonaText(text = "3 MAX", style = typography.title, color = colors.onDark)
                        }
                    }
                }

                // 5. Impact Ransom Callout (`1 MORE`)
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    PersonaRansomText(
                        text = "1 MORE",
                        style = PersonaRansomStyle.Impact,
                        textStyle = typography.displayRibbon,
                        seed = 11,
                        letterSpacing = 3.dp,
                    )
                }

                Spacer(modifier = Modifier.height(spacing.md))
                }
            }
        }
    }
}

@PersonaPreview
@Composable
private fun PersonaP5CoreCrimsonPreview() {
    PersonaP5CoreShowcase(palette = PersonaPalettePreset.PhantomCrimson)
}

@PersonaPreview
@Composable
private fun PersonaP5CoreVelvetBluePreview() {
    PersonaP5CoreShowcase(palette = PersonaPalettePreset.VelvetBlue)
}

@PersonaDevicePreviews
@Composable
private fun PersonaP5CoreDevicePreviews() {
    PersonaP5CoreShowcase(palette = PersonaPalettePreset.PhantomCrimson)
}
