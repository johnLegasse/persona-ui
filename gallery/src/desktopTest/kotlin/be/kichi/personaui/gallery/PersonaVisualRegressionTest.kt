package be.kichi.personaui.gallery

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.Modifier
import be.kichi.personaui.components.control.PersonaButton
import be.kichi.personaui.components.control.PersonaButtonVariant
import be.kichi.personaui.components.overlay.PersonaBottomSheet
import be.kichi.personaui.components.overlay.PersonaDialog
import be.kichi.personaui.core.color.PersonaPalettePreset
import be.kichi.personaui.core.primitive.PersonaText
import be.kichi.personaui.core.texture.PersonaBackdrop
import be.kichi.personaui.core.texture.PersonaBackdropPreset
import be.kichi.personaui.core.theme.PersonaTheme
import kotlin.test.Test

/**
 * Automated visual regression & golden screenshot test suite covering all 4 Persona reference
 * screens, all 3 built-in palettes, wide tablet/desktop rail layout (`900dp`), `1.5x` font scale
 * accessibility stress test, interactive controls, async states, and modal overlays.
 */
internal class PersonaVisualRegressionTest {

    @Test
    fun `screen 1 my finances matches phantom crimson golden`() {
        PersonaGoldenHarness.verifyGolden(
            name = "screen1_my_finances_crimson",
            widthDp = 360,
            heightDp = 780,
        ) {
            PersonaFinancesScreenShowcase(palette = PersonaPalettePreset.PhantomCrimson)
        }
    }

    @Test
    fun `screen 2 spending matches phantom crimson golden`() {
        PersonaGoldenHarness.verifyGolden(
            name = "screen2_spending_crimson",
            widthDp = 360,
            heightDp = 780,
        ) {
            PersonaSpendingScreenShowcase(palette = PersonaPalettePreset.PhantomCrimson)
        }
    }

    @Test
    fun `screen 3 budget matches phantom crimson golden`() {
        PersonaGoldenHarness.verifyGolden(
            name = "screen3_budget_crimson",
            widthDp = 360,
            heightDp = 780,
        ) {
            PersonaBudgetScreenShowcase(palette = PersonaPalettePreset.PhantomCrimson)
        }
    }

    @Test
    fun `screen 4 more matches phantom crimson golden`() {
        PersonaGoldenHarness.verifyGolden(
            name = "screen4_more_crimson",
            widthDp = 360,
            heightDp = 780,
        ) {
            PersonaMoreScreenShowcase(palette = PersonaPalettePreset.PhantomCrimson)
        }
    }

    @Test
    fun `screen 4 more matches velvet blue palette golden`() {
        PersonaGoldenHarness.verifyGolden(
            name = "screen4_more_velvet_blue",
            widthDp = 360,
            heightDp = 780,
        ) {
            PersonaMoreScreenShowcase(palette = PersonaPalettePreset.VelvetBlue)
        }
    }

    @Test
    fun `screen 4 more matches midnight yellow palette golden`() {
        PersonaGoldenHarness.verifyGolden(
            name = "screen4_more_midnight_yellow",
            widthDp = 360,
            heightDp = 780,
        ) {
            PersonaMoreScreenShowcase(palette = PersonaPalettePreset.MidnightYellow)
        }
    }

    @Test
    fun `screen 4 more adapts cleanly to 900dp desktop rail layout`() {
        PersonaGoldenHarness.verifyGolden(
            name = "screen4_more_tablet_900dp",
            widthDp = 900,
            heightDp = 640,
            densityScale = 1.5f,
        ) {
            PersonaMoreScreenShowcase(palette = PersonaPalettePreset.PhantomCrimson)
        }
    }

    @Test
    fun `screen 3 budget remains unclipped at 1_5x font scale`() {
        PersonaGoldenHarness.verifyGolden(
            name = "screen3_budget_font_1_5x",
            widthDp = 360,
            heightDp = 820,
            fontScale = 1.5f,
        ) {
            PersonaBudgetScreenShowcase(palette = PersonaPalettePreset.PhantomCrimson)
        }
    }

    @Test
    fun `phase 3 controls showcase matches golden`() {
        PersonaGoldenHarness.verifyGolden(
            name = "controls_showcase_crimson",
            widthDp = 360,
            heightDp = 1220,
        ) {
            PersonaControlsShowcase(palette = PersonaPalettePreset.PhantomCrimson)
        }
    }

    @Test
    fun `phase 5 overlays and states showcase matches golden in reduced motion`() {
        PersonaGoldenHarness.verifyGolden(
            name = "overlays_states_crimson",
            widthDp = 360,
            heightDp = 1080,
        ) {
            PersonaOverlaysAndStatesShowcase(
                palette = PersonaPalettePreset.PhantomCrimson,
                initialReducedMotion = true,
            )
        }
    }

    @Test
    fun `phase 5 modal dialog renders over backdrop`() {
        PersonaGoldenHarness.verifyGolden(
            name = "overlay_dialog_crimson",
            widthDp = 360,
            heightDp = 520,
        ) {
            PersonaTheme(reducedMotion = true) {
                Box(modifier = Modifier.fillMaxSize()) {
                    PersonaBackdrop(preset = PersonaBackdropPreset.CrimsonBurst)
                    PersonaDialog(
                        title = "Confirm Reset",
                        onDismissRequest = {},
                        dismissButton = {
                            PersonaButton(
                                text = "Cancel",
                                onClick = {},
                                variant = PersonaButtonVariant.Paper,
                            )
                        },
                        confirmButton = {
                            PersonaButton(
                                text = "Reset",
                                onClick = {},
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
            }
        }
    }

    @Test
    fun `phase 5 slanted bottom sheet renders over backdrop`() {
        PersonaGoldenHarness.verifyGolden(
            name = "overlay_bottom_sheet_crimson",
            widthDp = 360,
            heightDp = 520,
        ) {
            PersonaTheme(reducedMotion = true) {
                Box(modifier = Modifier.fillMaxSize()) {
                    PersonaBackdrop(preset = PersonaBackdropPreset.NoirShards)
                    PersonaBottomSheet(
                        title = "Adjust Cap",
                        onDismissRequest = {},
                    ) {
                        PersonaText(
                            text = "Swipe downward or tap outside to dismiss this slanted sheet.",
                            style = PersonaTheme.typography.body,
                        )
                        PersonaButton(
                            text = "Apply Changes",
                            onClick = {},
                            variant = PersonaButtonVariant.Primary,
                            showTrailingChevron = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }

    @Test
    fun `phase 7 p5 core collage matches phantom crimson golden`() {
        PersonaGoldenHarness.verifyGolden(
            name = "p5_core_collage_crimson",
            widthDp = 360,
            heightDp = 780,
        ) {
            PersonaP5CoreShowcase(
                palette = PersonaPalettePreset.PhantomCrimson,
                reducedMotion = true,
            )
        }
    }

    @Test
    fun `phase 7 p5 core collage matches velvet blue golden`() {
        PersonaGoldenHarness.verifyGolden(
            name = "p5_core_collage_velvet_blue",
            widthDp = 360,
            heightDp = 780,
        ) {
            PersonaP5CoreShowcase(
                palette = PersonaPalettePreset.VelvetBlue,
                reducedMotion = true,
            )
        }
    }

    @Test
    fun `phase 8 p5 hud components match phantom crimson golden`() {
        PersonaGoldenHarness.verifyGolden(
            name = "p5_hud_components_crimson",
            widthDp = 360,
            heightDp = 820,
        ) {
            PersonaP5HudShowcase(
                palette = PersonaPalettePreset.PhantomCrimson,
                reducedMotion = true,
            )
        }
    }

    @Test
    fun `phase 8 p5 hud components match midnight yellow golden`() {
        PersonaGoldenHarness.verifyGolden(
            name = "p5_hud_components_midnight_yellow",
            widthDp = 360,
            heightDp = 820,
        ) {
            PersonaP5HudShowcase(
                palette = PersonaPalettePreset.MidnightYellow,
                reducedMotion = true,
            )
        }
    }

    @Test
    fun `phase 9 theatrical cut in and impact callout match crimson golden`() {
        PersonaGoldenHarness.verifyGolden(
            name = "p5_theatrical_overlays_crimson",
            widthDp = 360,
            heightDp = 640,
        ) {
            PersonaP5TheatricalOverlayShowcase(palette = PersonaPalettePreset.PhantomCrimson)
        }
    }

    @Test
    fun `phase 9 diagonal screen wipe mid slash matches crimson golden`() {
        PersonaGoldenHarness.verifyGolden(
            name = "p5_screen_wipe_mid_slash_crimson",
            widthDp = 360,
            heightDp = 780,
        ) {
            PersonaP5MidWipeShowcase(palette = PersonaPalettePreset.PhantomCrimson)
        }
    }

    @Test
    fun `phase 10 p5 interactive hub matches phantom crimson golden`() {
        PersonaGoldenHarness.verifyGolden(
            name = "p5_interactive_hub_crimson",
            widthDp = 360,
            heightDp = 860,
        ) {
            PersonaTheme(
                colors = PersonaPalettePreset.PhantomCrimson.toColors(),
                reducedMotion = true,
            ) {
                PersonaP5InteractiveHubScreen(
                    palette = PersonaPalettePreset.PhantomCrimson,
                    onSelectPalette = {},
                    onBackClick = {},
                )
            }
        }
    }

    @Test
    fun `phase 10 p5 interactive hub adapts cleanly to 960dp desktop 2 pane layout`() {
        PersonaGoldenHarness.verifyGolden(
            name = "p5_interactive_hub_desktop_960dp",
            widthDp = 960,
            heightDp = 640,
            densityScale = 1.5f,
        ) {
            PersonaTheme(
                colors = PersonaPalettePreset.PhantomCrimson.toColors(),
                reducedMotion = true,
            ) {
                PersonaP5InteractiveHubScreen(
                    palette = PersonaPalettePreset.PhantomCrimson,
                    onSelectPalette = {},
                    onBackClick = {},
                )
            }
        }
    }

    @Test
    fun `app patterns and pin showcase matches phantom crimson golden`() {
        PersonaGoldenHarness.verifyGolden(
            name = "app_patterns_crimson",
            widthDp = 360,
            heightDp = 1640,
        ) {
            PersonaAppPatternsShowcase(
                palette = PersonaPalettePreset.PhantomCrimson,
                reducedMotion = true,
            )
        }
    }

    @Test
    fun `navigation and disclosure showcase matches phantom crimson golden`() {
        PersonaGoldenHarness.verifyGolden(
            name = "nav_disclosure_crimson",
            widthDp = 360,
            heightDp = 1460,
        ) {
            PersonaNavigationAndDisclosureShowcase(
                palette = PersonaPalettePreset.PhantomCrimson,
                reducedMotion = true,
            )
        }
    }

    @Test
    fun `data display showcase matches phantom crimson golden`() {
        PersonaGoldenHarness.verifyGolden(
            name = "data_display_crimson",
            widthDp = 360,
            heightDp = 1660,
        ) {
            PersonaDataDisplayShowcase(
                palette = PersonaPalettePreset.PhantomCrimson,
                reducedMotion = true,
            )
        }
    }

    @Test
    fun `reorganized gallery catalog hub matches phantom crimson golden`() {
        PersonaGoldenHarness.verifyGolden(
            name = "gallery_catalog_crimson",
            widthDp = 360,
            heightDp = 1280,
        ) {
            PersonaGalleryApp(
                state = PersonaGalleryAppState(
                    initialTab = PersonaGalleryTab.Catalog,
                    initialPalette = PersonaPalettePreset.PhantomCrimson,
                    initialReducedMotion = true,
                ),
            )
        }
    }
}
