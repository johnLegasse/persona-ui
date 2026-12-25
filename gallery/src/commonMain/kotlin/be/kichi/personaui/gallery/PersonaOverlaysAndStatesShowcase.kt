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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import be.kichi.personaui.components.chrome.PersonaSectionRibbon
import be.kichi.personaui.components.chrome.PersonaSectionRibbonStyle
import be.kichi.personaui.components.chrome.PersonaTopBar
import be.kichi.personaui.components.control.PersonaButton
import be.kichi.personaui.components.control.PersonaButtonVariant
import be.kichi.personaui.components.control.PersonaIconButton
import be.kichi.personaui.components.control.PersonaIconButtonStyle
import be.kichi.personaui.components.feedback.PersonaLoaderStyle
import be.kichi.personaui.components.feedback.PersonaLoadingIndicator
import be.kichi.personaui.components.feedback.PersonaSkeletonCard
import be.kichi.personaui.components.feedback.PersonaStateBanner
import be.kichi.personaui.components.feedback.PersonaStateTone
import be.kichi.personaui.components.input.PersonaSwitch
import be.kichi.personaui.components.overlay.PersonaBottomSheet
import be.kichi.personaui.components.overlay.PersonaDialog
import be.kichi.personaui.components.overlay.PersonaPopupMenu
import be.kichi.personaui.components.overlay.PersonaPopupMenuItem
import be.kichi.personaui.components.overlay.PersonaSnackbar
import be.kichi.personaui.components.overlay.PersonaSnackbarHost
import be.kichi.personaui.components.overlay.PersonaSnackbarTone
import be.kichi.personaui.components.overlay.rememberPersonaSnackbarHostState
import be.kichi.personaui.components.scaffold.PersonaScaffold
import be.kichi.personaui.core.color.PersonaPalettePreset
import be.kichi.personaui.core.motion.personaCutIn
import be.kichi.personaui.core.motion.personaDualAxisPop
import be.kichi.personaui.core.preview.PersonaDevicePreviews
import be.kichi.personaui.core.preview.PersonaPreview
import be.kichi.personaui.core.primitive.PersonaIcon
import be.kichi.personaui.core.primitive.PersonaText
import be.kichi.personaui.core.shape.PersonaCutouts
import be.kichi.personaui.core.texture.PersonaBackdropPreset
import be.kichi.personaui.core.texture.PersonaParticleField
import be.kichi.personaui.core.texture.PersonaParticlePreset
import be.kichi.personaui.core.theme.PersonaTheme
import be.kichi.personaui.gallery.icons.GalleryIcons
import be.kichi.personaui.gallery.icons.StylizedCatMascot
import kotlinx.coroutines.launch

/**
 * Interactive showcase exercising [PersonaDialog], [PersonaPopupMenu],
 * [PersonaBottomSheet], [PersonaSnackbarHost], [PersonaLoadingIndicator], [PersonaSkeletonCard],
 * [PersonaStateBanner], [PersonaParticleField], kinetic modifiers, and reduced-motion mode.
 */
@Composable
public fun PersonaOverlaysAndStatesShowcase(
    modifier: Modifier = Modifier,
    palette: PersonaPalettePreset = PersonaPalettePreset.PhantomCrimson,
    initialReducedMotion: Boolean = false,
    onBackClick: (() -> Unit)? = null,
    reducedMotionOverride: Boolean? = null,
    onReducedMotionChange: ((Boolean) -> Unit)? = null,
) {
    var localReducedMotion by remember { mutableStateOf(initialReducedMotion) }
    val reducedMotion = reducedMotionOverride ?: localReducedMotion
    val updateReducedMotion: (Boolean) -> Unit = { enabled ->
        localReducedMotion = enabled
        onReducedMotionChange?.invoke(enabled)
    }

    PersonaTheme(
        colors = palette.toColors(),
        reducedMotion = reducedMotion,
    ) {
        val spacing = PersonaTheme.spacing
        val colors = PersonaTheme.colors
        val snackbarHostState = rememberPersonaSnackbarHostState()
        val scope = rememberCoroutineScope()

        var showDialog by remember { mutableStateOf(false) }
        var showSheet by remember { mutableStateOf(false) }
        var showMenu by remember { mutableStateOf(false) }
        var particlePreset by remember { mutableStateOf(PersonaParticlePreset.ComicStars) }

        Box(modifier = modifier.fillMaxSize()) {
            PersonaScaffold(
                backdropPreset = PersonaBackdropPreset.CrimsonBurst,
                topBar = {
                    PersonaTopBar(
                        title = "States",
                        navigationIcon = if (onBackClick != null) {
                            {
                                PersonaIconButton(
                                    onClick = onBackClick,
                                    contentDescription = "Back",
                                    style = PersonaIconButtonStyle.DarkPlate,
                                ) {
                                    PersonaIcon(GalleryIcons.ArrowBack, contentDescription = null)
                                }
                            }
                        } else {
                            null
                        },
                        actions = {
                            Box {
                                PersonaIconButton(
                                    onClick = { showMenu = true },
                                    contentDescription = "Particles menu",
                                ) {
                                    PersonaIcon(GalleryIcons.FilterSliders, contentDescription = null)
                                }
                                PersonaPopupMenu(
                                    expanded = showMenu,
                                    onDismissRequest = { showMenu = false },
                                ) {
                                    PersonaParticlePreset.entries.forEach { preset ->
                                        PersonaPopupMenuItem(
                                            text = preset.name,
                                            selected = particlePreset == preset,
                                            onClick = {
                                                particlePreset = preset
                                                showMenu = false
                                            },
                                        )
                                    }
                                }
                            }
                        },
                    )
                },
                snackbarHost = { PersonaSnackbarHost(hostState = snackbarHostState) },
            ) { innerPadding ->
                Box(modifier = Modifier.fillMaxSize()) {
                    PersonaParticleField(preset = particlePreset)

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(innerPadding)
                            .padding(horizontal = spacing.lg, vertical = spacing.sm),
                        verticalArrangement = Arrangement.spacedBy(spacing.md),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            PersonaText(
                                text = "Reduced Motion",
                                style = PersonaTheme.typography.title,
                                color = colors.onDark,
                            )
                            PersonaSwitch(
                                checked = reducedMotion,
                                onCheckedChange = updateReducedMotion,
                            )
                        }

                        PersonaSectionRibbon(title = "Overlays & Tickers")

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .personaCutIn(delayMillis = 40),
                            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                        ) {
                            PersonaButton(
                                text = "Dialog",
                                onClick = { showDialog = true },
                                variant = PersonaButtonVariant.Primary,
                                modifier = Modifier.weight(1f),
                            )
                            PersonaButton(
                                text = "Sheet",
                                onClick = { showSheet = true },
                                variant = PersonaButtonVariant.Secondary,
                                modifier = Modifier.weight(1f),
                            )
                        }

                        PersonaButton(
                            text = "Trigger Snackbar",
                            onClick = {
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        message = "Budget limit saved for April!",
                                        actionLabel = "Undo",
                                        tone = PersonaSnackbarTone.Positive,
                                    )
                                }
                            },
                            variant = PersonaButtonVariant.Paper,
                            modifier = Modifier
                                .fillMaxWidth()
                                .personaDualAxisPop(delayMillis = 90),
                        )

                        PersonaSnackbar(
                            message = "Dining spend exceeded $1,000 cap",
                            tone = PersonaSnackbarTone.Danger,
                            actionLabel = "Fix",
                            onActionClick = {},
                        )

                        PersonaSectionRibbon(
                            title = "Loaders & Skeletons",
                            style = PersonaSectionRibbonStyle.DarkBordered,
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            PersonaLoadingIndicator(style = PersonaLoaderStyle.KineticStar)
                            PersonaLoadingIndicator(style = PersonaLoaderStyle.SteppedBubbles)
                        }

                        PersonaSkeletonCard(
                            cutoutSpec = PersonaCutouts.RisingSubtle,
                            height = 68.dp,
                        )

                        PersonaSectionRibbon(title = "Empty & Error States")

                        PersonaStateBanner(
                            title = "NO TRANSACTIONS YET",
                            message = "Link an account to start tracking your monthly targets.",
                            tone = PersonaStateTone.Empty,
                            actionLabel = "Connect",
                            onActionClick = {},
                            mascot = { StylizedCatMascot() },
                        )

                        PersonaStateBanner(
                            title = "SYNC FAILED",
                            message = "Could not reach the market feed. Check your connection.",
                            tone = PersonaStateTone.Error,
                            actionLabel = "Retry",
                            onActionClick = {},
                        )

                        Spacer(modifier = Modifier.height(spacing.lg))
                    }
                }
            }

            if (showDialog) {
                PersonaDialog(
                    title = "Confirm Reset",
                    onDismissRequest = { showDialog = false },
                    dismissButton = {
                        PersonaButton(
                            text = "Cancel",
                            onClick = { showDialog = false },
                            variant = PersonaButtonVariant.Paper,
                        )
                    },
                    confirmButton = {
                        PersonaButton(
                            text = "Reset",
                            onClick = { showDialog = false },
                            variant = PersonaButtonVariant.Danger,
                            showTrailingChevron = true,
                        )
                    },
                ) {
                    PersonaText(
                        text = "Resetting April targets will restore default category caps.",
                        style = PersonaTheme.typography.body,
                    )
                }
            }

            if (showSheet) {
                PersonaBottomSheet(
                    title = "Adjust Cap",
                    onDismissRequest = { showSheet = false },
                ) {
                    PersonaText(
                        text = "Swipe downward or tap outside to dismiss this slanted sheet.",
                        style = PersonaTheme.typography.body,
                    )
                    PersonaButton(
                        text = "Apply Changes",
                        onClick = { showSheet = false },
                        variant = PersonaButtonVariant.Primary,
                        showTrailingChevron = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@PersonaPreview
@Composable
private fun PersonaOverlaysCrimsonPreview() {
    PersonaOverlaysAndStatesShowcase(palette = PersonaPalettePreset.PhantomCrimson)
}

@PersonaPreview
@Composable
private fun PersonaOverlaysVelvetBluePreview() {
    PersonaOverlaysAndStatesShowcase(palette = PersonaPalettePreset.VelvetBlue)
}

@PersonaPreview
@Composable
private fun PersonaOverlaysReducedMotionPreview() {
    PersonaOverlaysAndStatesShowcase(
        palette = PersonaPalettePreset.MidnightYellow,
        initialReducedMotion = true,
    )
}

@PersonaDevicePreviews
@Composable
private fun PersonaOverlaysDevicePreviews() {
    PersonaOverlaysAndStatesShowcase(palette = PersonaPalettePreset.PhantomCrimson)
}
