package be.kichi.personaui.gallery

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
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import be.kichi.personaui.components.card.PersonaCard
import be.kichi.personaui.components.card.PersonaCardTone
import be.kichi.personaui.components.card.PersonaSloganBanner
import be.kichi.personaui.components.chrome.PersonaHeroHeader
import be.kichi.personaui.components.chrome.PersonaSectionRibbon
import be.kichi.personaui.components.chrome.PersonaSectionRibbonStyle
import be.kichi.personaui.components.control.PersonaButton
import be.kichi.personaui.components.control.PersonaButtonVariant
import be.kichi.personaui.components.feedback.PersonaStateBanner
import be.kichi.personaui.components.feedback.PersonaStateTone
import be.kichi.personaui.components.input.PersonaSearchBar
import be.kichi.personaui.components.input.PersonaSearchBarStyle
import be.kichi.personaui.components.input.matchesSearchQuery
import be.kichi.personaui.components.list.PersonaMenuDeck
import be.kichi.personaui.components.list.PersonaMenuTile
import be.kichi.personaui.components.overlay.PersonaCutInBanner
import be.kichi.personaui.components.overlay.PersonaImpactCallout
import be.kichi.personaui.core.color.PersonaPalettePreset
import be.kichi.personaui.core.feedback.PersonaFeedbackEvent
import be.kichi.personaui.core.preview.PersonaPreview
import be.kichi.personaui.core.primitive.PersonaIcon
import be.kichi.personaui.core.primitive.PersonaText
import be.kichi.personaui.core.shape.PersonaCutouts
import be.kichi.personaui.core.texture.PersonaBackdrop
import be.kichi.personaui.core.texture.PersonaBackdropPreset
import be.kichi.personaui.core.theme.PersonaShadowSpec
import be.kichi.personaui.core.theme.PersonaTheme
import be.kichi.personaui.gallery.icons.GalleryIcons
import be.kichi.personaui.gallery.icons.StylizedCatMascot
import be.kichi.personaui.gallery.icons.StylizedCityscapeSilhouette
import be.kichi.personaui.gallery.icons.StylizedComicBust
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList

/** Single navigable showcase item inside a [CatalogSection]. */
@Immutable
internal data class CatalogEntry(
    val title: String,
    val subtitle: String,
    val keywords: String,
    val icon: ImageVector,
    val destination: PersonaGalleryDestination,
)

/** Logical group of Persona UI showcases displayed in the Gallery Catalog tab. */
@Immutable
internal data class CatalogSection(
    val id: String,
    val title: String,
    val entries: ImmutableList<CatalogEntry>,
)

internal fun defaultCatalogSections(): ImmutableList<CatalogSection> = persistentListOf(
    CatalogSection(
        id = "foundations",
        title = "Foundations",
        entries = persistentListOf(
            CatalogEntry(
                title = "Core Tokens & Shapes",
                subtitle = "Palettes, cutouts, borders, halftones & backdrops",
                keywords = "core color palette shape border shadow halftone backdrop surface",
                icon = GalleryIcons.CatalogGrid,
                destination = PersonaGalleryDestination.CorePrimitives(initialSection = "core"),
            ),
            CatalogEntry(
                title = "Punk-Zine Collage & Slash",
                subtitle = "Ransom text, StarSpiral, organic shapes & ink splatter",
                keywords = "p5 ransom text collage starburst spiral splatter slash cursor",
                icon = GalleryIcons.SparkStar,
                destination = PersonaGalleryDestination.CorePrimitives(initialSection = "p5"),
            ),
            CatalogEntry(
                title = "Typography Scale",
                subtitle = "Display ribbons, tabular metrics & condensed labels",
                keywords = "typography font text specimen headline metric tabular",
                icon = GalleryIcons.EditPencil,
                destination = PersonaGalleryDestination.CorePrimitives(initialSection = "type"),
            ),
        ),
    ),
    CatalogSection(
        id = "actions_inputs",
        title = "Actions & Inputs",
        entries = persistentListOf(
            CatalogEntry(
                title = "Controls & Form Inputs",
                subtitle = "Buttons, FABs, search, dropdowns, chips, sliders & toggles",
                keywords = "button fab icon segmented chip badge callout textfield search dropdown switch checkbox radio slider",
                icon = GalleryIcons.FilterSliders,
                destination = PersonaGalleryDestination.Controls,
            ),
            CatalogEntry(
                title = "App Patterns & Passcode",
                subtitle = "Inline banners, settings, option cards, stepper & PIN",
                keywords = "banner collapsible setting toggle option card swatch dialog stepper pin keypad",
                icon = GalleryIcons.Accounts,
                destination = PersonaGalleryDestination.AppPatterns,
            ),
        ),
    ),
    CatalogSection(
        id = "navigation_overlays",
        title = "Navigation & Overlays",
        entries = persistentListOf(
            CatalogEntry(
                title = "Navigation & Disclosure",
                subtitle = "Tab rows, step indicator, accordions & tooltips",
                keywords = "tab row scrollable step indicator wizard accordion disclosure tooltip",
                icon = GalleryIcons.Goals,
                destination = PersonaGalleryDestination.NavigationAndDisclosure,
            ),
            CatalogEntry(
                title = "Overlays & Async States",
                subtitle = "Dialogs, sheets, snackbars, loaders, skeletons & particles",
                keywords = "dialog popup menu bottom sheet snackbar loader skeleton empty error particle",
                icon = GalleryIcons.Notifications,
                destination = PersonaGalleryDestination.OverlaysAndStates,
            ),
        ),
    ),
    CatalogSection(
        id = "data_viz",
        title = "Data & Visualization",
        entries = persistentListOf(
            CatalogEntry(
                title = "Charts, Calendar & Table",
                subtitle = "Grouped/ranked bars, P5 calendar picker & sortable ledger",
                keywords = "bar chart vertical horizontal calendar date picker range data table ledger sort",
                icon = GalleryIcons.Analytics,
                destination = PersonaGalleryDestination.DataDisplay,
            ),
        ),
    ),
)

/**
 * Filters [sections] by [query] using tokenized case-insensitive matching against each entry's
 * title, subtitle, and component keywords, dropping empty sections cleanly.
 */
internal fun filterCatalogSections(
    sections: List<CatalogSection>,
    query: String,
): ImmutableList<CatalogSection> {
    if (query.isBlank()) return sections.toPersistentList()
    return sections.mapNotNull { section ->
        val matched = section.entries.filter { entry ->
            matchesSearchQuery(
                query,
                section.title,
                entry.title,
                entry.subtitle,
                entry.keywords,
            )
        }
        if (matched.isEmpty()) {
            null
        } else {
            section.copy(entries = matched.toPersistentList())
        }
    }.toPersistentList()
}

/**
 * Searchable, grouped Design System Catalog hub displayed in the Gallery's primary tab.
 */
@Composable
public fun PersonaGalleryCatalogTab(
    innerPadding: PaddingValues,
    onSelectDestination: (PersonaGalleryDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = PersonaTheme.spacing
    val feedback = PersonaTheme.feedback
    val allSections = remember { defaultCatalogSections() }
    val searchState = rememberTextFieldState()
    val query = searchState.text.toString()
    val visibleSections = remember(allSections, query) {
        filterCatalogSections(allSections, query)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(innerPadding)
            .padding(horizontal = spacing.md),
        verticalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        PersonaHeroHeader(
            title = "Catalog",
            heroArt = { StylizedComicBust() },
        )

        PersonaSearchBar(
            state = searchState,
            placeholder = "Filter components (e.g. table, pin, fab)",
            style = PersonaSearchBarStyle.Dark,
        )

        if (visibleSections.isEmpty()) {
            PersonaStateBanner(
                title = "No matching components",
                message = "Try searching for button, chart, calendar, table, dialog, or pin.",
                tone = PersonaStateTone.Empty,
            )
        } else {
            visibleSections.forEach { section ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(spacing.xs),
                ) {
                    PersonaSectionRibbon(
                        title = section.title,
                        style = PersonaSectionRibbonStyle.PaperOnDark,
                    )

                    PersonaMenuDeck {
                        section.entries.forEachIndexed { index, entry ->
                            PersonaMenuTile(
                                title = entry.title,
                                subtitle = entry.subtitle,
                                index = index,
                                onClick = {
                                    feedback.trigger(PersonaFeedbackEvent.Select)
                                    onSelectDestination(entry.destination)
                                },
                                leading = {
                                    PersonaIcon(
                                        imageVector = entry.icon,
                                        contentDescription = null,
                                        modifier = Modifier.size(26.dp),
                                    )
                                },
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(spacing.lg))
    }
}

private data class P5LabEntry(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val destination: PersonaGalleryDestination,
)

private fun p5LabEntries(): ImmutableList<P5LabEntry> = persistentListOf(
    P5LabEntry(
        title = "Battle & HUD Sandbox",
        subtitle = "Command wheel, stepped stats, HP/SP & 1 MORE!",
        icon = GalleryIcons.Gamepad,
        destination = PersonaGalleryDestination.P5Hub,
    ),
    P5LabEntry(
        title = "Wipes & Cut-Ins Lab",
        subtitle = "Diagonal slash, starburst & paper wipes + haptics",
        icon = GalleryIcons.SparkStar,
        destination = PersonaGalleryDestination.MotionLab,
    ),
)

/**
 * Dedicated Persona 5R Signature Lab tab hosting the interactive P5R sandboxes and live
 * quick-trigger callouts.
 */
@Composable
internal fun PersonaGalleryP5LabTab(
    innerPadding: PaddingValues,
    onSelectDestination: (PersonaGalleryDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PersonaTheme.colors
    val spacing = PersonaTheme.spacing
    val feedback = PersonaTheme.feedback
    val entries = remember { p5LabEntries() }

    var showQuickImpact by remember { mutableStateOf(false) }
    var showQuickCutIn by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(innerPadding)
                .padding(horizontal = spacing.md),
            verticalArrangement = Arrangement.spacedBy(spacing.md),
        ) {
            PersonaHeroHeader(
                title = "P5R Lab",
                heroArt = { StylizedCatMascot() },
            )

            PersonaSectionRibbon(
                title = "Interactive Sandboxes",
                style = PersonaSectionRibbonStyle.PaperOnDark,
            )

            PersonaMenuDeck {
                entries.forEachIndexed { index, entry ->
                    PersonaMenuTile(
                        title = entry.title,
                        subtitle = entry.subtitle,
                        index = index,
                        onClick = {
                            feedback.trigger(PersonaFeedbackEvent.Select)
                            onSelectDestination(entry.destination)
                        },
                        leading = {
                            PersonaIcon(
                                imageVector = entry.icon,
                                contentDescription = null,
                                modifier = Modifier.size(26.dp),
                            )
                        },
                    )
                }
            }

            PersonaSectionRibbon(
                title = "Live Quick Triggers",
                style = PersonaSectionRibbonStyle.PaperOnDark,
            )

            PersonaCard(
                modifier = Modifier.fillMaxWidth(),
                tone = PersonaCardTone.Dark,
                cutoutSpec = PersonaCutouts.FallingSubtle,
                shadow = PersonaShadowSpec.Standard,
                contentPadding = PaddingValues(14.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    PersonaText(
                        text = "Preview signature theatrical overlays and haptic impulses in place.",
                        style = PersonaTheme.typography.caption,
                        color = colors.onDarkMuted,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                    ) {
                        PersonaButton(
                            text = "1 MORE!",
                            onClick = {
                                feedback.trigger(PersonaFeedbackEvent.Impact)
                                showQuickImpact = true
                            },
                            variant = PersonaButtonVariant.Primary,
                            modifier = Modifier.weight(1f),
                        )
                        PersonaButton(
                            text = if (showQuickCutIn) "Hide Cut-In" else "Cut-In",
                            onClick = {
                                feedback.trigger(PersonaFeedbackEvent.TabSlash)
                                showQuickCutIn = !showQuickCutIn
                            },
                            variant = PersonaButtonVariant.Secondary,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            PersonaCutInBanner(
                visible = showQuickCutIn,
                headline = "SHOWTIME!",
                caption = "ALL-OUT ATTACK READY",
                onDismiss = { showQuickCutIn = false },
                portrait = { StylizedCatMascot() },
            )

            PersonaSloganBanner(
                slogan = "Take your\nheart.",
                artwork = { StylizedCityscapeSilhouette() },
            )

            Spacer(modifier = Modifier.height(spacing.lg))
        }

        if (showQuickImpact) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                PersonaImpactCallout(
                    visible = true,
                    text = "1 MORE!",
                    subtitle = "WEAKNESS STRUCK",
                    onDismiss = { showQuickImpact = false },
                )
            }
        }
    }
}

@PersonaPreview
@Composable
private fun PersonaGalleryCatalogTabPreview() {
    PersonaTheme(
        colors = PersonaPalettePreset.PhantomCrimson.toColors(),
        reducedMotion = true,
    ) {
        PersonaBackdrop(
            preset = PersonaBackdropPreset.NoirShards,
            watermarkText = "CATALOG",
        ) {
            PersonaGalleryCatalogTab(
                innerPadding = PaddingValues(top = 12.dp, bottom = 12.dp),
                onSelectDestination = {},
            )
        }
    }
}
