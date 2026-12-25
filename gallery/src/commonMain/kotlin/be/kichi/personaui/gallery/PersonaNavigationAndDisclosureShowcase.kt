package be.kichi.personaui.gallery

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import be.kichi.personaui.components.card.PersonaCard
import be.kichi.personaui.components.card.PersonaCardTone
import be.kichi.personaui.components.chrome.PersonaSectionRibbon
import be.kichi.personaui.components.chrome.PersonaSectionRibbonStyle
import be.kichi.personaui.components.chrome.PersonaTopBar
import be.kichi.personaui.components.control.PersonaButton
import be.kichi.personaui.components.control.PersonaButtonVariant
import be.kichi.personaui.components.control.PersonaIconButton
import be.kichi.personaui.components.control.PersonaIconButtonStyle
import be.kichi.personaui.components.list.PersonaAccordion
import be.kichi.personaui.components.list.PersonaAccordionStyle
import be.kichi.personaui.components.list.toggleAccordionIds
import be.kichi.personaui.components.navigation.PersonaScrollableTabRow
import be.kichi.personaui.components.navigation.PersonaStepIndicator
import be.kichi.personaui.components.navigation.PersonaStepItem
import be.kichi.personaui.components.navigation.PersonaTabItem
import be.kichi.personaui.components.navigation.PersonaTabRow
import be.kichi.personaui.components.navigation.PersonaTabRowStyle
import be.kichi.personaui.components.overlay.PersonaTooltipBox
import be.kichi.personaui.components.overlay.PersonaTooltipBubble
import be.kichi.personaui.components.overlay.PersonaTooltipPlacement
import be.kichi.personaui.components.overlay.PersonaTooltipStyle
import be.kichi.personaui.components.scaffold.PersonaScaffold
import be.kichi.personaui.core.color.PersonaPalettePreset
import be.kichi.personaui.core.preview.PersonaPreview
import be.kichi.personaui.core.primitive.PersonaIcon
import be.kichi.personaui.core.primitive.PersonaText
import be.kichi.personaui.core.shape.NotchEdge
import be.kichi.personaui.core.texture.PersonaBackdropPreset
import be.kichi.personaui.core.theme.PersonaTheme
import be.kichi.personaui.gallery.icons.GalleryIcons
import kotlinx.collections.immutable.persistentListOf

/**
 * Interactive Gallery showcase for navigation, step progress, disclosure, and discovery
 * components in `:persona-ui:components`.
 */
@Composable
public fun PersonaNavigationAndDisclosureShowcase(
    modifier: Modifier = Modifier,
    palette: PersonaPalettePreset = PersonaPalettePreset.PhantomCrimson,
    reducedMotion: Boolean = false,
    onBackClick: (() -> Unit)? = null,
) {
    PersonaTheme(
        colors = palette.toColors(),
        reducedMotion = reducedMotion,
    ) {
        val colors = PersonaTheme.colors
        val spacing = PersonaTheme.spacing

        var selectedFixedTab by remember { mutableStateOf("overview") }
        var selectedPaperTab by remember { mutableStateOf("active") }
        var selectedScrollTab by remember { mutableStateOf("all") }
        var activeWizardStep by remember { mutableIntStateOf(1) }
        var allWizardDone by remember { mutableStateOf(false) }
        var expandedAccordions by remember { mutableStateOf(setOf("motion")) }
        var tooltipPinned by remember { mutableStateOf(false) }

        val wizardSteps = remember {
            persistentListOf(
                PersonaStepItem(label = "Plan"),
                PersonaStepItem(label = "Target"),
                PersonaStepItem(label = "Heist"),
                PersonaStepItem(label = "Escape"),
            )
        }

        val fixedTabs = remember {
            persistentListOf(
                PersonaTabItem(
                    id = "overview",
                    label = "Overview",
                    icon = {
                        PersonaIcon(
                            GalleryIcons.Home,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    },
                ),
                PersonaTabItem(
                    id = "alerts",
                    label = "Alerts",
                    badgeText = "4",
                ),
                PersonaTabItem(
                    id = "archive",
                    label = "Archive",
                ),
            )
        }

        val paperTabs = remember {
            persistentListOf(
                PersonaTabItem(id = "active", label = "Active", badgeText = "11"),
                PersonaTabItem(id = "watchlist", label = "Watchlist", badgeText = "5"),
                PersonaTabItem(id = "closed", label = "Closed", enabled = false),
            )
        }

        val scrollableTabs = remember {
            persistentListOf(
                PersonaTabItem(id = "all", label = "All", badgeText = "24"),
                PersonaTabItem(id = "2026", label = "2026", badgeText = "3"),
                PersonaTabItem(id = "2025", label = "2025", badgeText = "6"),
                PersonaTabItem(id = "2024", label = "2024", badgeText = "7"),
                PersonaTabItem(id = "2023", label = "2023", badgeText = "5"),
                PersonaTabItem(id = "2022", label = "2022", badgeText = "3"),
                PersonaTabItem(id = "expired", label = "Expired"),
            )
        }

        PersonaScaffold(
            modifier = modifier,
            backdropPreset = PersonaBackdropPreset.NoirShards,
            backdropWatermark = "TABS",
            statusBarScrim = true,
            topBar = {
                PersonaTopBar(
                    title = "Navigation",
                    navigationIcon = onBackClick?.let { back ->
                        {
                            PersonaIconButton(
                                onClick = back,
                                contentDescription = "Back",
                                style = PersonaIconButtonStyle.DarkPlate,
                            ) {
                                PersonaIcon(GalleryIcons.ArrowBack, contentDescription = null)
                            }
                        }
                    },
                )
            },
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(innerPadding)
                    .padding(horizontal = spacing.lg, vertical = spacing.sm),
                verticalArrangement = Arrangement.spacedBy(spacing.md),
            ) {
                PersonaSectionRibbon(
                    title = "Fixed Tab Row (Dark)",
                    style = PersonaSectionRibbonStyle.PaperOnDark,
                )

                PersonaTabRow(
                    tabs = fixedTabs,
                    selectedId = selectedFixedTab,
                    onSelect = { selectedFixedTab = it.id },
                    style = PersonaTabRowStyle.DarkStrip,
                )

                PersonaSectionRibbon(
                    title = "Fixed Tab Row (Paper)",
                    style = PersonaSectionRibbonStyle.DarkBordered,
                )

                PersonaTabRow(
                    tabs = paperTabs,
                    selectedId = selectedPaperTab,
                    onSelect = { selectedPaperTab = it.id },
                    style = PersonaTabRowStyle.PaperStrip,
                )

                PersonaSectionRibbon(
                    title = "Scrollable Tab Row",
                    style = PersonaSectionRibbonStyle.PaperOnDark,
                )

                PersonaScrollableTabRow(
                    tabs = scrollableTabs,
                    selectedId = selectedScrollTab,
                    onSelect = { selectedScrollTab = it.id },
                    style = PersonaTabRowStyle.DarkStrip,
                )

                PersonaCard(
                    tone = PersonaCardTone.Paper,
                    contentPadding = PaddingValues(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    val activeLabel = scrollableTabs.firstOrNull { it.id == selectedScrollTab }?.label ?: "All"
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        PersonaText(
                            text = "Active Cohort: $activeLabel",
                            style = PersonaTheme.typography.title,
                            color = colors.ink,
                        )
                        PersonaText(
                            text = "Sliding skewed indicator tracks variable-width tabs with zero layout jitter.",
                            style = PersonaTheme.typography.body,
                            color = colors.onPaperMuted,
                        )
                    }
                }

                PersonaSectionRibbon(
                    title = "Step Indicator",
                    style = PersonaSectionRibbonStyle.DarkBordered,
                )

                PersonaStepIndicator(
                    steps = wizardSteps,
                    currentStep = activeWizardStep,
                    allCompleted = allWizardDone,
                    onStepClick = { step ->
                        allWizardDone = false
                        activeWizardStep = step
                    },
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                ) {
                    PersonaButton(
                        text = "Back",
                        onClick = {
                            allWizardDone = false
                            if (activeWizardStep > 0) activeWizardStep--
                        },
                        enabled = allWizardDone || activeWizardStep > 0,
                        variant = PersonaButtonVariant.OutlineDark,
                        modifier = Modifier.weight(1f),
                    )
                    PersonaButton(
                        text = if (activeWizardStep == wizardSteps.lastIndex) "Finish" else "Next Step",
                        onClick = {
                            if (activeWizardStep < wizardSteps.lastIndex) {
                                activeWizardStep++
                            } else {
                                allWizardDone = true
                            }
                        },
                        variant = PersonaButtonVariant.Primary,
                        showTrailingChevron = true,
                        modifier = Modifier.weight(1f),
                    )
                }

                PersonaSectionRibbon(
                    title = "Accordion",
                    style = PersonaSectionRibbonStyle.PaperOnDark,
                )

                PersonaAccordion(
                    title = "MOTION SPEC",
                    subtitle = "Reduced-motion aware",
                    expanded = "motion" in expandedAccordions,
                    onExpandedChange = {
                        expandedAccordions = toggleAccordionIds(expandedAccordions, "motion", exclusive = true)
                    },
                    style = PersonaAccordionStyle.PaperBody,
                ) {
                    PersonaText(
                        text = "Expands smoothly with spring-rotated chevron and snaps instantly when reduced motion is enabled.",
                        style = PersonaTheme.typography.body,
                        color = colors.ink,
                    )
                }

                PersonaAccordion(
                    title = "DARK VARIANT",
                    subtitle = "2 items",
                    expanded = "dark" in expandedAccordions,
                    onExpandedChange = {
                        expandedAccordions = toggleAccordionIds(expandedAccordions, "dark", exclusive = true)
                    },
                    style = PersonaAccordionStyle.DarkBody,
                ) {
                    PersonaText(
                        text = "Obsidian body variant keeps high contrast on bright accent or halftone backdrops.",
                        style = PersonaTheme.typography.body,
                        color = colors.onDark,
                    )
                }

                PersonaSectionRibbon(
                    title = "Tooltips & Popovers",
                    style = PersonaSectionRibbonStyle.DarkBordered,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                ) {
                    PersonaTooltipBubble(
                        title = "HOVER OR HOLD",
                        text = "Flips above or below automatically.",
                        notchEdge = NotchEdge.Bottom,
                        style = PersonaTooltipStyle.Paper,
                        modifier = Modifier.weight(1f),
                    )
                    PersonaTooltipBubble(
                        title = "PRO TIP",
                        text = "Pointer notch tracks anchor edge.",
                        notchEdge = NotchEdge.Top,
                        style = PersonaTooltipStyle.Accent,
                        modifier = Modifier.weight(1f),
                    )
                }

                PersonaTooltipBox(
                    title = "INTERACTIVE TOOLTIP",
                    text = "Works via mouse hover, long-press, or controlled toggle.",
                    placement = PersonaTooltipPlacement.Above,
                    style = PersonaTooltipStyle.Paper,
                    visible = if (tooltipPinned) true else null,
                    onDismissRequest = { tooltipPinned = false },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    PersonaButton(
                        text = if (tooltipPinned) "Hide Tooltip" else "Toggle / Hold for Tooltip",
                        onClick = { tooltipPinned = !tooltipPinned },
                        variant = PersonaButtonVariant.Secondary,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                Spacer(modifier = Modifier.height(spacing.lg))
            }
        }
    }
}

@PersonaPreview
@Composable
private fun PersonaNavigationAndDisclosurePreview() {
    PersonaNavigationAndDisclosureShowcase()
}
