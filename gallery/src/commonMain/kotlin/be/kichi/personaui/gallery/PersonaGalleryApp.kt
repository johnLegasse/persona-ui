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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.zIndex
import be.kichi.personaui.charts.card.PersonaBudgetRow
import be.kichi.personaui.charts.card.PersonaHeroMetricCard
import be.kichi.personaui.charts.gauge.PersonaProgressBarWithSummary
import be.kichi.personaui.charts.line.PersonaLineChart
import be.kichi.personaui.charts.line.PersonaLinePoint
import be.kichi.personaui.charts.pie.PersonaChartLegend
import be.kichi.personaui.charts.pie.PersonaPieChart
import be.kichi.personaui.charts.pie.PersonaPieSlice
import be.kichi.personaui.components.badge.PersonaDeltaBadge
import be.kichi.personaui.components.badge.PersonaDeltaDirection
import be.kichi.personaui.components.badge.PersonaDeltaTone
import be.kichi.personaui.components.badge.PersonaIconBadge
import be.kichi.personaui.components.badge.PersonaIconBadgeShape
import be.kichi.personaui.components.badge.PersonaStatusTag
import be.kichi.personaui.components.badge.PersonaStatusTone
import be.kichi.personaui.components.badge.PersonaWarningTriangle
import be.kichi.personaui.components.callout.PersonaDialogueCallout
import be.kichi.personaui.components.card.PersonaAccentHeroCard
import be.kichi.personaui.components.card.PersonaCard
import be.kichi.personaui.components.card.PersonaPaletteSwatchStrip
import be.kichi.personaui.components.card.PersonaSelectableOptionCard
import be.kichi.personaui.components.card.PersonaSloganBanner
import be.kichi.personaui.components.card.PersonaSplitStatRow
import be.kichi.personaui.components.card.PersonaStatTile
import be.kichi.personaui.components.chrome.PersonaHeroHeader
import be.kichi.personaui.components.chrome.PersonaSectionRibbon
import be.kichi.personaui.components.chrome.PersonaSectionRibbonStyle
import be.kichi.personaui.components.chrome.PersonaTopBar
import be.kichi.personaui.components.control.PersonaButton
import be.kichi.personaui.components.control.PersonaButtonVariant
import be.kichi.personaui.components.control.PersonaChip
import be.kichi.personaui.components.control.PersonaIconButton
import be.kichi.personaui.components.control.PersonaIconButtonStyle
import be.kichi.personaui.components.control.PersonaSegmentOption
import be.kichi.personaui.components.control.PersonaSegmentedControl
import be.kichi.personaui.components.input.PersonaSlider
import be.kichi.personaui.components.layout.PersonaSlantedColumn
import be.kichi.personaui.components.list.PersonaListPanel
import be.kichi.personaui.components.list.PersonaListRow
import be.kichi.personaui.components.list.PersonaMenuDeck
import be.kichi.personaui.components.list.PersonaMenuTile
import be.kichi.personaui.components.list.PersonaSlantedDivider
import be.kichi.personaui.components.list.PersonaToggleRow
import be.kichi.personaui.components.motion.PersonaTransitionHost
import be.kichi.personaui.components.motion.PersonaWipeStyle
import be.kichi.personaui.components.navigation.PersonaBottomBar
import be.kichi.personaui.components.navigation.PersonaNavItem
import be.kichi.personaui.components.navigation.PersonaNavigationRail
import be.kichi.personaui.components.navigation.PersonaTabItem
import be.kichi.personaui.components.navigation.PersonaTabRow
import be.kichi.personaui.components.navigation.PersonaTabRowStyle
import be.kichi.personaui.components.overlay.PersonaBottomSheet
import be.kichi.personaui.components.overlay.PersonaImpactCallout
import be.kichi.personaui.components.overlay.PersonaPopupMenu
import be.kichi.personaui.components.overlay.PersonaPopupMenuItem
import be.kichi.personaui.components.overlay.PersonaSnackbarHost
import be.kichi.personaui.components.overlay.PersonaSnackbarTone
import be.kichi.personaui.components.overlay.rememberPersonaSnackbarHostState
import be.kichi.personaui.components.scaffold.PersonaScaffold
import be.kichi.personaui.core.color.PersonaPalettePreset
import be.kichi.personaui.core.color.animatePersonaColorsAsState
import be.kichi.personaui.core.feedback.PersonaFeedbackEvent
import be.kichi.personaui.core.preview.PersonaDevicePreviews
import be.kichi.personaui.core.preview.PersonaPreview
import be.kichi.personaui.core.primitive.PersonaIcon
import be.kichi.personaui.core.primitive.PersonaText
import be.kichi.personaui.core.shape.PersonaCutouts
import be.kichi.personaui.core.texture.PersonaBackdropPreset
import be.kichi.personaui.core.theme.PersonaTheme
import be.kichi.personaui.core.theme.rememberSystemReducedMotion
import be.kichi.personaui.gallery.icons.GalleryIcons
import be.kichi.personaui.gallery.icons.StylizedCatMascot
import be.kichi.personaui.gallery.icons.StylizedCityscapeSilhouette
import be.kichi.personaui.gallery.icons.StylizedComicBust
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/** Primary top-level tabs of the reorganized Persona UI Gallery application. */
@Immutable
public enum class PersonaGalleryTab(public val id: String, public val label: String) {
    Catalog("catalog", "Catalog"),
    Demos("demos", "Demos"),
    P5R("p5r", "P5R"),
    Theme("theme", "Theme"),
}

/** Interactive reference app screens housed inside the [PersonaGalleryTab.Demos] tab. */
@Immutable
public enum class PersonaGalleryDemo(public val id: String, public val label: String) {
    Finances("finances", "Finances"),
    Spending("spending", "Spending"),
    Budget("budget", "Budget"),
    More("more", "More"),
}

/** Destinations reachable inside the interactive [PersonaGalleryApp]. */
@Immutable
public sealed interface PersonaGalleryDestination {
    public data class Tab(public val tab: PersonaGalleryTab) : PersonaGalleryDestination
    public data class CorePrimitives(public val initialSection: String = "core") : PersonaGalleryDestination
    public data object Controls : PersonaGalleryDestination
    public data object AppPatterns : PersonaGalleryDestination
    public data object NavigationAndDisclosure : PersonaGalleryDestination
    public data object OverlaysAndStates : PersonaGalleryDestination
    public data object DataDisplay : PersonaGalleryDestination
    public data object P5Hub : PersonaGalleryDestination
    public data object MotionLab : PersonaGalleryDestination
}

/**
 * State holder for the interactive [PersonaGalleryApp], managing active tab/sub-screen navigation,
 * active reference demo screen, animated multi-palette theme selection, screen wipe style,
 * reduced-motion override, and live interactive budget cap.
 */
@Stable
public class PersonaGalleryAppState(
    initialTab: PersonaGalleryTab = PersonaGalleryTab.Catalog,
    initialDemo: PersonaGalleryDemo = PersonaGalleryDemo.Finances,
    initialPalette: PersonaPalettePreset = PersonaPalettePreset.PhantomCrimson,
    initialReducedMotion: Boolean = false,
) {
    public var currentDestination: PersonaGalleryDestination by mutableStateOf(PersonaGalleryDestination.Tab(initialTab))
        private set

    public var selectedTab: PersonaGalleryTab by mutableStateOf(initialTab)
        private set

    public var selectedDemo: PersonaGalleryDemo by mutableStateOf(initialDemo)
        private set

    public var palette: PersonaPalettePreset by mutableStateOf(initialPalette)

    public var wipeStyle: PersonaWipeStyle by mutableStateOf(PersonaWipeStyle.DiagonalSlashWipe)

    public var reducedMotion: Boolean by mutableStateOf(initialReducedMotion)

    public var monthlyBudget: Int by mutableIntStateOf(3000)

    public val canNavigateBack: Boolean
        get() = currentDestination !is PersonaGalleryDestination.Tab || selectedTab != PersonaGalleryTab.Catalog

    public fun selectTab(tab: PersonaGalleryTab) {
        selectedTab = tab
        currentDestination = PersonaGalleryDestination.Tab(tab)
    }

    public fun selectDemo(demo: PersonaGalleryDemo) {
        selectedDemo = demo
    }

    public fun openSubScreen(destination: PersonaGalleryDestination) {
        currentDestination = destination
    }

    /** Handles back navigation; returns `true` if consumed internally. */
    public fun navigateBack(): Boolean = when (currentDestination) {
        is PersonaGalleryDestination.Tab -> {
            if (selectedTab != PersonaGalleryTab.Catalog) {
                selectTab(PersonaGalleryTab.Catalog)
                true
            } else {
                false
            }
        }

        else -> {
            currentDestination = PersonaGalleryDestination.Tab(selectedTab)
            true
        }
    }
}

/** Creates and remembers a [PersonaGalleryAppState] initialized with system reduced motion. */
@Composable
public fun rememberPersonaGalleryAppState(
    initialTab: PersonaGalleryTab = PersonaGalleryTab.Catalog,
    initialPalette: PersonaPalettePreset = PersonaPalettePreset.PhantomCrimson,
): PersonaGalleryAppState {
    val systemReducedMotion = rememberSystemReducedMotion()
    return remember(initialTab, initialPalette) {
        PersonaGalleryAppState(
            initialTab = initialTab,
            initialPalette = initialPalette,
            initialReducedMotion = systemReducedMotion,
        )
    }
}

private val GalleryBalanceSparkline = persistentListOf(12f, 28f, 22f, 44f, 34f, 52f, 48f, 68f)

private val GalleryRangeOptions = persistentListOf(
    PersonaSegmentOption("1m", "1M"),
    PersonaSegmentOption("3m", "3M"),
    PersonaSegmentOption("6m", "6M"),
    PersonaSegmentOption("1y", "1Y"),
)

private val GallerySeries1M = persistentListOf(
    PersonaLinePoint(104f, axisLabel = "Apr 1", tooltipLabel = "$104.00"),
    PersonaLinePoint(68f, tooltipLabel = "$68.50"),
    PersonaLinePoint(148f, tooltipLabel = "$148.00"),
    PersonaLinePoint(108f, axisLabel = "Apr 8", tooltipLabel = "$108.40"),
    PersonaLinePoint(202f, tooltipLabel = "$202.10"),
    PersonaLinePoint(155f, tooltipLabel = "$155.00"),
    PersonaLinePoint(198f, tooltipLabel = "$198.60"),
    PersonaLinePoint(254f, axisLabel = "Apr 15", tooltipLabel = "$142.30"),
    PersonaLinePoint(162f, tooltipLabel = "$162.80"),
    PersonaLinePoint(212f, tooltipLabel = "$212.00"),
    PersonaLinePoint(164f, tooltipLabel = "$164.20"),
    PersonaLinePoint(214f, axisLabel = "Apr 22", tooltipLabel = "$214.50"),
)

private val GallerySeries3M = persistentListOf(
    PersonaLinePoint(140f, axisLabel = "Feb", tooltipLabel = "$140.00"),
    PersonaLinePoint(188f, tooltipLabel = "$188.20"),
    PersonaLinePoint(132f, axisLabel = "Mar", tooltipLabel = "$132.40"),
    PersonaLinePoint(260f, tooltipLabel = "$260.00"),
    PersonaLinePoint(195f, axisLabel = "Apr", tooltipLabel = "$195.80"),
    PersonaLinePoint(230f, tooltipLabel = "$230.10"),
)

private val GallerySeries6M = persistentListOf(
    PersonaLinePoint(120f, axisLabel = "Nov", tooltipLabel = "$120.00"),
    PersonaLinePoint(210f, tooltipLabel = "$210.40"),
    PersonaLinePoint(278f, axisLabel = "Jan", tooltipLabel = "$278.90"),
    PersonaLinePoint(175f, tooltipLabel = "$175.00"),
    PersonaLinePoint(242f, axisLabel = "Mar", tooltipLabel = "$242.30"),
    PersonaLinePoint(196f, tooltipLabel = "$196.20"),
)

private val GallerySeries1Y = persistentListOf(
    PersonaLinePoint(95f, axisLabel = "Q2", tooltipLabel = "$95.00"),
    PersonaLinePoint(168f, tooltipLabel = "$168.00"),
    PersonaLinePoint(190f, axisLabel = "Q3", tooltipLabel = "$190.40"),
    PersonaLinePoint(268f, tooltipLabel = "$268.10"),
    PersonaLinePoint(185f, axisLabel = "Q1", tooltipLabel = "$185.70"),
    PersonaLinePoint(245f, axisLabel = "Now", tooltipLabel = "$245.20"),
)

private val GalleryCategorySlices = persistentListOf(
    PersonaPieSlice(id = "food", label = "Food & Dining", value = 34f),
    PersonaPieSlice(id = "transport", label = "Transport", value = 28f),
    PersonaPieSlice(id = "shopping", label = "Shopping", value = 21f),
    PersonaPieSlice(id = "others", label = "Others", value = 17f),
)

private data class ReferenceMoreTile(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
)

private fun referenceMoreTiles(): ImmutableList<ReferenceMoreTile> = persistentListOf(
    ReferenceMoreTile("Accounts", "Manage your accounts", GalleryIcons.Accounts),
    ReferenceMoreTile("Goals", "Set savings goals", GalleryIcons.Goals),
    ReferenceMoreTile("Reports", "View detailed reports", GalleryIcons.Reports),
    ReferenceMoreTile("Notifications", "Manage alerts", GalleryIcons.Notifications),
    ReferenceMoreTile("Settings", "App preferences", GalleryIcons.Settings),
)

private val DemoTabItems: ImmutableList<PersonaTabItem> = persistentListOf(
    PersonaTabItem(PersonaGalleryDemo.Finances.id, PersonaGalleryDemo.Finances.label),
    PersonaTabItem(PersonaGalleryDemo.Spending.id, PersonaGalleryDemo.Spending.label),
    PersonaTabItem(PersonaGalleryDemo.Budget.id, PersonaGalleryDemo.Budget.label),
    PersonaTabItem(PersonaGalleryDemo.More.id, PersonaGalleryDemo.More.label),
)

private fun appNavItems(): ImmutableList<PersonaNavItem> = persistentListOf(
    PersonaNavItem(PersonaGalleryTab.Catalog.id, PersonaGalleryTab.Catalog.label) {
        PersonaIcon(GalleryIcons.CatalogGrid, contentDescription = null, modifier = Modifier.size(22.dp))
    },
    PersonaNavItem(PersonaGalleryTab.Demos.id, PersonaGalleryTab.Demos.label) {
        PersonaIcon(GalleryIcons.Home, contentDescription = null, modifier = Modifier.size(22.dp))
    },
    PersonaNavItem(PersonaGalleryTab.P5R.id, PersonaGalleryTab.P5R.label) {
        PersonaIcon(GalleryIcons.SparkStar, contentDescription = null, modifier = Modifier.size(22.dp))
    },
    PersonaNavItem(PersonaGalleryTab.Theme.id, PersonaGalleryTab.Theme.label) {
        PersonaIcon(GalleryIcons.Settings, contentDescription = null, modifier = Modifier.size(22.dp))
    },
)

@Composable
internal fun isExpandedViewport(breakpoint: Dp = 720.dp): Boolean {
    val windowInfo = LocalWindowInfo.current
    val density = LocalDensity.current
    val dpWidth = windowInfo.containerDpSize.width
    val width = if (dpWidth.isSpecified && dpWidth > 0.dp) {
        dpWidth
    } else {
        with(density) { windowInfo.containerSize.width.toDp() }
    }
    return width >= breakpoint
}

/**
 * Full interactive Persona UI Gallery application structured into 4 clear tabs:
 * - **Catalog**: Searchable, grouped Design System Catalog (*Foundations*, *Actions & Inputs*,
 *   *Navigation & Overlays*, *Data & Visualization*).
 * - **Demos**: Interactive 4-screen Persona reference finance app (*Finances*, *Spending*,
 *   *Budget*, *More*).
 * - **P5R**: Dedicated Persona 5R Signature Lab (*Battle & HUD Sandbox*, *Wipes & Cut-Ins*,
 *   and live quick triggers).
 * - **Theme**: Live multi-palette (`PhantomCrimson`, `VelvetBlue`, `MidnightYellow`), screen wipe
 *   style, and reduced-motion controls.
 */
@Composable
public fun PersonaGalleryApp(
    modifier: Modifier = Modifier,
    state: PersonaGalleryAppState = rememberPersonaGalleryAppState(),
) {
    val targetColors = state.palette.toColors()
    val effectiveColors = if (state.reducedMotion) {
        targetColors
    } else {
        animatePersonaColorsAsState(targetColors = targetColors).value
    }

    PersonaTheme(
        colors = effectiveColors,
        reducedMotion = state.reducedMotion,
    ) {
        val feedback = PersonaTheme.feedback
        val rootTransitionKey: PersonaGalleryDestination = when (val dest = state.currentDestination) {
            is PersonaGalleryDestination.Tab -> PersonaGalleryDestination.Tab(PersonaGalleryTab.Catalog)
            else -> dest
        }

        PersonaTransitionHost(
            targetState = rootTransitionKey,
            wipeStyle = state.wipeStyle,
            modifier = modifier.fillMaxSize(),
        ) { activeRoot ->
            when (activeRoot) {
                is PersonaGalleryDestination.Tab -> MainTabShell(
                    state = state,
                    activeTab = state.selectedTab,
                )

                is PersonaGalleryDestination.CorePrimitives -> CorePrimitivesScreen(
                    palette = state.palette,
                    reducedMotion = state.reducedMotion,
                    initialSection = activeRoot.initialSection,
                    onBackClick = {
                        feedback.trigger(PersonaFeedbackEvent.Cancel)
                        state.navigateBack()
                    },
                )

                PersonaGalleryDestination.Controls -> PersonaControlsShowcase(
                    palette = state.palette,
                    onBackClick = {
                        feedback.trigger(PersonaFeedbackEvent.Cancel)
                        state.navigateBack()
                    },
                )

                PersonaGalleryDestination.AppPatterns -> PersonaAppPatternsShowcase(
                    palette = state.palette,
                    reducedMotion = state.reducedMotion,
                    onBackClick = {
                        feedback.trigger(PersonaFeedbackEvent.Cancel)
                        state.navigateBack()
                    },
                )

                PersonaGalleryDestination.NavigationAndDisclosure -> PersonaNavigationAndDisclosureShowcase(
                    palette = state.palette,
                    reducedMotion = state.reducedMotion,
                    onBackClick = {
                        feedback.trigger(PersonaFeedbackEvent.Cancel)
                        state.navigateBack()
                    },
                )

                PersonaGalleryDestination.OverlaysAndStates -> PersonaOverlaysAndStatesShowcase(
                    palette = state.palette,
                    reducedMotionOverride = state.reducedMotion,
                    onReducedMotionChange = { state.reducedMotion = it },
                    onBackClick = {
                        feedback.trigger(PersonaFeedbackEvent.Cancel)
                        state.navigateBack()
                    },
                )

                PersonaGalleryDestination.DataDisplay -> PersonaDataDisplayShowcase(
                    palette = state.palette,
                    reducedMotion = state.reducedMotion,
                    onBackClick = {
                        feedback.trigger(PersonaFeedbackEvent.Cancel)
                        state.navigateBack()
                    },
                )

                PersonaGalleryDestination.P5Hub -> PersonaP5InteractiveHubScreen(
                    palette = state.palette,
                    onSelectPalette = { state.palette = it },
                    onBackClick = { state.navigateBack() },
                )

                PersonaGalleryDestination.MotionLab -> PersonaP5MotionShowcase(
                    palette = state.palette,
                    reducedMotion = state.reducedMotion,
                    onBackClick = { state.navigateBack() },
                )
            }
        }
    }
}

@Composable
private fun MainTabShell(
    state: PersonaGalleryAppState,
    activeTab: PersonaGalleryTab,
    modifier: Modifier = Modifier,
) {
    val navItems = remember { appNavItems() }
    val snackbarHostState = rememberPersonaSnackbarHostState()
    val feedback = PersonaTheme.feedback
    val scope = rememberCoroutineScope()
    var showBudgetSheet by remember { mutableStateOf(false) }
    var showPaletteMenu by remember { mutableStateOf(false) }
    var showBudgetGoalImpact by remember { mutableStateOf(false) }

    val backdropPreset = when (activeTab) {
        PersonaGalleryTab.Catalog -> PersonaBackdropPreset.NoirShards

        PersonaGalleryTab.Demos -> when (state.selectedDemo) {
            PersonaGalleryDemo.Finances -> PersonaBackdropPreset.CrimsonBurst
            PersonaGalleryDemo.Spending -> PersonaBackdropPreset.NoirShards
            PersonaGalleryDemo.Budget -> PersonaBackdropPreset.SlashDiagonal
            PersonaGalleryDemo.More -> PersonaBackdropPreset.HighlightBurst
        }

        PersonaGalleryTab.P5R -> PersonaBackdropPreset.StarSpiral

        PersonaGalleryTab.Theme -> PersonaBackdropPreset.CrimsonBurst
    }

    val backdropWatermark = when (activeTab) {
        PersonaGalleryTab.Catalog -> "CATALOG"
        PersonaGalleryTab.Demos -> null
        PersonaGalleryTab.P5R -> "SHOWTIME"
        PersonaGalleryTab.Theme -> "THEME"
    }

    val notify: (String, PersonaSnackbarTone) -> Unit = { message, tone ->
        scope.launch {
            snackbarHostState.showSnackbar(message = message, tone = tone)
        }
    }

    val useRail = isExpandedViewport()

    Box(modifier = modifier.fillMaxSize()) {
        PersonaScaffold(
            backdropPreset = backdropPreset,
            backdropWatermark = backdropWatermark,
            statusBarScrim = true,
            topBar = when (activeTab) {
                PersonaGalleryTab.Demos -> {
                    {
                        PersonaTopBar(
                            title = state.selectedDemo.label,
                            actions = {
                                PaletteQuickMenuAction(
                                    expanded = showPaletteMenu,
                                    selectedPalette = state.palette,
                                    onExpand = { showPaletteMenu = true },
                                    onDismiss = { showPaletteMenu = false },
                                    onSelectPalette = { preset ->
                                        state.palette = preset
                                        showPaletteMenu = false
                                        notify("Switched palette to ${preset.displayName()}", PersonaSnackbarTone.Info)
                                    },
                                )
                            },
                        )
                    }
                }

                PersonaGalleryTab.Theme -> {
                    {
                        PersonaTopBar(title = "Theme Lab")
                    }
                }

                else -> null
            },
            bottomBar = if (!useRail) {
                {
                    PersonaBottomBar(
                        items = navItems,
                        selectedId = activeTab.id,
                        onSelect = { item ->
                            PersonaGalleryTab.entries.firstOrNull { it.id == item.id }?.let(state::selectTab)
                        },
                    )
                }
            } else {
                null
            },
            navigationRail = if (useRail) {
                {
                    PersonaNavigationRail(
                        items = navItems,
                        selectedId = activeTab.id,
                        onSelect = { item ->
                            PersonaGalleryTab.entries.firstOrNull { it.id == item.id }?.let(state::selectTab)
                        },
                    )
                }
            } else {
                null
            },
            snackbarHost = { PersonaSnackbarHost(hostState = snackbarHostState) },
        ) { innerPadding ->
            PersonaTransitionHost(
                targetState = activeTab,
                wipeStyle = state.wipeStyle,
                modifier = Modifier.fillMaxSize(),
            ) { renderedTab ->
                when (renderedTab) {
                    PersonaGalleryTab.Catalog -> PersonaGalleryCatalogTab(
                        innerPadding = innerPadding,
                        onSelectDestination = state::openSubScreen,
                    )

                    PersonaGalleryTab.Demos -> InteractiveDemosTab(
                        innerPadding = innerPadding,
                        selectedDemo = state.selectedDemo,
                        monthlyBudget = state.monthlyBudget,
                        onSelectDemo = { demo ->
                            feedback.trigger(PersonaFeedbackEvent.Select)
                            state.selectDemo(demo)
                        },
                        onTransactionClick = { title, amount ->
                            feedback.trigger(PersonaFeedbackEvent.Select)
                            notify("$title • $amount logged", PersonaSnackbarTone.Info)
                        },
                        onAdjustBudgetClick = {
                            feedback.trigger(PersonaFeedbackEvent.Select)
                            showBudgetSheet = true
                        },
                        onCategoryClick = { category ->
                            feedback.trigger(PersonaFeedbackEvent.Select)
                            notify("$category category selected", PersonaSnackbarTone.Info)
                        },
                        onMoreTileClick = { title ->
                            feedback.trigger(PersonaFeedbackEvent.Select)
                            notify("$title — reference demo tile", PersonaSnackbarTone.Info)
                        },
                    )

                    PersonaGalleryTab.P5R -> PersonaGalleryP5LabTab(
                        innerPadding = innerPadding,
                        onSelectDestination = state::openSubScreen,
                    )

                    PersonaGalleryTab.Theme -> InlineThemeLabTab(
                        innerPadding = innerPadding,
                        state = state,
                    )
                }
            }
        }

        if (showBudgetSheet) {
            AdjustBudgetBottomSheet(
                currentBudget = state.monthlyBudget,
                onDismiss = {
                    feedback.trigger(PersonaFeedbackEvent.Cancel)
                    showBudgetSheet = false
                },
                onApply = { updatedBudget ->
                    val wasOverBudget = state.monthlyBudget < 3121
                    state.monthlyBudget = updatedBudget
                    showBudgetSheet = false
                    feedback.trigger(PersonaFeedbackEvent.Confirm)
                    if (wasOverBudget && updatedBudget >= 3121) {
                        showBudgetGoalImpact = true
                    } else {
                        notify(
                            "Monthly budget updated to ${formatUsdWhole(updatedBudget)}",
                            PersonaSnackbarTone.Positive,
                        )
                    }
                },
            )
        }

        if (showBudgetGoalImpact) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                PersonaImpactCallout(
                    visible = true,
                    text = "GOAL MET",
                    subtitle = "Under Monthly Budget",
                    onDismiss = { showBudgetGoalImpact = false },
                )
            }
        }
    }
}

@Composable
private fun InteractiveDemosTab(
    innerPadding: PaddingValues,
    selectedDemo: PersonaGalleryDemo,
    monthlyBudget: Int,
    onSelectDemo: (PersonaGalleryDemo) -> Unit,
    onTransactionClick: (String, String) -> Unit,
    onAdjustBudgetClick: () -> Unit,
    onCategoryClick: (String) -> Unit,
    onMoreTileClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(innerPadding),
    ) {
        PersonaTabRow(
            tabs = DemoTabItems,
            selectedId = selectedDemo.id,
            onSelect = { tab ->
                PersonaGalleryDemo.entries.firstOrNull { it.id == tab.id }?.let(onSelectDemo)
            },
            style = PersonaTabRowStyle.DarkStrip,
            modifier = Modifier.padding(bottom = PersonaTheme.spacing.xs),
        )

        when (selectedDemo) {
            PersonaGalleryDemo.Finances -> InteractiveFinancesContent(
                onTransactionClick = onTransactionClick,
                modifier = Modifier.weight(1f),
            )

            PersonaGalleryDemo.Spending -> InteractiveSpendingContent(
                modifier = Modifier.weight(1f),
            )

            PersonaGalleryDemo.Budget -> InteractiveBudgetContent(
                monthlyBudget = monthlyBudget,
                onAdjustBudgetClick = onAdjustBudgetClick,
                onCategoryClick = onCategoryClick,
                modifier = Modifier.weight(1f),
            )

            PersonaGalleryDemo.More -> ReferenceMoreContent(
                onTileClick = onMoreTileClick,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun PaletteQuickMenuAction(
    expanded: Boolean,
    selectedPalette: PersonaPalettePreset,
    onExpand: () -> Unit,
    onDismiss: () -> Unit,
    onSelectPalette: (PersonaPalettePreset) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier) {
        PersonaIconButton(
            onClick = onExpand,
            contentDescription = "Switch palette",
            style = PersonaIconButtonStyle.DarkPlate,
        ) {
            PersonaIcon(GalleryIcons.FilterSliders, contentDescription = null)
        }
        PersonaPopupMenu(
            expanded = expanded,
            onDismissRequest = onDismiss,
        ) {
            PersonaPalettePreset.entries.forEach { preset ->
                PersonaPopupMenuItem(
                    text = preset.displayName(),
                    selected = selectedPalette == preset,
                    onClick = { onSelectPalette(preset) },
                )
            }
        }
    }
}

@Composable
private fun InteractiveFinancesContent(
    onTransactionClick: (String, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PersonaTheme.colors
    val spacing = PersonaTheme.spacing

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.md),
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        PersonaHeroHeader(
            title = "My Finances",
            heroArt = { StylizedComicBust() },
        )

        PersonaHeroMetricCard(
            label = "Total Balance",
            value = "$4,320.50",
            sparklineValues = GalleryBalanceSparkline,
            sparklineColor = colors.positive,
            delta = {
                PersonaDeltaBadge(
                    text = "+12.5%",
                    direction = PersonaDeltaDirection.Up,
                    tone = PersonaDeltaTone.Positive,
                )
            },
        )

        PersonaSectionRibbon(title = "This Month")

        PersonaSplitStatRow {
            PersonaStatTile(
                label = "Income",
                value = "$3,850.00",
                cutoutSpec = PersonaCutouts.RisingSubtle,
                modifier = Modifier.weight(1f),
                delta = {
                    PersonaDeltaBadge(
                        text = "+12.6%",
                        direction = PersonaDeltaDirection.Up,
                        tone = PersonaDeltaTone.Positive,
                    )
                },
            )
            PersonaStatTile(
                label = "Expenses",
                value = "$3,120.20",
                cutoutSpec = PersonaCutouts.FallingSubtle,
                modifier = Modifier.weight(1f),
                delta = {
                    PersonaDeltaBadge(
                        text = "+6.1%",
                        direction = PersonaDeltaDirection.Up,
                        tone = PersonaDeltaTone.Danger,
                    )
                },
            )
        }

        PersonaSectionRibbon(
            title = "Recent Activity",
            style = PersonaSectionRibbonStyle.DarkBordered,
        )

        PersonaListPanel {
            PersonaListRow(
                title = "Groceries",
                trailingValue = "$72.30",
                trailingCaption = "Today",
                onClick = { onTransactionClick("Groceries", "$72.30") },
                leading = {
                    PersonaIconBadge(
                        containerColor = colors.chartSeries[2],
                        contentColor = colors.ink,
                        shape = PersonaIconBadgeShape.Circular,
                    ) {
                        PersonaIcon(GalleryIcons.ShoppingCart, null, Modifier.size(20.dp))
                    }
                },
            )
            PersonaSlantedDivider()
            PersonaListRow(
                title = "Transit Pass",
                trailingValue = "$64.00",
                trailingCaption = "Yesterday",
                onClick = { onTransactionClick("Transit Pass", "$64.00") },
                leading = {
                    PersonaIconBadge(
                        containerColor = colors.chartSeries[1],
                        contentColor = colors.onDark,
                        shape = PersonaIconBadgeShape.Circular,
                    ) {
                        PersonaIcon(GalleryIcons.TransitTrain, null, Modifier.size(20.dp))
                    }
                },
            )
            PersonaSlantedDivider()
            PersonaListRow(
                title = "Dinner Out",
                trailingValue = "$48.20",
                trailingCaption = "Mon, Apr 21",
                onClick = { onTransactionClick("Dinner Out", "$48.20") },
                leading = {
                    PersonaIconBadge(
                        containerColor = colors.chartSeries[0],
                        contentColor = colors.onAccentPrimary,
                        shape = PersonaIconBadgeShape.Circular,
                    ) {
                        PersonaIcon(GalleryIcons.DiningUtensils, null, Modifier.size(20.dp))
                    }
                },
            )
        }

        Spacer(modifier = Modifier.height(spacing.md))
    }
}

@Composable
private fun InteractiveSpendingContent(
    modifier: Modifier = Modifier,
) {
    val spacing = PersonaTheme.spacing
    var selectedRange by remember { mutableStateOf("1m") }
    val activeSeries = when (selectedRange) {
        "1m" -> GallerySeries1M
        "3m" -> GallerySeries3M
        "6m" -> GallerySeries6M
        else -> GallerySeries1Y
    }
    var selectedPointIndex by remember(selectedRange) {
        mutableIntStateOf(if (selectedRange == "1m") 7 else 3)
    }
    var selectedCategoryId by remember { mutableStateOf<String?>(null) }

    val calloutText = when (selectedCategoryId) {
        "food" -> "Food & Dining is 34% of your spend — $1,050 this month!"
        "transport" -> "Transport accounts for 28% — steady commuting trend."
        "shopping" -> "Shopping is 21% — still $120 below your cap!"
        "others" -> "Other categories sit comfortably at 17%."
        else -> "You spent 34% more on dining this month!"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.md, vertical = spacing.xs),
        verticalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        PersonaSegmentedControl(
            options = GalleryRangeOptions,
            selectedId = selectedRange,
            onSelect = { selectedRange = it.id },
        )

        PersonaLineChart(
            points = activeSeries,
            selectedIndex = selectedPointIndex,
            onSelectPoint = { selectedPointIndex = it },
            minY = 0f,
            maxY = 300f,
            yTickCount = 4,
        )

        Box(modifier = Modifier.fillMaxWidth()) {
            PersonaCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 14.dp),
                cutoutSpec = PersonaCutouts.RisingBold,
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 18.dp, bottom = 14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PersonaPieChart(
                        slices = GalleryCategorySlices,
                        selectedSliceId = selectedCategoryId,
                        onSelectSlice = { slice ->
                            selectedCategoryId = if (selectedCategoryId == slice.id) null else slice.id
                        },
                        diameter = 128.dp,
                    )
                    Spacer(modifier = Modifier.width(spacing.sm))
                    PersonaChartLegend(
                        slices = GalleryCategorySlices,
                        selectedSliceId = selectedCategoryId,
                        onSelectSlice = { slice ->
                            selectedCategoryId = if (selectedCategoryId == slice.id) null else slice.id
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            PersonaSectionRibbon(
                title = "Top Categories",
                modifier = Modifier
                    .zIndex(1f)
                    .offset(x = 6.dp, y = (-2).dp),
            )
        }

        PersonaDialogueCallout(
            text = calloutText,
            mascot = { StylizedCatMascot() },
        )

        Spacer(modifier = Modifier.height(spacing.lg))
    }
}

@Composable
private fun InteractiveBudgetContent(
    monthlyBudget: Int,
    onAdjustBudgetClick: () -> Unit,
    onCategoryClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PersonaTheme.colors
    val spacing = PersonaTheme.spacing
    val spent = 3120.20f
    val ratio = spent / monthlyBudget.coerceAtLeast(1).toFloat()
    val pct = (ratio * 100f).roundToInt()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.md, vertical = spacing.xs),
        verticalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        PersonaAccentHeroCard(
            label = "Monthly Budget",
            value = formatUsdWhole(monthlyBudget),
            trailingAction = {
                PersonaIconButton(
                    onClick = onAdjustBudgetClick,
                    contentDescription = "Edit budget",
                ) {
                    PersonaIcon(GalleryIcons.EditPencil, contentDescription = null)
                }
            },
        )

        PersonaProgressBarWithSummary(
            progress = ratio,
            leadingSummary = "$3,120.20 spent",
            trailingSummary = "$pct%",
        )

        PersonaSectionRibbon(title = "Categories")

        PersonaSlantedColumn(gutter = spacing.gutter) {
            val c0 = PersonaCutouts.alternating(0)
            PersonaBudgetRow(
                title = "Food & Dining",
                ratioText = "$1,050 / $1,000",
                progress = 1.05f,
                barColor = colors.chartSeries[0],
                cutoutSpec = c0,
                modifier = Modifier.slantedItemCutout(c0),
                leading = {
                    PersonaIconBadge(
                        containerColor = colors.chartSeries[0],
                        contentColor = colors.onAccentPrimary,
                        shape = PersonaIconBadgeShape.SkewedSticker,
                    ) {
                        PersonaIcon(GalleryIcons.DiningUtensils, null, Modifier.size(20.dp))
                    }
                },
                trailing = {
                    PersonaWarningTriangle(contentDescription = "Over budget")
                },
                onClick = { onCategoryClick("Food & Dining") },
            )

            val c1 = PersonaCutouts.alternating(1)
            PersonaBudgetRow(
                title = "Transport",
                ratioText = "$420 / $500",
                progress = 0.84f,
                barColor = colors.chartSeries[1],
                cutoutSpec = c1,
                modifier = Modifier.slantedItemCutout(c1),
                leading = {
                    PersonaIconBadge(
                        containerColor = colors.chartSeries[1],
                        contentColor = colors.onDark,
                        shape = PersonaIconBadgeShape.SkewedSticker,
                    ) {
                        PersonaIcon(GalleryIcons.TransitTrain, null, Modifier.size(20.dp))
                    }
                },
                onClick = { onCategoryClick("Transport") },
            )

            val c2 = PersonaCutouts.alternating(2)
            PersonaBudgetRow(
                title = "Shopping",
                ratioText = "$380 / $500",
                progress = 0.76f,
                barColor = colors.chartSeries[2],
                cutoutSpec = c2,
                modifier = Modifier.slantedItemCutout(c2),
                leading = {
                    PersonaIconBadge(
                        containerColor = colors.chartSeries[2],
                        contentColor = colors.ink,
                        shape = PersonaIconBadgeShape.SkewedSticker,
                    ) {
                        PersonaIcon(GalleryIcons.ShoppingBag, null, Modifier.size(20.dp))
                    }
                },
                onClick = { onCategoryClick("Shopping") },
            )

            val c3 = PersonaCutouts.alternating(3)
            PersonaBudgetRow(
                title = "Entertainment",
                ratioText = "$270 / $500",
                progress = 0.54f,
                barColor = colors.chartSeries[3],
                cutoutSpec = c3,
                modifier = Modifier.slantedItemCutout(c3),
                leading = {
                    PersonaIconBadge(
                        containerColor = colors.surfacePaper,
                        contentColor = colors.ink,
                        shape = PersonaIconBadgeShape.SkewedSticker,
                    ) {
                        PersonaIcon(GalleryIcons.Gamepad, null, Modifier.size(20.dp))
                    }
                },
                onClick = { onCategoryClick("Entertainment") },
            )
        }

        PersonaButton(
            text = "Adjust Budget",
            onClick = onAdjustBudgetClick,
            variant = PersonaButtonVariant.Primary,
            showTrailingChevron = true,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(spacing.lg))
    }
}

@Composable
private fun ReferenceMoreContent(
    onTileClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tiles = remember { referenceMoreTiles() }
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = PersonaTheme.spacing.md),
    ) {
        PersonaHeroHeader(
            title = "More",
            heroArt = { StylizedComicBust() },
        )

        Spacer(modifier = Modifier.height(PersonaTheme.spacing.xs))

        PersonaMenuDeck {
            tiles.forEachIndexed { index, entry ->
                PersonaMenuTile(
                    title = entry.title,
                    subtitle = entry.subtitle,
                    index = index,
                    onClick = { onTileClick(entry.title) },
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

        Spacer(modifier = Modifier.height(PersonaTheme.spacing.md))

        PersonaSloganBanner(
            slogan = "Plan smart.\nLive better.",
            artwork = { StylizedCityscapeSilhouette() },
        )

        Spacer(modifier = Modifier.height(PersonaTheme.spacing.lg))
    }
}

@Composable
private fun AdjustBudgetBottomSheet(
    currentBudget: Int,
    onDismiss: () -> Unit,
    onApply: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val minBudget = 2000f
    val maxBudget = 5000f
    var fraction by remember(currentBudget) {
        mutableFloatStateOf(((currentBudget - minBudget) / (maxBudget - minBudget)).coerceIn(0f, 1f))
    }
    val candidate = ((minBudget + fraction * (maxBudget - minBudget)) / 100f).roundToInt() * 100

    PersonaBottomSheet(
        modifier = modifier,
        title = "Adjust Monthly Cap",
        onDismissRequest = onDismiss,
    ) {
        PersonaText(
            text = "Drag the slider to test normal vs. over-budget (>100%) danger gauges live.",
            style = PersonaTheme.typography.body,
        )

        PersonaSlider(
            value = fraction,
            onValueChange = { fraction = it },
            showValueTooltip = true,
            valueLabel = {
                val snapped = ((minBudget + it * (maxBudget - minBudget)) / 100f).roundToInt() * 100
                formatUsdWhole(snapped)
            },
        )

        PersonaButton(
            text = "Apply ${formatUsdWhole(candidate)}",
            onClick = { onApply(candidate) },
            variant = PersonaButtonVariant.Primary,
            showTrailingChevron = true,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun InlineThemeLabTab(
    innerPadding: PaddingValues,
    state: PersonaGalleryAppState,
    modifier: Modifier = Modifier,
) {
    val colors = PersonaTheme.colors
    val spacing = PersonaTheme.spacing
    val feedback = PersonaTheme.feedback

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(innerPadding)
            .padding(horizontal = spacing.lg, vertical = spacing.sm),
        verticalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        PersonaSectionRibbon(title = "Built-In Palettes")

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            PersonaPalettePreset.entries.forEach { preset ->
                val isActive = state.palette == preset
                PersonaSelectableOptionCard(
                    title = preset.displayName(),
                    isSelected = isActive,
                    onClick = {
                        feedback.trigger(PersonaFeedbackEvent.Select)
                        state.palette = preset
                    },
                    trailingContent = {
                        PersonaPaletteSwatchStrip(
                            paletteColors = preset.toColors(),
                            borderColor = if (isActive) colors.borderOnLight else colors.borderOnDark,
                        )
                    },
                )
            }
        }

        PersonaSectionRibbon(title = "Screen Wipe Style")

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing.xs),
        ) {
            listOf(
                PersonaWipeStyle.DiagonalSlashWipe to "Slash",
                PersonaWipeStyle.StarBurstWipe to "Star",
                PersonaWipeStyle.PaperCutSlide to "Paper",
            ).forEach { (style, label) ->
                PersonaChip(
                    label = label,
                    selected = state.wipeStyle == style,
                    onClick = {
                        feedback.trigger(PersonaFeedbackEvent.Select)
                        state.wipeStyle = style
                    },
                )
            }
        }

        PersonaSectionRibbon(
            title = "Accessibility & Motion",
            style = PersonaSectionRibbonStyle.DarkBordered,
        )

        PersonaCard(
            cutoutSpec = PersonaCutouts.RisingSubtle,
            contentPadding = PaddingValues(vertical = 4.dp),
        ) {
            PersonaToggleRow(
                title = "Reduced Motion",
                checked = state.reducedMotion,
                onCheckedChange = { state.reducedMotion = it },
                supportingContent = {
                    PersonaText(
                        text = "Freezes particles, shimmers, and kinetic pops",
                        style = PersonaTheme.typography.caption,
                        color = colors.onPaperMuted,
                    )
                },
            )
        }

        PersonaStatusTag(
            text = state.palette.tagline(),
            tone = PersonaStatusTone.AccentPrimary,
        )

        PersonaDialogueCallout(
            text = "All 3 palettes pass WCAG AA (>= 4.5:1) contrast checks!",
            mascot = { StylizedCatMascot() },
        )

        Spacer(modifier = Modifier.height(spacing.lg))
    }
}

@Composable
private fun CorePrimitivesScreen(
    palette: PersonaPalettePreset,
    reducedMotion: Boolean,
    initialSection: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var backdrop by remember { mutableStateOf(PersonaBackdropPreset.CrimsonBurst) }
    var activeSection by remember(initialSection) { mutableStateOf(initialSection) }
    val spacing = PersonaTheme.spacing
    val sections = remember {
        persistentListOf(
            PersonaTabItem("core", "Core"),
            PersonaTabItem("p5", "P5 Collage"),
            PersonaTabItem("type", "Type"),
        )
    }

    PersonaScaffold(
        modifier = modifier,
        backdropPreset = backdrop,
        topBar = {
            PersonaTopBar(
                title = "Foundations",
                navigationIcon = {
                    PersonaIconButton(
                        onClick = onBackClick,
                        contentDescription = "Back",
                        style = PersonaIconButtonStyle.DarkPlate,
                    ) {
                        PersonaIcon(GalleryIcons.ArrowBack, contentDescription = null)
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            PersonaTabRow(
                tabs = sections,
                selectedId = activeSection,
                onSelect = { activeSection = it.id },
                style = PersonaTabRowStyle.DarkStrip,
                modifier = Modifier.padding(bottom = spacing.xs),
            )

            when (activeSection) {
                "core" -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = spacing.md, vertical = spacing.xs),
                        horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                    ) {
                        listOf(
                            PersonaBackdropPreset.CrimsonBurst to "Burst",
                            PersonaBackdropPreset.NoirShards to "Noir",
                            PersonaBackdropPreset.SlashDiagonal to "Slash",
                            PersonaBackdropPreset.HighlightBurst to "Pop",
                            PersonaBackdropPreset.StarSpiral to "Spiral",
                        ).forEach { (preset, label) ->
                            PersonaChip(
                                label = label,
                                selected = backdrop == preset,
                                onClick = { backdrop = preset },
                            )
                        }
                    }

                    PersonaCoreShowcase(
                        palette = palette,
                        backdropPreset = backdrop,
                        modifier = Modifier.weight(1f),
                    )
                }

                "p5" -> PersonaP5CoreShowcase(
                    palette = palette,
                    reducedMotion = reducedMotion,
                    modifier = Modifier.weight(1f),
                )

                else -> PersonaTypographySpecimen(
                    palette = palette,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

private fun PersonaPalettePreset.displayName(): String = when (this) {
    PersonaPalettePreset.PhantomCrimson -> "Phantom Crimson"
    PersonaPalettePreset.VelvetBlue -> "Velvet Blue"
    PersonaPalettePreset.MidnightYellow -> "Midnight Yellow"
}

private fun PersonaPalettePreset.tagline(): String = when (this) {
    PersonaPalettePreset.PhantomCrimson -> "Persona 5 • Crimson, obsidian & stark paper"
    PersonaPalettePreset.VelvetBlue -> "Persona 3 Reload • Cobalt, cyan & midnight"
    PersonaPalettePreset.MidnightYellow -> "Persona 4 Golden • Taxi gold, ink & crimson"
}

private fun formatUsdWhole(amount: Int): String {
    val raw = amount.toString()
    if (raw.length <= 3) return "$$raw"
    return "$${raw.dropLast(3)},${raw.takeLast(3)}"
}

@PersonaPreview
@Composable
private fun PersonaGalleryAppPreview() {
    PersonaGalleryApp()
}

@PersonaDevicePreviews
@Composable
private fun PersonaGalleryAppDevicePreviews() {
    PersonaGalleryApp()
}
