# Persona UI — Complete Component Catalog

This catalog documents every public primitive, layout, control, visualization, and P5R signature component across `:core`, `:components`, and `:charts`.

**Origin Tags:**
- **`Ref S1`** — *My Finances* (Dashboard)
- **`Ref S2`** — *Spending* (Analytics)
- **`Ref S3`** — *Budget* (Targets & Progress)
- **`Ref S4`** — *More* (Menu & Settings)
- **`Completeness`** — General-purpose app design system components
- **`P5R`** — Signature punk-zine collage, battle HUD, and theatrical motion kit

---

## Tier 0 — Foundation Primitives (`:core`)

| Component / Primitive | Origin | Description & Key API Highlights |
|---|---|---|
| `PersonaTheme` | Core | Root theme composable providing `PersonaColors`, `PersonaTypography`, `PersonaShapes`, `PersonaSpacing`, `PersonaBorders`, `PersonaMotion`, `LocalPersonaReducedMotion`, `LocalPersonaFeedback`, and `LocalIndication`. |
| `PersonaPalettes` & `animatePersonaColorsAsState` | Core | Built-in WCAG AA multi-palette presets (`PhantomCrimson`, `VelvetBlue`, `MidnightYellow`) plus animated color-scheme cross-fading. |
| `PersonaText` | Core | `BasicText`-backed text component reading `LocalPersonaTextStyle` & `LocalPersonaContentColor`, with `tabularNumbers: Boolean` and optional `TextAutoSize` support. |
| `PersonaIcon` | Core | `ImageVector` / `Painter` icon renderer tinted via `LocalPersonaContentColor` (zero Material dependency). |
| `CutoutSpec`, `PersonaCutouts` & `SlantedCutoutShape` | Core | Fixed-`Dp` offset polygon `Shape` engine (`SlantedCutoutShape`, `ParallelogramShape`, `NotchedRibbonShape`, `SpeechBubbleShape`, `PopOutClipShape`) with built-in safe-inset math, RTL mirroring, and deterministic `PersonaJitter`. |
| `PersonaSurface` | Core | Atomic building block: hard zero-blur offset polygon shadow + clipped fill + optional `HalftoneSpec` + `Uniform` or `Layered` asymmetric polygon borders + automatic safe content insets + `LocalPersonaContentColor` propagation. |
| `PersonaIndication` | Core | Custom `IndicationNodeFactory` implementing press-flash, shadow-snap recoil, and keyboard/desktop hover-focus framing. |
| `Modifier.halftoneOverlay` | Ref S1–S4 | Cached `drawWithCache` procedural Ben-Day dot pattern modifier (`HalftoneSpec`). |
| `PersonaBackdrop` & `PersonaParticleField` | Ref S1–S4 / P5R | Full-bleed shattered diagonal shard & halftone canvas (`CrimsonBurst`, `NoirShards`, `SlashDiagonal`, `HighlightBurst`, `StarSpiral`, or custom shards), optional `statusBarScrim`, tilted diagonal `watermarkText`, `Modifier.personaInkSplatter`, and zero-GC pooled `PersonaParticleField` gated by `LocalPersonaReducedMotion`. |

---

## Tier 1 — Screen Chrome, Navigation & Disclosure (`:components`)

| Component | Origin | Description & Key API Highlights |
|---|---|---|
| `PersonaScaffold` | Ref S1–S4 | Edge-to-edge single-pass screen container coordinating full-bleed `PersonaBackdrop` (with `backdropWatermark` & `statusBarScrim`), `topBar`, `bottomBar` / `navigationRail`, `floatingActionButton`, `snackbarHost`, and `WindowInsets` padding. |
| `PersonaTitleRibbon` | Ref S1–S4 | Bold tilted `surfacePaper` trapezoid banner with thick `ink` border. |
| `PersonaTopBar` | Ref S2, S3 | Navigation header with centered `PersonaTitleRibbon`, optional leading navigation icon, and optional trailing actions. |
| `PersonaHeroHeader` | Ref S1, S4 | Asymmetric top banner anchoring `PersonaTitleRibbon` on the start edge and an overlapping bleeding `heroArt` slot over an accent burst on the end edge. |
| `PersonaBottomBar` | Ref S1, S4 | Pitch-black angled base bar with crisp white top bevel; active destination pops upward in a spring-animated `accentPrimary` skewed trapezoid tile. |
| `PersonaNavigationRail` | Completeness | Adaptive side-rail companion for wide/tablet/Desktop viewports (`>= 720.dp`) sharing the popped angled active tile visual language. |
| `PersonaTabRow` & `PersonaScrollableTabRow` | Completeness | Fixed and horizontally scrollable tab strips (`DarkStrip`, `PaperStrip`) with draw-phase sliding skewed active indicator, RTL mirroring, and slanted micro-badges. |
| `PersonaStepIndicator` | Completeness | Multi-step progress tracker with angled parallelogram step plates, animated slanted connector beams, custom checkmark glyph, and KMP step-state helpers. |
| `PersonaSectionRibbon` | Ref S1–S3 | Compact slanted sticker-tape header (`PaperOnDark` and `DarkBordered`). |
| `PersonaSheetHeader` | Completeness | Standardized tilted header bar for modal bottom sheets and option pickers. |

---

## Tier 2 — Slanted Layouts, Cards, Lists & Tables (`:components`)

| Component | Origin | Description & Key API Highlights |
|---|---|---|
| `PersonaSlantedColumn` | Ref S3, S4 | Custom single-pass `Layout` (`MeasurePolicy`) stacking slanted children using adjacent edge drops to produce uniform diagonal comic gutters. |
| `PersonaCard` | Ref S1–S4 | Versatile slanted container wrapping `PersonaSurface` with semantic tones (`Paper`, `AccentPrimary`, `AccentSecondary`, `Dark`) and `CutoutSpec` presets. |
| `PersonaSplitStatRow` & `PersonaStatTile` | Ref S1 | Two-up horizontal row of opposing-tilt trapezoid metric tiles with auto-sizing tabular numerals and `PersonaDeltaBadge`. |
| `PersonaAccentHeroCard` | Ref S3 | High-impact `accentSecondary` slanted banner card with label, auto-sizing hero amount, and trailing inline action slot. |
| `PersonaListPanel`, `PersonaListRow` & `PersonaSlantedDivider` | Ref S1 | Continuous slanted `surfacePaper` slab separated internally by tilted hairline dividers, with leading badge, bold title/subtitle, and trailing tabular value + caption. |
| `PersonaMenuDeck` & `PersonaMenuTile` | Ref S4 | Stacked full-width alternating-tilt `surfacePaper` action strips inside `PersonaSlantedColumn` with tactile press color inversion. |
| `PersonaAccordion` & `PersonaCollapsibleSectionHeader` | Completeness | Expandable disclosure panels (`PaperBody`, `DarkBody`) with exclusive/multi-expand `toggleAccordionIds` reducer and slanted collapsible section headers with animated chevrons. |
| `PersonaSettingRow` & `PersonaToggleRow` | Completeness | Production settings list rows with optional loading shimmer (`PersonaSettingRow`) and merged-semantics `PersonaSwitch` toggle rows (`PersonaToggleRow`). |
| `PersonaSelectableOptionCard` & `PersonaPaletteSwatchStrip` | Completeness | Slanted selectable option cards with stepped `personaSelectionSlash` cursor and 3-color live palette swatch strips. |
| `PersonaDataTable` | Completeness | Sortable ledger table (`PaperLedger`, `DarkLedger`) with slanted full-bleed header ribbon, geometric sort chevrons, zebra striping, `PersonaSlantedDivider` rules, skewed active-row accent stripe, tabular numeric alignment, and pure-KMP `sortTableRows` / `toggleTableSort` helpers. |
| `PersonaDialogueCallout` | Ref S2 | Custom overlap `Layout` pairing a `mascot` / `PersonaPopOutAvatar` slot with a 4-layer painter's-algorithm jagged comic speech bubble and stem-pivoted pop animation. |
| `PersonaPopOutAvatar` & `PersonaAvatarCluster` | Ref S1, S4 | Layered 3-polygon slanted avatar frame where foreground artwork breaks above the top edge while clipping cleanly to the slanted bottom edge. |
| `Modifier.personaConnectingSpine` | Completeness | Jagged comic connecting ribbon linking consecutive timeline/activity rows with deterministic alternating horizontal shifts. |
| `PersonaSloganBanner` | Ref S4 | Angled `surfaceDark` box with white outline paired with decorative silhouette/skyline artwork. |

---

## Tier 3 — Interactive Controls, Badges & Form Inputs (`:components`)

| Component | Origin | Description & Key API Highlights |
|---|---|---|
| `PersonaButton` | Ref S3 | Skewed parallelogram CTA (`Primary`, `Secondary`, `Paper`, `OutlineDark`, `Danger`) with contrast outline, hard offset shadow, press-snap recoil, and optional trailing chevron (`>`). |
| `PersonaIconButton` & `PersonaActionPlate` | Ref S2, S3 / Completeness | High-contrast icon buttons (`Ghost`, `PaperPlate`, `AccentPlate`, `DarkPlate`, `>= 48.dp` target) and compact slanted action plates. |
| `PersonaFab` & `PersonaExtendedFab` | Completeness | Floating action buttons in `Cutout` and 12-point `Starburst` silhouettes across 4 semantic styles and 3 accessible sizes, plus collapsible extended FAB with hard-shadow press-snap physics. |
| `PersonaSegmentedControl` | Ref S2 | Skewed horizontal selector strip whose active `accentPrimary` parallelogram slides smoothly in the draw phase and rises taller than unselected bounds. |
| `PersonaIconBadge` | Ref S1, S3 | Color-blocked icon frame supporting `Circular` and `SkewedSticker` shapes. |
| `PersonaDeltaBadge` | Ref S1 | Sharp triangular trend indicator (`▲ +12.5%`, `▼ -3.2%`) with decoupled direction & semantic tone and tabular figures. |
| `PersonaWarningTriangle`, `PersonaStatusTag` & `PersonaStarburstSticker` | Ref S3 / Completeness | High-contrast warning glyph (`▲!`), slanted status pill, and spiky starburst micro-stickers (`NEW`, `LIVE`). |
| `PersonaTextField` | Completeness | Foundation `BasicTextField(TextFieldState)` with slanted container, tilted top label ribbon, focus/error border snap, and custom selection highlight. |
| `PersonaSearchBar` | Completeness | Paper & Dark search input with custom geometric search/clear glyphs, IME search action, focus accent border, and tokenized `matchesSearchQuery` helper. |
| `PersonaDropdownField` | Completeness | Paper & Dark dropdown selector with deferred-read animated chevron and `personaSelectionSlash` popup menu + KMP option navigation helpers. |
| `PersonaNumberStepper` | Completeness | Slanted `− / value / +` stepper (`DarkSurface`, `AccentHighlight`, `PaperNeutral`) with geometric vector glyphs, optional tappable value plate, and overflow-safe `stepNumberValue` math. |
| `PersonaCalendarDatePicker` | Completeness | Zero-dependency pure-KMP Gregorian calendar (`DarkCanvas`, `PaperSheet`) with slanted month ribbon, parallelogram nav chevrons, skewed selected-date stamps, range slabs, today frame, and event markers. |
| `PersonaPinField` & `PersonaNumericKeypad` | Completeness | Diamond-slot passcode indicator with visibility toggle + error state, paired with a slanted `3×4` high-contrast numeric keypad. |
| `PersonaSwitch`, `PersonaCheckbox`, `PersonaRadioButton` | Completeness | Parallelogram switch with snapping thumb, skewed ink-bordered checkbox with comic checkmark path, and diamond radio button (`>= 48.dp` touch targets & `Role` semantics). |
| `PersonaSlider` & `PersonaChip` | Completeness | Skewed slider track with diamond thumb, keyboard step support, and floating notched value tooltip; compact slanted filter/choice chips. |

---

## Tier 4 — Data Visualizations & Financial Widgets (`:charts`)

> Built from scratch inside `:charts` with **zero third-party charting dependencies**, consuming `:core` directly.

| Component | Origin | Description & Key API Highlights |
|---|---|---|
| `PersonaProgressBar` & `PersonaProgressBarWithSummary` | Ref S3 | Skewed linear progress bar supporting standard `0f..1f` fills, custom series colors, and explicit `>1f` overflow/danger treatment with tabular summary footer. |
| `PersonaBudgetRow` | Ref S3 | Slanted category card combining `PersonaIconBadge`, title, ratio readout, inline `PersonaProgressBar`, and trailing warning glyph. |
| `PersonaSparkline` | Ref S1 | Angular jagged polyline with translucent vertical fill wash and trace-in reveal. |
| `PersonaHeroMetricCard` | Ref S1 | Asymmetric `surfacePaper` hero panel composing label, auto-sizing `metricHero` tabular amount, `PersonaDeltaBadge`, and trailing `PersonaSparkline`. |
| `PersonaLineChart` | Ref S2 | Dark canvas plot with vertical gridlines, Y/X axes, angular polyline, dark gradient area fill, bold point markers, tap/drag scrubbing, and floating notched `PersonaChartTooltip`. |
| `PersonaPieChart` & `PersonaChartLegend` | Ref S2 | Thick ink-outlined pie (or donut) chart with tap/hover slice pop-out and aligned tabular percentage legend. |
| `PersonaBarChart` | Completeness | Single-pass `Layout` + `drawWithCache` angled comic bar chart supporting both grouped/single **Vertical** bars and **Horizontal** ranked bars with floating notched tooltips. |
| `PersonaTelemetryGauge` & `PersonaDualTelemetryStrip` | P5R | High-contrast neon-accented dual-stat gauges with dimmed leading-zero slanted tabular numerals (`HP 418 / SP 240`). |

---

## Tier 5 — Overlays, Feedback & Async States (`:components`)

| Component | Origin | Description & Key API Highlights |
|---|---|---|
| `PersonaDialog` & `PersonaDialogCard` | Completeness | Modal dialog with dark halftone scrim, diagonal cut-in entrance, overlapping `PersonaTitleRibbon`, body slot, and parallelogram actions — plus windowless `PersonaDialogCard` for in-tree navigation scenes. |
| `PersonaPopupMenu` | Completeness | Anchored `Popup` wrapped in a layered asymmetric polygon frame with stacked action rows and keyboard/outside-tap dismissal. |
| `PersonaBottomSheet` | Completeness | Custom slanted top-edge sheet over a dark ink scrim with swipe-to-dismiss gesture support (zero Material 3 dependency). |
| `PersonaTooltipBox` & `PersonaTooltipBubble` | Completeness | Hover, long-press, and controlled tooltip container (`Paper`, `Dark`, `Accent`) with auto-flip & edge-clamping notch placement math (`computeTooltipPlacement`). |
| `PersonaSnackbar` & `PersonaSnackbarHost` | Completeness | Angled ink-bordered notification ticker (`Info`, `Positive`, `Danger`) with coroutine-serialized queueing and optional slanted action button. |
| `PersonaInlineBanner` | Completeness | Compact slanted inline status strip (`Info`, `Warning`, `Danger`) with optional inline action plate. |
| `PersonaLoadingIndicator` & `PersonaSkeletonCard` | Completeness | Kinetic diagonal-stripe ink shimmer clipped to any `CutoutSpec`, geometric star/slash loader, and stepped organic dot-bubble indicator. |
| `PersonaStateBanner` | Completeness | Turnkey Empty / Error / Offline screen state composing `PersonaDialogueCallout` + retry `PersonaButton`. |

---

## Tier 6 — Authentic P5R Collage, Command & Theatrical Components (`:core` & `:components`)

| Component / Primitive | Module | Description & Key API Highlights |
|---|---|---|
| `PersonaRansomText` | `:core` | Deterministic per-character ransom-note cutout typography (`Headline`, `InvertedAccent`, `CommandHighlight`, `Impact`) with merged TalkBack semantics. |
| `PersonaStarburstShape`, `PersonaSteppedPanelShape`, `PersonaSweepRibbonShape` | `:core` | Organic non-quad silhouettes: spiky explosion polygons, multi-tier staircase panels, and curved-sweep dialogue ribbons. |
| `PersonaBackdropPreset.StarSpiral`, `watermarkText`, `Modifier.personaInkSplatter` | `:core` | Concentric nested monochrome star-spiral zine backdrop, tilted low-contrast background watermark typography, and deterministic corner ink-splatter flecks. |
| `Modifier.personaSelectionSlash` | `:core` | Dual-layer colliding skewed accent shards oscillating at stepped ~12fps cut-out cadence on active/selected states (frozen under `LocalPersonaReducedMotion`). |
| `PersonaCommandMenu` | `:components` | Iconic angled fan-out / vertical deck action menu with crimson laser-beam connector lines, `maxItemWidth` wide-screen clamping, keycap badges, ransom-highlighted active labels, and tilted subtitles. |
| `PersonaStampBadge` & `PersonaStarburstBadge` | `:components` | Distressed rubber-stamp frame (`LEADER`) and spiky explosion rank/status badge (`BATON 3 MAX`). |
| `PersonaKeycapPrompt` & `PersonaActionHintBar` | `:components` | Sticker-cut white-outlined dark action hints (`Reset`, `Cut-In`, `Back`, `1 MORE!`) for footers and keyboard/gamepad affordances. |
| `PersonaModifierChip` | `:components` | Angled buff/debuff directional status chip (`ATK ↑`, `DEF ↓`, `AGI ↑`) with stacked vector chevrons. |
| `PersonaSteppedStatCard` | `:components` | Multi-tier cascading paper header + staircase-notched key-value telemetry card. |
| `PersonaTransitionHost` & `PersonaWipeOverlay` | `:components` | Physical screen/tab switcher supporting `DiagonalSlashWipe`, `StarBurstWipe`, and `PaperCutSlide` wipes (degrades to instant swap under `LocalPersonaReducedMotion`). |
| `PersonaImpactCallout` & `PersonaCutInBanner` | `:components` | Theatrical full-impact ransom starburst overlay (`1 MORE!`, `GOAL MET!`) and horizontal eye-slash cut-in strip. |
| `LocalPersonaFeedback` | `:core` | Pluggable `PersonaFeedbackController` (`Select`, `Confirm`, `Cancel`, `TabSlash`, `Impact`) with Android haptic defaults and open SFX callback. |

---

## Reference Screen Traceability Matrix

| Reference Screen | Composed From |
|---|---|
| **My Finances** | `PersonaScaffold` + `PersonaBackdrop(CrimsonBurst)` + `PersonaHeroHeader` + `PersonaHeroMetricCard` (`PersonaSparkline` + `PersonaDeltaBadge`) + `PersonaSectionRibbon(PaperOnDark)` + `PersonaSplitStatRow` (`PersonaStatTile` ×2) + `PersonaSectionRibbon(DarkBordered)` + `PersonaListPanel` (`PersonaListRow` ×3 + `PersonaIconBadge(Circular)`) + `PersonaBottomBar` |
| **Spending** | `PersonaScaffold` + `PersonaBackdrop(NoirShards)` + `PersonaTopBar` + `PersonaSegmentedControl` + `PersonaLineChart` (`PersonaChartTooltip`) + `PersonaSectionRibbon(PaperOnDark)` + `PersonaCard` (`PersonaPieChart` + `PersonaChartLegend`) + `PersonaDialogueCallout` |
| **Budget** | `PersonaScaffold` + `PersonaBackdrop(SlashDiagonal)` + `PersonaTopBar` + `PersonaAccentHeroCard` + `PersonaProgressBarWithSummary` + `PersonaSectionRibbon(PaperOnDark)` + `PersonaSlantedColumn` (`PersonaBudgetRow` ×4 + `PersonaIconBadge(SkewedSticker)` + `PersonaWarningTriangle`) + `PersonaButton(Primary, trailingChevron)` |
| **More** | `PersonaScaffold` + `PersonaBackdrop(HighlightBurst)` + `PersonaHeroHeader` + `PersonaMenuDeck` (`PersonaSlantedColumn` + `PersonaMenuTile` ×5) + `PersonaSloganBanner` + `PersonaBottomBar` / `PersonaNavigationRail` |
