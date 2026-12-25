package be.kichi.personaui.gallery

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import be.kichi.personaui.components.card.PersonaCard
import be.kichi.personaui.components.chrome.PersonaSectionRibbon
import be.kichi.personaui.components.chrome.PersonaTopBar
import be.kichi.personaui.components.control.PersonaButton
import be.kichi.personaui.components.control.PersonaButtonVariant
import be.kichi.personaui.components.control.PersonaIconButton
import be.kichi.personaui.components.control.PersonaIconButtonStyle
import be.kichi.personaui.components.motion.PersonaTransitionHost
import be.kichi.personaui.components.motion.PersonaWipeOverlay
import be.kichi.personaui.components.motion.PersonaWipeStyle
import be.kichi.personaui.components.overlay.PersonaCutInBanner
import be.kichi.personaui.components.overlay.PersonaImpactCallout
import be.kichi.personaui.components.scaffold.PersonaScaffold
import be.kichi.personaui.core.color.PersonaPalettePreset
import be.kichi.personaui.core.feedback.PersonaFeedbackEvent
import be.kichi.personaui.core.preview.PersonaPreview
import be.kichi.personaui.core.primitive.PersonaIcon
import be.kichi.personaui.core.primitive.PersonaText
import be.kichi.personaui.core.shape.PersonaCutouts
import be.kichi.personaui.core.texture.PersonaBackdrop
import be.kichi.personaui.core.texture.PersonaBackdropPreset
import be.kichi.personaui.core.theme.PersonaTheme
import be.kichi.personaui.gallery.icons.GalleryIcons
import be.kichi.personaui.gallery.icons.StylizedCatMascot

@Immutable
private data class WipeDemoCardState(
    val cardNumber: Int,
    val style: PersonaWipeStyle,
)

/**
 * Interactive showcase exercising [PersonaTransitionHost] (all 3 wipe styles),
 * [PersonaCutInBanner], [PersonaImpactCallout], and `PersonaTheme.feedback` haptic events.
 */
@Composable
public fun PersonaP5MotionShowcase(
    modifier: Modifier = Modifier,
    palette: PersonaPalettePreset = PersonaPalettePreset.PhantomCrimson,
    reducedMotion: Boolean = false,
    onBackClick: (() -> Unit)? = null,
) {
    PersonaTheme(
        colors = palette.toColors(),
        reducedMotion = reducedMotion,
    ) {
        val spacing = PersonaTheme.spacing
        val feedback = PersonaTheme.feedback
        var cardState by remember {
            mutableStateOf(WipeDemoCardState(cardNumber = 1, style = PersonaWipeStyle.DiagonalSlashWipe))
        }
        var showImpact by remember { mutableStateOf(false) }
        var showCutIn by remember { mutableStateOf(true) }

        val triggerWipe: (PersonaWipeStyle) -> Unit = { chosenStyle ->
            cardState = WipeDemoCardState(
                cardNumber = (cardState.cardNumber % 3) + 1,
                style = chosenStyle,
            )
        }

        Box(modifier = modifier.fillMaxSize()) {
            PersonaScaffold(
                backdropPreset = PersonaBackdropPreset.StarSpiral,
                backdropWatermark = "SHOWTIME",
                topBar = {
                    PersonaTopBar(
                        title = "Transitions",
                        navigationIcon = if (onBackClick != null) {
                            {
                                PersonaIconButton(
                                    onClick = {
                                        feedback.trigger(PersonaFeedbackEvent.Cancel)
                                        onBackClick()
                                    },
                                    contentDescription = "Back",
                                    style = PersonaIconButtonStyle.DarkPlate,
                                ) {
                                    PersonaIcon(GalleryIcons.ArrowBack, contentDescription = null)
                                }
                            }
                        } else {
                            null
                        },
                    )
                },
            ) { innerPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = spacing.md, vertical = spacing.sm),
                    verticalArrangement = Arrangement.spacedBy(spacing.md),
                ) {
                    PersonaSectionRibbon(title = "Screen Wipes")

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp),
                    ) {
                        PersonaTransitionHost(
                            targetState = cardState,
                            wipeStyle = cardState.style,
                        ) { activeCard ->
                            PersonaCard(
                                cutoutSpec = PersonaCutouts.alternating(activeCard.cardNumber - 1),
                                modifier = Modifier.fillMaxSize(),
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    PersonaText(
                                        text = "CARD #${activeCard.cardNumber} • ${activeCard.style.name}",
                                        style = PersonaTheme.typography.title,
                                    )
                                    PersonaText(
                                        text = "Tap Slash, Star, or Paper to cycle demo cards behind a physical screen wipe.",
                                        style = PersonaTheme.typography.body,
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                    ) {
                        PersonaButton(
                            text = "Slash",
                            onClick = { triggerWipe(PersonaWipeStyle.DiagonalSlashWipe) },
                            variant = PersonaButtonVariant.Primary,
                            modifier = Modifier.weight(1f),
                        )
                        PersonaButton(
                            text = "Star",
                            onClick = { triggerWipe(PersonaWipeStyle.StarBurstWipe) },
                            variant = PersonaButtonVariant.Secondary,
                            modifier = Modifier.weight(1f),
                        )
                        PersonaButton(
                            text = "Paper",
                            onClick = { triggerWipe(PersonaWipeStyle.PaperCutSlide) },
                            variant = PersonaButtonVariant.Paper,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    PersonaSectionRibbon(title = "Theatrical Cut-In & Impact")

                    PersonaCutInBanner(
                        visible = showCutIn,
                        headline = "SHOWTIME",
                        caption = "Target reached — all-out bonus unlocked!",
                        portrait = { StylizedCatMascot() },
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                    ) {
                        PersonaButton(
                            text = "1 MORE!",
                            onClick = { showImpact = true },
                            variant = PersonaButtonVariant.Primary,
                            showTrailingChevron = true,
                            modifier = Modifier.weight(1f),
                        )
                        PersonaButton(
                            text = if (showCutIn) "Hide Cut-In" else "Show Cut-In",
                            onClick = {
                                feedback.trigger(PersonaFeedbackEvent.Select)
                                showCutIn = !showCutIn
                            },
                            variant = PersonaButtonVariant.OutlineDark,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    Spacer(modifier = Modifier.height(spacing.sm))
                }
            }

            if (showImpact) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    PersonaImpactCallout(
                        visible = true,
                        text = "1 MORE",
                        subtitle = "Bonus Turn",
                        onDismiss = { showImpact = false },
                    )
                }
            }
        }
    }
}

/**
 * Deterministic golden-test composition rendering [PersonaCutInBanner] and [PersonaImpactCallout]
 * together over a `StarSpiral` backdrop.
 */
@Composable
public fun PersonaP5TheatricalOverlayShowcase(
    modifier: Modifier = Modifier,
    palette: PersonaPalettePreset = PersonaPalettePreset.PhantomCrimson,
) {
    PersonaTheme(
        colors = palette.toColors(),
        reducedMotion = true,
    ) {
        PersonaBackdrop(
            preset = PersonaBackdropPreset.StarSpiral,
            watermarkText = "ALL OUT",
            watermarkAlpha = 0.16f,
            modifier = modifier.fillMaxSize(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 36.dp),
                verticalArrangement = Arrangement.SpaceEvenly,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                PersonaCutInBanner(
                    visible = true,
                    headline = "SHOWTIME",
                    caption = "All-out budget target achieved!",
                    portrait = { StylizedCatMascot() },
                )

                PersonaImpactCallout(
                    visible = true,
                    text = "1 MORE",
                    subtitle = "Bonus Action",
                    autoDismissMillis = 0L,
                    onDismiss = {},
                )
            }
        }
    }
}

/**
 * Deterministic golden-test snapshot capturing [PersonaWipeOverlay] mid-slash (`progress = 0.38f`).
 */
@Composable
public fun PersonaP5MidWipeShowcase(
    modifier: Modifier = Modifier,
    palette: PersonaPalettePreset = PersonaPalettePreset.PhantomCrimson,
) {
    PersonaTheme(
        colors = palette.toColors(),
        reducedMotion = true,
    ) {
        Box(modifier = modifier.fillMaxSize()) {
            PersonaFinancesScreenShowcase(palette = palette)
            PersonaWipeOverlay(
                progressProvider = { 0.38f },
                wipeStyle = PersonaWipeStyle.DiagonalSlashWipe,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@PersonaPreview
@Composable
private fun PersonaP5MotionShowcasePreview() {
    PersonaP5MotionShowcase()
}

@PersonaPreview
@Composable
private fun PersonaP5TheatricalOverlayPreview() {
    PersonaP5TheatricalOverlayShowcase()
}
