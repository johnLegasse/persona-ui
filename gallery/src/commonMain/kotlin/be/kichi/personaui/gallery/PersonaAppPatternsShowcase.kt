package be.kichi.personaui.gallery

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import be.kichi.personaui.components.badge.PersonaStarburstSticker
import be.kichi.personaui.components.card.PersonaPaletteSwatchStrip
import be.kichi.personaui.components.card.PersonaSelectableOptionCard
import be.kichi.personaui.components.card.PersonaSheetHeader
import be.kichi.personaui.components.chrome.PersonaSectionRibbon
import be.kichi.personaui.components.chrome.PersonaSectionRibbonStyle
import be.kichi.personaui.components.chrome.PersonaTopBar
import be.kichi.personaui.components.control.PersonaButton
import be.kichi.personaui.components.control.PersonaButtonVariant
import be.kichi.personaui.components.control.PersonaIconButton
import be.kichi.personaui.components.control.PersonaIconButtonStyle
import be.kichi.personaui.components.feedback.PersonaInlineBanner
import be.kichi.personaui.components.feedback.PersonaInlineBannerTone
import be.kichi.personaui.components.input.PersonaNumberStepper
import be.kichi.personaui.components.input.PersonaNumberStepperStyle
import be.kichi.personaui.components.input.PersonaNumericKeypad
import be.kichi.personaui.components.input.PersonaPinField
import be.kichi.personaui.components.list.PersonaCollapsibleSectionHeader
import be.kichi.personaui.components.list.PersonaListPanel
import be.kichi.personaui.components.list.PersonaSettingRow
import be.kichi.personaui.components.list.PersonaSlantedDivider
import be.kichi.personaui.components.list.PersonaToggleRow
import be.kichi.personaui.components.overlay.PersonaDialogCard
import be.kichi.personaui.components.scaffold.PersonaScaffold
import be.kichi.personaui.core.color.PersonaPalettePreset
import be.kichi.personaui.core.preview.PersonaPreview
import be.kichi.personaui.core.primitive.PersonaIcon
import be.kichi.personaui.core.primitive.PersonaText
import be.kichi.personaui.core.texture.PersonaBackdropPreset
import be.kichi.personaui.core.theme.PersonaTheme
import be.kichi.personaui.gallery.icons.GalleryIcons

/**
 * Interactive Gallery showcase for production app building blocks in `:persona-ui:components`:
 * [PersonaInlineBanner], [PersonaCollapsibleSectionHeader], [PersonaStarburstSticker],
 * [PersonaNumberStepper], [PersonaSettingRow], [PersonaToggleRow],
 * [PersonaSheetHeader], [PersonaSelectableOptionCard], [PersonaPaletteSwatchStrip],
 * [PersonaDialogCard], [PersonaPinField], and [PersonaNumericKeypad].
 */
@Composable
public fun PersonaAppPatternsShowcase(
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

        var retryCount by remember { mutableIntStateOf(0) }
        var isAccordionExpanded by remember { mutableStateOf(true) }
        var stepperValue by remember { mutableIntStateOf(12) }
        var isSettingLoading by remember { mutableStateOf(false) }
        var notificationsEnabled by remember { mutableStateOf(true) }
        var selectedOptionIndex by remember { mutableIntStateOf(0) }
        var pinValue by remember { mutableStateOf("12") }
        var isPinVisible by remember { mutableStateOf(false) }
        val isPinError = pinValue == "0000"

        PersonaScaffold(
            modifier = modifier,
            backdropPreset = PersonaBackdropPreset.SlashDiagonal,
            backdropWatermark = "PATTERNS",
            statusBarScrim = true,
            topBar = {
                PersonaTopBar(
                    title = "App Patterns",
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
            CenteredGalleryScrollColumn(
                innerPadding = innerPadding,
                maxWidth = 680.dp,
                horizontalPadding = spacing.lg,
                verticalPadding = spacing.sm,
                verticalSpacing = spacing.md,
            ) {
                PersonaSectionRibbon(
                    title = "Inline Banners",
                    style = PersonaSectionRibbonStyle.PaperOnDark,
                )

                PersonaInlineBanner(
                    message = if (retryCount == 0) {
                        "Cached quotes shown — sync delayed."
                    } else {
                        "Retry triggered ($retryCount)!"
                    },
                    tone = PersonaInlineBannerTone.Warning,
                    actionLabel = "Retry",
                    onActionClick = { retryCount++ },
                )

                PersonaInlineBanner(
                    message = "Markets reopen Monday at 09:00 CET.",
                    tone = PersonaInlineBannerTone.Info,
                )

                PersonaInlineBanner(
                    message = "Connection failed — check network settings.",
                    tone = PersonaInlineBannerTone.Danger,
                )

                PersonaSectionRibbon(
                    title = "Accordion, Stickers & Action Plates",
                    style = PersonaSectionRibbonStyle.PaperOnDark,
                )

                PersonaCollapsibleSectionHeader(
                    badgeText = "2026",
                    subtitle = "(3)",
                    isExpanded = isAccordionExpanded,
                    onToggle = { isAccordionExpanded = !isAccordionExpanded },
                    trailingContent = {
                        PersonaDeltaBadge(
                            text = "+14.8%",
                            direction = PersonaDeltaDirection.Up,
                            tone = PersonaDeltaTone.Positive,
                        )
                    },
                )

                if (isAccordionExpanded) {
                    PersonaListPanel(contentPadding = PaddingValues(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                PersonaStarburstSticker(
                                    text = "NEW",
                                    containerColor = colors.accentPrimary,
                                    contentColor = colors.onAccentPrimary,
                                )
                                PersonaStarburstSticker(
                                    text = "RECENT",
                                    containerColor = colors.accentSecondary,
                                    contentColor = colors.onAccentSecondary,
                                )
                            }

                            PersonaNumberStepper(
                                value = stepperValue,
                                onValueChange = { stepperValue = it },
                                style = PersonaNumberStepperStyle.AccentHighlight,
                                onValueClick = { stepperValue = 0 },
                                valueContentDescription = "Reset quantity",
                                minValueWidth = 48.dp,
                                spacing = 4.dp,
                            )
                        }
                    }
                }

                PersonaSectionRibbon(
                    title = "Settings & Toggle Rows",
                    style = PersonaSectionRibbonStyle.PaperOnDark,
                )

                PersonaListPanel {
                    PersonaSettingRow(
                        label = "Sync Status (tap to preview shimmer)",
                        title = "All endpoints healthy",
                        isLoading = isSettingLoading,
                        onClick = { isSettingLoading = !isSettingLoading },
                    )
                    PersonaSlantedDivider()
                    PersonaToggleRow(
                        title = "Price Alerts",
                        checked = notificationsEnabled,
                        onCheckedChange = { notificationsEnabled = it },
                        supportingContent = {
                            PersonaText(
                                text = "Notify when daily swings exceed 5%",
                                style = PersonaTheme.typography.caption,
                                color = colors.onPaperMuted,
                            )
                        },
                    )
                }

                PersonaSheetHeader(title = "Option Picker & Swatches")

                PersonaPalettePreset.entries.forEachIndexed { index, preset ->
                    val isSelected = selectedOptionIndex == index
                    PersonaSelectableOptionCard(
                        title = preset.name,
                        isSelected = isSelected,
                        onClick = { selectedOptionIndex = index },
                        trailingContent = {
                            PersonaPaletteSwatchStrip(
                                paletteColors = preset.toColors(),
                                borderColor = if (isSelected) colors.borderOnLight else colors.borderOnDark,
                            )
                        },
                    )
                }

                PersonaSectionRibbon(
                    title = "Windowless Dialog Card",
                    style = PersonaSectionRibbonStyle.PaperOnDark,
                )

                PersonaDialogCard(
                    title = "In-Tree Dialog",
                    dismissButton = {
                        PersonaButton(
                            text = "Cancel",
                            onClick = {},
                            variant = PersonaButtonVariant.OutlineDark,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        )
                    },
                    confirmButton = {
                        PersonaButton(
                            text = "Confirm",
                            onClick = {},
                            variant = PersonaButtonVariant.Primary,
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        )
                    },
                ) {
                    PersonaText(
                        text = "Renders identically to PersonaDialog without opening a separate platform window.",
                        style = PersonaTheme.typography.body,
                        color = colors.ink,
                    )
                }

                PersonaSectionRibbon(
                    title = "PIN Field & Numeric Keypad",
                    style = PersonaSectionRibbonStyle.PaperOnDark,
                )

                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 420.dp)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(spacing.md),
                    ) {
                        PersonaPinField(
                            title = if (isPinError) "Invalid PIN (0000)" else "Enter 4-Digit Passcode",
                            value = pinValue,
                            isVisible = isPinVisible,
                            isActive = true,
                            isError = isPinError,
                            onToggleVisibility = { isPinVisible = !isPinVisible },
                        )

                        PersonaNumericKeypad(
                            onKeyClick = { digit ->
                                if (pinValue.length < 4) {
                                    pinValue += digit
                                }
                            },
                            onBackspaceClick = {
                                if (pinValue.isNotEmpty()) {
                                    pinValue = pinValue.dropLast(1)
                                }
                            },
                            onClearClick = { pinValue = "" },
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
private fun PersonaAppPatternsShowcasePreview() {
    PersonaAppPatternsShowcase(palette = PersonaPalettePreset.PhantomCrimson)
}
