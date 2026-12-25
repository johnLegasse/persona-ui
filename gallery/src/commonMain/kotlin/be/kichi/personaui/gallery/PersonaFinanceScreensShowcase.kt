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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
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
import be.kichi.personaui.components.badge.PersonaWarningTriangle
import be.kichi.personaui.components.callout.PersonaDialogueCallout
import be.kichi.personaui.components.card.PersonaAccentHeroCard
import be.kichi.personaui.components.card.PersonaCard
import be.kichi.personaui.components.card.PersonaSplitStatRow
import be.kichi.personaui.components.card.PersonaStatTile
import be.kichi.personaui.components.chrome.PersonaHeroHeader
import be.kichi.personaui.components.chrome.PersonaSectionRibbon
import be.kichi.personaui.components.chrome.PersonaSectionRibbonStyle
import be.kichi.personaui.components.chrome.PersonaTopBar
import be.kichi.personaui.components.control.PersonaButton
import be.kichi.personaui.components.control.PersonaButtonVariant
import be.kichi.personaui.components.control.PersonaIconButton
import be.kichi.personaui.components.control.PersonaSegmentOption
import be.kichi.personaui.components.control.PersonaSegmentedControl
import be.kichi.personaui.components.layout.PersonaSlantedColumn
import be.kichi.personaui.components.list.PersonaListPanel
import be.kichi.personaui.components.list.PersonaListRow
import be.kichi.personaui.components.list.PersonaSlantedDivider
import be.kichi.personaui.components.navigation.PersonaBottomBar
import be.kichi.personaui.components.navigation.PersonaNavItem
import be.kichi.personaui.components.navigation.PersonaNavigationRail
import be.kichi.personaui.components.scaffold.PersonaScaffold
import be.kichi.personaui.core.color.PersonaPalettePreset
import be.kichi.personaui.core.preview.PersonaDevicePreviews
import be.kichi.personaui.core.preview.PersonaPreview
import be.kichi.personaui.core.primitive.PersonaIcon
import be.kichi.personaui.core.shape.PersonaCutouts
import be.kichi.personaui.core.texture.PersonaBackdropPreset
import be.kichi.personaui.core.theme.PersonaTheme
import be.kichi.personaui.gallery.icons.GalleryIcons
import be.kichi.personaui.gallery.icons.StylizedCatMascot
import be.kichi.personaui.gallery.icons.StylizedComicBust
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

private val BalanceSparkline = persistentListOf(12f, 28f, 22f, 44f, 34f, 52f, 48f, 68f)

private val SpendingRangeOptions = persistentListOf(
    PersonaSegmentOption("1m", "1M"),
    PersonaSegmentOption("3m", "3M"),
    PersonaSegmentOption("6m", "6M"),
    PersonaSegmentOption("1y", "1Y"),
)

private val SpendingSeries1M = persistentListOf(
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

private val SpendingSeries3M = persistentListOf(
    PersonaLinePoint(140f, axisLabel = "Feb", tooltipLabel = "$140.00"),
    PersonaLinePoint(188f, tooltipLabel = "$188.20"),
    PersonaLinePoint(132f, axisLabel = "Mar", tooltipLabel = "$132.40"),
    PersonaLinePoint(260f, tooltipLabel = "$260.00"),
    PersonaLinePoint(195f, axisLabel = "Apr", tooltipLabel = "$195.80"),
    PersonaLinePoint(230f, tooltipLabel = "$230.10"),
)

private val TopCategorySlices = persistentListOf(
    PersonaPieSlice(id = "food", label = "Food & Dining", value = 34f),
    PersonaPieSlice(id = "transport", label = "Transport", value = 28f),
    PersonaPieSlice(id = "shopping", label = "Shopping", value = 21f),
    PersonaPieSlice(id = "others", label = "Others", value = 17f),
)

private fun financeNavItems(): ImmutableList<PersonaNavItem> = persistentListOf(
    PersonaNavItem("home", "Home") { PersonaIcon(GalleryIcons.Home, null, Modifier.size(22.dp)) },
    PersonaNavItem("analytics", "Analytics") { PersonaIcon(GalleryIcons.Analytics, null, Modifier.size(22.dp)) },
    PersonaNavItem("budget", "Budget") { PersonaIcon(GalleryIcons.Budget, null, Modifier.size(22.dp)) },
    PersonaNavItem("more", "More") { PersonaIcon(GalleryIcons.More, null, Modifier.size(22.dp)) },
)

/**
 * Reference Screen 1 (*My Finances*) assembled strictly from
 * `:persona-ui:core`, `:persona-ui:components`, and `:persona-ui:charts`.
 */
@Composable
public fun PersonaFinancesScreenShowcase(
    modifier: Modifier = Modifier,
    palette: PersonaPalettePreset = PersonaPalettePreset.PhantomCrimson,
) {
    PersonaTheme(colors = palette.toColors()) {
        val colors = PersonaTheme.colors
        val spacing = PersonaTheme.spacing
        var selectedTab by remember { mutableStateOf("home") }
        val navItems = remember { financeNavItems() }

        val useRail = isExpandedViewport()

        PersonaScaffold(
            modifier = modifier.fillMaxSize(),
            backdropPreset = PersonaBackdropPreset.CrimsonBurst,
            bottomBar = if (!useRail) {
                { PersonaBottomBar(navItems, selectedTab, onSelect = { selectedTab = it.id }) }
            } else {
                null
            },
            navigationRail = if (useRail) {
                { PersonaNavigationRail(navItems, selectedTab, onSelect = { selectedTab = it.id }) }
            } else {
                null
            },
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(innerPadding)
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
                    sparklineValues = BalanceSparkline,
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
                        onClick = {},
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
                        onClick = {},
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
                        onClick = {},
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
    }
}

/**
 * Reference Screen 2 (*Spending*) featuring interactive time-range selector,
 * scrubbable [PersonaLineChart] with notched tooltip, [PersonaPieChart] + [PersonaChartLegend],
 * and [PersonaDialogueCallout].
 */
@Composable
public fun PersonaSpendingScreenShowcase(
    modifier: Modifier = Modifier,
    palette: PersonaPalettePreset = PersonaPalettePreset.PhantomCrimson,
) {
    PersonaTheme(colors = palette.toColors()) {
        val spacing = PersonaTheme.spacing
        var selectedRange by remember { mutableStateOf("1m") }
        val activeSeries = if (selectedRange == "1m") SpendingSeries1M else SpendingSeries3M
        var selectedPointIndex by remember(selectedRange) {
            mutableIntStateOf(if (selectedRange == "1m") 7 else 3)
        }
        var selectedCategoryId by remember { mutableStateOf<String?>(null) }

        PersonaScaffold(
            modifier = modifier,
            backdropPreset = PersonaBackdropPreset.NoirShards,
            topBar = {
                PersonaTopBar(
                    title = "Spending",
                    navigationIcon = {
                        PersonaIconButton(onClick = {}, contentDescription = "Back") {
                            PersonaIcon(GalleryIcons.ArrowBack, contentDescription = null)
                        }
                    },
                    actions = {
                        PersonaIconButton(onClick = {}, contentDescription = "Filter") {
                            PersonaIcon(GalleryIcons.FilterSliders, contentDescription = null)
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
                    .padding(horizontal = spacing.md),
                verticalArrangement = Arrangement.spacedBy(spacing.md),
            ) {
                PersonaSegmentedControl(
                    options = SpendingRangeOptions,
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
                                slices = TopCategorySlices,
                                selectedSliceId = selectedCategoryId,
                                onSelectSlice = { slice ->
                                    selectedCategoryId = if (selectedCategoryId == slice.id) null else slice.id
                                },
                                diameter = 128.dp,
                            )
                            Spacer(modifier = Modifier.width(spacing.sm))
                            PersonaChartLegend(
                                slices = TopCategorySlices,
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
                    text = "You spent 34% more on dining this month!",
                    mascot = { StylizedCatMascot() },
                )

                Spacer(modifier = Modifier.height(spacing.lg))
            }
        }
    }
}

/**
 * Reference Screen 3 (*Budget*) featuring [PersonaAccentHeroCard],
 * overflow [PersonaProgressBarWithSummary], alternating slanted [PersonaBudgetRow] deck, and
 * signature skewed [PersonaButton].
 */
@Composable
public fun PersonaBudgetScreenShowcase(
    modifier: Modifier = Modifier,
    palette: PersonaPalettePreset = PersonaPalettePreset.PhantomCrimson,
) {
    PersonaTheme(colors = palette.toColors()) {
        val colors = PersonaTheme.colors
        val spacing = PersonaTheme.spacing

        PersonaScaffold(
            modifier = modifier,
            backdropPreset = PersonaBackdropPreset.SlashDiagonal,
            topBar = {
                PersonaTopBar(
                    title = "Budget",
                    actions = {
                        PersonaIconButton(onClick = {}, contentDescription = "Filter") {
                            PersonaIcon(GalleryIcons.FilterSliders, contentDescription = null)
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
                    .padding(horizontal = spacing.md),
                verticalArrangement = Arrangement.spacedBy(spacing.md),
            ) {
                PersonaAccentHeroCard(
                    label = "Monthly Budget",
                    value = "$3,000",
                    trailingAction = {
                        PersonaIconButton(onClick = {}, contentDescription = "Edit budget") {
                            PersonaIcon(GalleryIcons.EditPencil, contentDescription = null)
                        }
                    },
                )

                PersonaProgressBarWithSummary(
                    progress = 1.04f,
                    leadingSummary = "$3,120.20 spent",
                    trailingSummary = "104%",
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
                        onClick = {},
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
                        onClick = {},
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
                        onClick = {},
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
                        onClick = {},
                    )
                }

                PersonaButton(
                    text = "Adjust Budget",
                    onClick = {},
                    variant = PersonaButtonVariant.Primary,
                    showTrailingChevron = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(modifier = Modifier.height(spacing.lg))
            }
        }
    }
}

@PersonaPreview
@Composable
private fun Screen1MyFinancesCrimsonPreview() {
    PersonaFinancesScreenShowcase(palette = PersonaPalettePreset.PhantomCrimson)
}

@PersonaPreview
@Composable
private fun Screen2SpendingCrimsonPreview() {
    PersonaSpendingScreenShowcase(palette = PersonaPalettePreset.PhantomCrimson)
}

@PersonaPreview
@Composable
private fun Screen3BudgetCrimsonPreview() {
    PersonaBudgetScreenShowcase(palette = PersonaPalettePreset.PhantomCrimson)
}

@PersonaPreview
@Composable
private fun Screen1MyFinancesVelvetBluePreview() {
    PersonaFinancesScreenShowcase(palette = PersonaPalettePreset.VelvetBlue)
}

@PersonaPreview
@Composable
private fun Screen2SpendingMidnightYellowPreview() {
    PersonaSpendingScreenShowcase(palette = PersonaPalettePreset.MidnightYellow)
}

@PersonaDevicePreviews
@Composable
private fun Screen3BudgetDevicePreviews() {
    PersonaBudgetScreenShowcase(palette = PersonaPalettePreset.PhantomCrimson)
}
