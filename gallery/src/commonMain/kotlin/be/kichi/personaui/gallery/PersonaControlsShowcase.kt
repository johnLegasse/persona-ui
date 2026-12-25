package be.kichi.personaui.gallery

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import be.kichi.personaui.components.badge.PersonaDeltaBadge
import be.kichi.personaui.components.badge.PersonaDeltaDirection
import be.kichi.personaui.components.badge.PersonaDeltaTone
import be.kichi.personaui.components.badge.PersonaIconBadge
import be.kichi.personaui.components.badge.PersonaIconBadgeShape
import be.kichi.personaui.components.badge.PersonaStatusTag
import be.kichi.personaui.components.badge.PersonaStatusTone
import be.kichi.personaui.components.badge.PersonaWarningTriangle
import be.kichi.personaui.components.callout.PersonaDialogueCallout
import be.kichi.personaui.components.chrome.PersonaSectionRibbon
import be.kichi.personaui.components.chrome.PersonaSectionRibbonStyle
import be.kichi.personaui.components.chrome.PersonaTopBar
import be.kichi.personaui.components.control.PersonaButton
import be.kichi.personaui.components.control.PersonaButtonVariant
import be.kichi.personaui.components.control.PersonaChip
import be.kichi.personaui.components.control.PersonaExtendedFab
import be.kichi.personaui.components.control.PersonaFab
import be.kichi.personaui.components.control.PersonaFabShape
import be.kichi.personaui.components.control.PersonaFabSize
import be.kichi.personaui.components.control.PersonaFabStyle
import be.kichi.personaui.components.control.PersonaIconButton
import be.kichi.personaui.components.control.PersonaIconButtonStyle
import be.kichi.personaui.components.control.PersonaSegmentOption
import be.kichi.personaui.components.control.PersonaSegmentedControl
import be.kichi.personaui.components.input.PersonaCheckbox
import be.kichi.personaui.components.input.PersonaDropdownField
import be.kichi.personaui.components.input.PersonaDropdownOption
import be.kichi.personaui.components.input.PersonaRadioButton
import be.kichi.personaui.components.input.PersonaSearchBar
import be.kichi.personaui.components.input.PersonaSearchBarStyle
import be.kichi.personaui.components.input.PersonaSlider
import be.kichi.personaui.components.input.PersonaSwitch
import be.kichi.personaui.components.input.PersonaTextField
import be.kichi.personaui.components.scaffold.PersonaScaffold
import be.kichi.personaui.core.color.PersonaPalettePreset
import be.kichi.personaui.core.preview.PersonaDevicePreviews
import be.kichi.personaui.core.preview.PersonaPreview
import be.kichi.personaui.core.primitive.PersonaIcon
import be.kichi.personaui.core.primitive.PersonaText
import be.kichi.personaui.core.texture.PersonaBackdropPreset
import be.kichi.personaui.core.theme.PersonaTheme
import be.kichi.personaui.gallery.icons.GalleryIcons
import be.kichi.personaui.gallery.icons.StylizedCatMascot
import kotlinx.collections.immutable.persistentListOf
import kotlin.math.roundToInt

private val TimeRangeOptions = persistentListOf(
    PersonaSegmentOption("1m", "1M"),
    PersonaSegmentOption("3m", "3M"),
    PersonaSegmentOption("6m", "6M"),
    PersonaSegmentOption("1y", "1Y"),
)

private val AccountDropdownOptions = persistentListOf(
    PersonaDropdownOption("checking", "Checking Vault", subtitle = "Primary daily balance"),
    PersonaDropdownOption("savings", "Velvet Savings", subtitle = "High-yield reserve"),
    PersonaDropdownOption("brokerage", "Phantom Brokerage", subtitle = "Equities & ETFs"),
    PersonaDropdownOption("archived", "Legacy Account", subtitle = "Closed", enabled = false),
)

/**
 * Interactive catalog exercising every reference control, badge, dialogue callout,
 * and completeness form input across all built-in palettes and form factors.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
public fun PersonaControlsShowcase(
    modifier: Modifier = Modifier,
    palette: PersonaPalettePreset = PersonaPalettePreset.PhantomCrimson,
    onBackClick: (() -> Unit)? = null,
) {
    PersonaTheme(colors = palette.toColors()) {
        val colors = PersonaTheme.colors
        val spacing = PersonaTheme.spacing

        var selectedRange by remember { mutableStateOf("1m") }
        var switchChecked by remember { mutableStateOf(true) }
        var checkboxChecked by remember { mutableStateOf(true) }
        var selectedRadio by remember { mutableIntStateOf(0) }
        var sliderValue by remember { mutableFloatStateOf(0.68f) }
        var selectedChip by remember { mutableStateOf("Dining") }
        var fabExpanded by remember { mutableStateOf(true) }
        var selectedAccountId by remember { mutableStateOf("brokerage") }
        val searchPaperState = rememberTextFieldState(initialText = "Dining")
        val searchDarkState = rememberTextFieldState(initialText = "")
        val budgetInputState = rememberTextFieldState(initialText = "3,000")
        val errorInputState = rememberTextFieldState(initialText = "999999")

        PersonaScaffold(
            modifier = modifier,
            backdropPreset = PersonaBackdropPreset.NoirShards,
            topBar = {
                PersonaTopBar(
                    title = "Controls",
                    navigationIcon = {
                        PersonaIconButton(
                            onClick = { onBackClick?.invoke() },
                            contentDescription = "Back",
                            style = PersonaIconButtonStyle.DarkPlate,
                        ) {
                            PersonaIcon(GalleryIcons.ArrowBack, contentDescription = null)
                        }
                    },
                    actions = {
                        PersonaIconButton(
                            onClick = {},
                            contentDescription = "Filter",
                            style = PersonaIconButtonStyle.DarkPlate,
                        ) {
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
                    .padding(horizontal = spacing.lg, vertical = spacing.sm),
                verticalArrangement = Arrangement.spacedBy(spacing.md),
            ) {
                PersonaSegmentedControl(
                    options = TimeRangeOptions,
                    selectedId = selectedRange,
                    onSelect = { selectedRange = it.id },
                )

                PersonaSectionRibbon(title = "Buttons & Icon Plates")

                PersonaButton(
                    text = "Adjust Budget",
                    onClick = {},
                    variant = PersonaButtonVariant.Primary,
                    showTrailingChevron = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                ) {
                    PersonaButton(
                        text = "Secondary",
                        onClick = {},
                        variant = PersonaButtonVariant.Secondary,
                        modifier = Modifier.weight(1f),
                    )
                    PersonaButton(
                        text = "Paper",
                        onClick = {},
                        variant = PersonaButtonVariant.Paper,
                        modifier = Modifier.weight(1f),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PersonaButton(
                        text = "Dark",
                        onClick = {},
                        variant = PersonaButtonVariant.OutlineDark,
                        modifier = Modifier.weight(1f),
                    )
                    PersonaIconButton(
                        onClick = {},
                        contentDescription = "Edit",
                        style = PersonaIconButtonStyle.PaperPlate,
                    ) {
                        PersonaIcon(GalleryIcons.EditPencil, contentDescription = null)
                    }
                    PersonaIconButton(
                        onClick = {},
                        contentDescription = "Settings",
                        style = PersonaIconButtonStyle.AccentPlate,
                    ) {
                        PersonaIcon(GalleryIcons.Settings, contentDescription = null)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PersonaFab(
                        onClick = {},
                        contentDescription = "Quick Edit",
                        style = PersonaFabStyle.Paper,
                        size = PersonaFabSize.Small,
                    ) {
                        PersonaIcon(GalleryIcons.EditPencil, contentDescription = null)
                    }
                    PersonaFab(
                        onClick = {},
                        contentDescription = "Starburst Action",
                        style = PersonaFabStyle.Secondary,
                        size = PersonaFabSize.Standard,
                        shape = PersonaFabShape.Starburst,
                    ) {
                        PersonaIcon(GalleryIcons.Settings, contentDescription = null)
                    }
                    PersonaExtendedFab(
                        text = "New Entry",
                        onClick = { fabExpanded = !fabExpanded },
                        expanded = fabExpanded,
                        style = PersonaFabStyle.Primary,
                        showTrailingChevron = true,
                    ) {
                        PersonaIcon(
                            GalleryIcons.EditPencil,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                PersonaSectionRibbon(
                    title = "Badges & Alerts",
                    style = PersonaSectionRibbonStyle.DarkBordered,
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(spacing.md),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PersonaIconBadge(
                        containerColor = colors.chartSeries[2],
                        contentColor = colors.ink,
                        shape = PersonaIconBadgeShape.Circular,
                    ) {
                        PersonaIcon(GalleryIcons.Accounts, contentDescription = null, modifier = Modifier.size(20.dp))
                    }
                    PersonaIconBadge(
                        containerColor = colors.chartSeries[0],
                        contentColor = colors.onAccentPrimary,
                        shape = PersonaIconBadgeShape.SkewedSticker,
                    ) {
                        PersonaIcon(GalleryIcons.Reports, contentDescription = null, modifier = Modifier.size(20.dp))
                    }
                    PersonaDeltaBadge(
                        text = "+12.5%",
                        direction = PersonaDeltaDirection.Up,
                        tone = PersonaDeltaTone.Positive,
                    )
                    PersonaDeltaBadge(
                        text = "+6.1%",
                        direction = PersonaDeltaDirection.Up,
                        tone = PersonaDeltaTone.Danger,
                    )
                    PersonaWarningTriangle(contentDescription = "Over budget")
                    PersonaStatusTag(text = "104%", tone = PersonaStatusTone.Danger)
                }

                PersonaSectionRibbon(title = "Dialogue Callout")

                PersonaDialogueCallout(
                    text = "You spent 34% more on dining this month!",
                    mascot = { StylizedCatMascot() },
                )

                PersonaSectionRibbon(title = "Form Inputs")

                PersonaSearchBar(
                    state = searchPaperState,
                    placeholder = "Search expenses…",
                    style = PersonaSearchBarStyle.Paper,
                )

                PersonaSearchBar(
                    state = searchDarkState,
                    placeholder = "Search catalog or ISIN…",
                    style = PersonaSearchBarStyle.Dark,
                )

                PersonaDropdownField(
                    options = AccountDropdownOptions,
                    selectedId = selectedAccountId,
                    onSelect = { selectedAccountId = it.id },
                    label = "Account",
                    supportingText = "Tap to open the slanted Persona menu",
                )

                PersonaTextField(
                    state = budgetInputState,
                    label = "Monthly Target",
                    placeholder = "Enter amount",
                    supportingText = "Applies to all active categories",
                    leadingIcon = {
                        PersonaText("$", style = PersonaTheme.typography.title, color = colors.ink)
                    },
                )

                PersonaTextField(
                    state = errorInputState,
                    label = "Alert Limit",
                    isError = true,
                    supportingText = "Exceeds maximum allowance",
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PersonaSwitch(
                        checked = switchChecked,
                        onCheckedChange = { switchChecked = it },
                    )
                    PersonaCheckbox(
                        checked = checkboxChecked,
                        onCheckedChange = { checkboxChecked = it },
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PersonaRadioButton(
                            selected = selectedRadio == 0,
                            onClick = { selectedRadio = 0 },
                        )
                        PersonaRadioButton(
                            selected = selectedRadio == 1,
                            onClick = { selectedRadio = 1 },
                        )
                    }
                }

                PersonaSlider(
                    value = sliderValue,
                    onValueChange = { sliderValue = it },
                    showValueTooltip = true,
                    valueLabel = { "$${(it * 5000f).roundToInt()}" },
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                    verticalArrangement = Arrangement.spacedBy(spacing.xs),
                ) {
                    listOf("Dining", "Transport", "Shopping", "Tech").forEach { tag ->
                        PersonaChip(
                            label = tag,
                            selected = selectedChip == tag,
                            onClick = { selectedChip = tag },
                        )
                    }
                }

                Spacer(modifier = Modifier.height(spacing.lg))
            }
        }
    }
}

@PersonaPreview
@Composable
private fun PersonaControlsCrimsonPreview() {
    PersonaControlsShowcase(palette = PersonaPalettePreset.PhantomCrimson)
}

@PersonaPreview
@Composable
private fun PersonaControlsVelvetBluePreview() {
    PersonaControlsShowcase(palette = PersonaPalettePreset.VelvetBlue)
}

@PersonaPreview
@Composable
private fun PersonaControlsMidnightYellowPreview() {
    PersonaControlsShowcase(palette = PersonaPalettePreset.MidnightYellow)
}

@PersonaDevicePreviews
@Composable
private fun PersonaControlsDevicePreviews() {
    PersonaControlsShowcase(palette = PersonaPalettePreset.PhantomCrimson)
}
