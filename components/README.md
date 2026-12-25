# `:persona-ui:components`

**Maven artifact:** `be.kichi:persona-ui-components:0.1.0`

Production-ready, Foundation-only Persona UI components built on `:persona-ui:core`.

## Component Families

- **Scaffold & Layout**: `PersonaScaffold` (edge-to-edge `WindowInsets` + backdrop + optional watermark + adaptive nav + `floatingActionButton` slot), `PersonaSlantedColumn` (RTL-aware interlocking diagonal gutter layout), `PersonaConnectingSpine`.
- **Top Chrome & Navigation**: `PersonaTitleRibbon`, `PersonaSectionRibbon`, `PersonaTopBar`, `PersonaHeroHeader` (pop-out portrait bleed), `PersonaBottomBar` (spring-popped active tab), `PersonaNavigationRail` (tablet/desktop adaptive rail), `PersonaTabRow` & `PersonaScrollableTabRow` (sliding skewed indicator bar with optional icons & badges), `PersonaStepIndicator` (skewed numbered wizard/onboarding nodes with animated slanted connector beams & checkmarks).
- **Cards, Lists & Avatars**: `PersonaCard`, `PersonaAccentHeroCard`, `PersonaSplitStatRow`, `PersonaStatTile`, `PersonaSteppedStatCard` (cascading header + staircase body), `PersonaSheetHeader`, `PersonaSelectableOptionCard` (slanted option picker card with animated `personaSelectionSlash` cursor), `PersonaPaletteSwatchStrip`, `PersonaListPanel` / `PersonaListRow` / `PersonaSlantedDivider` / `PersonaCollapsibleSectionHeader` / `PersonaAccordion` (animated slanted disclosure panel + `toggleAccordionIds`), `PersonaDataTable` (`PaperLedger` & `DarkLedger` sortable multi-column table with directional chevrons, zebra striping, tabular alignment, and `sortTableRows` / `toggleTableSort`), `PersonaSettingRow`, `PersonaToggleRow`, `PersonaMenuDeck` / `PersonaMenuTile` (press color inversion), `PersonaSloganBanner`, `PersonaPopOutAvatar` / `PersonaAvatarCluster`.
- **Interactive Controls, Command Hubs & Badges**: `PersonaCommandMenu` (`StaggeredFan` & `VerticalDeck` with laser-beam connectors), `PersonaButton` (5 variants + trailing chevron), `PersonaFab` (`Cutout` & 12-point `Starburst` silhouettes) & `PersonaExtendedFab` (collapsible extended FAB), `PersonaIconButton` (`Ghost`, `PaperPlate`, `AccentPlate`, `DarkPlate`), `PersonaActionPlate` (compact `36.dp` slanted icon plate), `PersonaSegmentedControl`, `PersonaChip`, `PersonaIconBadge`, `PersonaDeltaBadge`, `PersonaWarningTriangle`, `PersonaStatusTag`, `PersonaStampBadge`, `PersonaStarburstBadge`, `PersonaStarburstSticker` (inline spiky tag), `PersonaKeycapPrompt` / `PersonaActionHintBar`, `PersonaModifierChip`, `PersonaDialogueCallout` (4-layer painter's algorithm jagged stem).
- **Form Inputs & Passcode**: `PersonaTextField` (`TextFieldState`), `PersonaSearchBar` (`Paper` & `Dark` slanted search bar with built-in geometric icons, clear action, and `matchesSearchQuery`), `PersonaDropdownField` (exposed slanted select field with animated chevron and `personaSelectionSlash` popup menu), `PersonaNumberStepper` (tactile `-` / value / `+` slanted stepper in `DarkSurface`, `AccentHighlight`, and `PaperNeutral` styles), `PersonaCalendarDatePicker` (pure-Kotlin Gregorian calendar with slanted month ribbon, rotated date stamp, range highlight, today frame, and event markers), `PersonaPinField` (rotated diamond PIN indicators + visibility plate), `PersonaNumericKeypad` (3×4 slanted keypad), `PersonaSwitch`, `PersonaCheckbox`, `PersonaRadioButton`, `PersonaSlider` (keyboard accessible + notched value tooltip).
- **Transitions, Overlays & Async States**: `PersonaTransitionHost` & `PersonaWipeOverlay` (`DiagonalSlashWipe`, `StarBurstWipe`, `PaperCutSlide`), `PersonaImpactCallout` (`1 MORE!`), `PersonaCutInBanner`, `PersonaDialog` & windowless `PersonaDialogCard` (for in-tree / Navigation 3 dialog hosts), `PersonaPopupMenu`, `PersonaTooltipBox` & `PersonaTooltipBubble` (hover/long-press notched comic tooltip with auto Above/Below flip), `PersonaBottomSheet` (slanted top edge + swipe-down dismiss), `PersonaSnackbar` / `PersonaSnackbarHost`, `PersonaLoadingIndicator` (`KineticStar` & `SteppedBubbles`), `PersonaSkeleton` / `PersonaSkeletonCard`, `PersonaStateBanner`, `PersonaInlineBanner` (`Warning`, `Info`, `Danger`).

## Example

```kotlin
PersonaDialogueCallout(
    text = "You spent 34% more on dining this month!",
    mascot = { MyMascotIcon() },
)
```
