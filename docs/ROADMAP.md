# Persona UI — Phased Implementation Roadmap

This roadmap sequences delivery from the **zero-Material-3 visual core** up to **all four reference screens**, **app-completeness components**, **visual regression testing**, and **Maven publication**.

```mermaid
flowchart LR
    P0["Phases 0–6<br/>v1 Foundation & Gallery<br/>(Done)"] --> P7["Phases 7–10<br/>v2 P5R Collage, HUD & Wipes<br/>(Done)"]
    P7 --> P11["Phase 11<br/>Batch A/B/C Expansion,<br/>Desktop Gallery & Showcase<br/>(Done)"]
```

---

## Phase 0 — Module Scaffolding, Foundation Convention & Font Setup *(Done)*

**Goal:** Establish clean KMP/Android-first library modules with enforced zero-Material-3 boundaries and a visual preview/gallery harness.

- [x] Add a Foundation-only Compose convention plugin (`be.kichi.kmp.compose.foundation`) that provides `runtime`, `foundation`, `ui`, `animation`, `ui-tooling-preview`, and `components-resources` **without `material3`**.
- [x] Create and register modules in `settings.gradle.kts`:
  - `:persona-ui:core` (publishable: `be.kichi:persona-ui-core`)
  - `:persona-ui:components` (publishable: `be.kichi:persona-ui-components`)
  - `:persona-ui:charts` (publishable: `be.kichi:persona-ui-charts`)
  - `:persona-ui:gallery` (internal showcase / preview catalog, not published)
- [x] Enable `explicitApi()` and Detekt Compose rules across all `:persona-ui:*` modules.
- [x] Select and bundle SIL OFL open-licensed display & tabular-numeral fonts via Compose Resources in `:persona-ui:core` (Archivo Black + Barlow Semi Condensed Medium–ExtraBold, with OFL license files).
- [x] Add KMP Compose Preview annotations (`@PersonaPreview`, `@PersonaDevicePreviews`) and a Foundation-only Gallery typography specimen (`PersonaTypographySpecimen`). *(Multi-palette preview wrapper will be added in Phase 1 once `PersonaTheme` & `PersonaPalettes` land.)*

**Exit Gate:**
- [x] `./gradlew :persona-ui:core:assemble :persona-ui:components:assemble :persona-ui:charts:assemble :persona-ui:gallery:assemble :detektCheck` succeeds, and Desktop + iOS Simulator targets compile cleanly.
- [x] Published Android POMs and compile/desktop runtime classpaths confirm **zero `material3` and zero third-party charting dependencies** in `:core`, `:components`, and `:charts`.

---

## Phase 1 — Core Visual Engine & Multi-Palette Tokens (`:persona-ui:core`) *(Done)*

**Goal:** Build the reusable mathematical, visual, and tactile foundation that gives every downstream component the unmistakable Persona look.

- [x] Implement `@Immutable PersonaColors` and Day-1 presets (`PersonaPalettes.PhantomCrimson`, `PersonaPalettes.VelvetBlue`, `PersonaPalettes.MidnightYellow`) with verified contrast pairings (`PersonaContrastTest`).
- [x] Implement `PersonaTypography`, `PersonaSpacing`, `PersonaBorders`, `PersonaMotion`, `LocalPersonaReducedMotion` (`rememberSystemReducedMotion` Android/non-Android actuals), and `PersonaTheme`.
- [x] Implement `PersonaText` (`BasicText`) and `PersonaIcon` (tint-aware vector/painter).
- [x] Implement `CutoutSpec`, `PersonaCutouts`, `PersonaJitter` (seeded deterministic variance), `PopOutClipShape`, and parametric `Shape` implementations (`SlantedCutoutShape`, `ParallelogramShape`, `NotchedRibbonShape`, `SpeechBubbleShape`) using fixed-`Dp` clamped edge offsets + safe-inset math.
- [x] Implement `PersonaSurface` & `Modifier.personaSurface` (hard zero-blur offset polygon shadow, `Uniform` and `Layered` asymmetric polygon borders, clipped fill, auto safe content insets, `LocalPersonaContentColor`, strictly cached in `drawWithCache`).
- [x] Implement `PersonaIndication` (`IndicationNodeFactory` + `Modifier.Node` for press flash, recoil, and desktop hover/focus framing) and `PersonaMotion` (`SafeEaseOutBack`, dual-axis pop specs, `durationScale`).
- [x] Implement `drawWithCache`-backed `Modifier.halftoneOverlay` (KMP-safe Ben-Day dot tile), `PersonaBackdrop` (`CrimsonBurst`, `NoirShards`, `SlashDiagonal`, `HighlightBurst`, `Custom`), and pure-Compose `parsePersonaSvgPath` utility.

**Exit Gate:**
- [x] Unit tests (`PersonaContrastTest`, `CutoutGeometryTest`) pass on Desktop and Android Host verifying `CutoutSpec` safe-inset calculations, offset clamping, RTL mirroring, deterministic `PersonaJitter`, `SafeEaseOutBack`, and WCAG ≥4.5:1 contrast across all 3 built-in palettes.
- [x] Multi-palette & multi-form-factor previews (`PersonaCoreShowcase` + `PersonaTypographySpecimen`) cover all shapes, uniform & layered borders, halftones, backdrops, and pop-out clip at `360dp`, `1.5x` font scale, and `900dp`.
- [x] Compose compiler stability report on `:persona-ui:core` confirms **100% (10/10) skippable** restartable composables and **100% stable** public classes.

---

## Phase 2 — Screen Chrome, Navigation & Slanted Layouts (`:persona-ui:components`) *(Done)*

**Milestone:** Pixel-faithful reproduction of **Reference Screen 4 (*More*)** across all 3 built-in palettes.

- [x] Implement `PersonaSlantedColumn` (`MeasurePolicy` computing tight, uniform diagonal black gutters between slanted children with RTL-aware interlock math).
- [x] Implement `PersonaScaffold` with edge-to-edge `WindowInsets`, full-bleed `PersonaBackdrop`, and adaptive bottom-bar / rail slot coordination.
- [x] Implement `PersonaTitleRibbon`, `PersonaTopBar`, `PersonaHeroHeader` (with bleeding right-aligned `PopOutClipShape` illustration slot), and `PersonaSectionRibbon` (`PaperOnDark` & `DarkBordered`).
- [x] Implement `PersonaBottomBar` (angled black base, white top bevel, raised draw-phase spring-animated `accentPrimary` skewed active tab tile) and `PersonaNavigationRail` (wide-screen companion).
- [x] Implement `PersonaCard`, `PersonaListPanel` / `PersonaListRow` / `PersonaSlantedDivider`, `PersonaMenuDeck` / `PersonaMenuTile` (with tactile press color inversion), `PersonaPopOutAvatar` / `PersonaAvatarCluster` (2-pass overlapping draw), `Modifier.personaConnectingSpine`, and `PersonaSloganBanner`.
- [x] Assemble **Reference Screen 4 (*More*)** (`PersonaMoreScreenShowcase`) and secondary chrome/list catalog (`PersonaChromeAndListsShowcase`) in `:persona-ui:gallery` using original pure-Compose vector icons, comic bust, and skyline artwork.

**Exit Gate:**
- [x] Unit tests (`PersonaSlantedColumnMathTest`, `PersonaConnectingSpineMathTest`) pass on Desktop and Android Host; multiplatform builds (Android, Desktop, iOS Arm64 & Simulator) and `:detektCheck` pass; Compose stability confirms **100% skippable** composables and **0 unstable** classes in `:persona-ui:components`.
- [x] Visual parity & golden regression verified for `PersonaMoreScreenShowcase` across all 3 palettes, `1.5x` font scale, and `900dp` wide layout.

---

## Phase 3 — Interactive Controls, Badges & App-Completeness Inputs (`:persona-ui:components`) *(Done)*

**Goal:** Deliver every interactive control from the reference screens plus the core form controls needed for real apps.

- [x] Implement reference controls:
  - `PersonaButton` (`Primary`, `Secondary`, `Paper`, `OutlineDark`, `Danger`, optional leading icon & signature trailing directional chevron `>`)
  - `PersonaIconButton` (`Ghost`, `PaperPlate`, `AccentPlate`, `DarkPlate`, `>= 48.dp` min target)
  - `PersonaSegmentedControl` (skewed paper strip with draw-phase spring-animated taller active `accentPrimary` parallelogram)
  - `PersonaIconBadge` (`Circular` & `SkewedSticker`)
  - `PersonaDeltaBadge` (decoupled direction & tone) & `PersonaWarningTriangle` / `PersonaStatusTag`
  - `PersonaDialogueCallout` (custom overlap `Layout` + 4-layer painter's algorithm jagged comic stem + backing shard + optional dual-axis stem-pivoted pop reveal)
- [x] Implement completeness form controls:
  - `PersonaTextField` (modern Foundation `BasicTextField(TextFieldState)` with angled top label ribbon, focus/error border snap, custom selection colors)
  - `PersonaSwitch`, `PersonaCheckbox`, `PersonaRadioButton` (`>= 48.dp` targets + `Role` semantics)
  - `PersonaSlider` (skewed track, diamond thumb, keyboard Left/Right step support, optional notched comic value tooltip)
  - `PersonaChip`
- [x] Add `PersonaControlsShowcase` in `:persona-ui:gallery` covering every control across all 3 palettes, `1.5x` font scale, and `900dp` wide width.

**Exit Gate:**
- [x] Unit tests (`PersonaControlsMathTest`) pass on Desktop and Android Host; multiplatform builds (Android, Desktop, iOS Arm64 & Simulator) and `:detektCheck` pass; Compose stability confirms **39 / 39 (100%) skippable** composables and **0 unstable** classes in `:persona-ui:components`.
- [ ] Manual visual & interactive review of `PersonaControlsShowcase` in Android Studio's Preview pane across all 3 palettes and `1.5x` font scale.

---

## Phase 4 — Dedicated Data Visualizations & Financial Cards (`:persona-ui:charts`) *(Done)*

**Milestone:** Pixel-faithful reproduction of **Reference Screens 1 (*My Finances*), 2 (*Spending*), and 3 (*Budget*)** in `:persona-ui:gallery`.

- [x] Implement `PersonaProgressBar` (skewed gauge supporting normal fill, category colors, and `>100%` overflow danger treatment), `PersonaProgressBarWithSummary`, and `PersonaBudgetRow`.
- [x] Implement `PersonaAccentHeroCard` (*Monthly Budget $3,000*), `PersonaSplitStatRow`, and `PersonaStatTile` in `:persona-ui:components`.
- [x] Implement `PersonaSparkline` (sharp angular polyline + vertical gradient fill + trace-in animation) and `PersonaHeroMetricCard`.
- [x] Implement `PersonaLineChart` (dark plot grid, Y/X axes, angular white polyline, dark gradient fill, crimson nodes, tap & horizontal drag scrubbing, and floating `PersonaChartTooltip` with bottom pointer notch).
- [x] Implement `PersonaPieChart` (thick ink-outlined comic slices, optional donut hole, tap-to-select slice pop-out) and synced `PersonaChartLegend`.
- [x] Assemble **Reference Screens 1, 2, and 3** (`PersonaFinanceScreensShowcase`) in `:gallery` (zero Material 3 imports, zero third-party charting dependencies).

**Exit Gate:**
- [x] Pure Kotlin unit tests (`PersonaChartMathTest`) pass on Desktop and Android Host covering overflow clamping, sparkline edge cases, line chart bounds/ticks/projection/nearest-node hit-testing, and pie sweep normalization + 4-quadrant/donut hit-testing; multiplatform builds (Android, Desktop, iOS Arm64 & Simulator), `:detektCheck`, zero-`material3` POM check, and Compose stability (**`:charts` 9/9**, **`:components` 42/42**, 0 unstable classes) all pass.
- [x] Visual verification of all 4 reference screens (`PersonaFinanceScreensShowcase` + `PersonaMoreScreenShowcase`) across `PhantomCrimson`, `VelvetBlue`, and `MidnightYellow` (verified via headless Skia golden renders in `:gallery:desktopTest`).

---

## Phase 5 — Overlays, Async States & Kinetic Transitions (`:persona-ui:components`) *(Done)*

**Goal:** Complete the application lifecycle surface area so real apps never fall back to Material 3 dialogs, sheets, or spinners.

- [x] Implement `PersonaDialog`, `PersonaPopupMenu` / `PersonaPopupMenuItem` (layered angled dropdown), `PersonaBottomSheet` (slanted top edge + swipe-down drag-to-dismiss + Back/Escape + scrim), and `PersonaSnackbar` / `PersonaSnackbarHost` / `PersonaSnackbarHostState`.
- [x] Implement `PersonaLoadingIndicator` (`KineticStar` + `SteppedBubbles` variants) and `PersonaSkeleton` / `PersonaSkeletonCard` (diagonal shimmer clipped to any `CutoutSpec`).
- [x] Implement `PersonaStateBanner` (`Empty`, `Error`, `Offline` states composing `PersonaDialogueCallout` + `PersonaButton`) and zero-GC object-pooled `PersonaParticleField` (`GeometricShards`, `ComicStars`, `SakuraPetals`, `WinterFlakes`) gated by `LocalPersonaReducedMotion`.
- [x] Add opt-in `Modifier.Node`-based `Modifier.personaCutIn` and `Modifier.personaDualAxisPop` entrance modifiers reading state inside `placeWithLayer` and honoring `LocalPersonaReducedMotion`.
- [x] Add interactive `PersonaOverlaysAndStatesShowcase` in `:persona-ui:gallery` with live Reduced Motion toggle across all 3 palettes.

**Exit Gate:**
- [x] Unit tests (`ParticleFieldEngineTest`, `PersonaOverlayLogicTest`) pass on Desktop and Android Host verifying zero-GC pool capacity conservation, bottom-sheet dismiss threshold/flick math, and coroutine-serialized snackbar queueing; multiplatform builds (Android, Desktop, iOS Arm64 & Simulator), `:detektCheck`, and Compose stability (**75 / 75 = 100% skippable** across `:core`, `:components`, `:charts`) all pass.
- [ ] Manual interactive check of `PersonaOverlaysAndStatesShowcase` in Android Studio Preview / Interactive Mode (dialog/sheet presentation, swipe dismiss, popup menu, snackbar trigger, and reduced-motion toggle).

---

## Phase 6 — Hardening, Automated Visual Regression & Publishing *(Done)*

**Goal:** Lock API quality, visual stability, and Maven publishing readiness.

- [x] Add automated headless Skia screenshot/golden regression suite (`PersonaGoldenHarness` + `PersonaVisualRegressionTest` — 12 goldens covering all 4 reference screens, all 3 palettes, `900dp` adaptive tablet/desktop rail, `1.5x` font scale, interactive controls, async states, `PersonaDialog`, and `PersonaBottomSheet`).
- [x] Run full Compose stability analysis across `:persona-ui:core`, `:persona-ui:components`, and `:persona-ui:charts` — **75 / 75 (100%) skippable composables**, **0 unstable public classes**.
- [x] Run `:detektCheck` and KMP compilation + tests across Android Host, Desktop JVM, and iOS Simulator Arm64 (`allTests` + `assemble`: 87 test executions, 0 failures). *(Note: AGP 9 `com.android.kotlin.multiplatform.library` does not register a standalone Android Lint task without `com.android.lint`.)*
- [x] Complete 100% KDoc coverage across all public APIs (`:core`, `:components`, `:charts`) and add module READMEs with Maven coordinates and usage snippets (`persona-ui/README.md`, `core/README.md`, `components/README.md`, `charts/README.md`).
- [x] Verify Maven Local publishing (`publishToMavenLocal`) for `be.kichi:persona-ui-core:0.1.0`, `be.kichi:persona-ui-components:0.1.0`, and `be.kichi:persona-ui-charts:0.1.0` across all 15 KMP publications (`.aar`, `.jar`, `.klib`, `.module`, `.pom`), verifying bundled SIL OFL fonts and zero `material3` dependencies.
- [x] Ship standalone runnable Android interactive gallery (`:persona-ui:gallery-android`) and fix `./scripts/analyze-compose-stability.sh` to cover all Compose-enabled modules.

---

# v2 Roadmap — Authentic P5R Edition (Phases 7 → 10)

Guided by Masayoshi Sudo's *Persona 5* UI philosophy (Famitsu / CEDEC), v2 adds ransom-note lettering, organic broken-edge geometry, zine collage backdrops, stepped-cadence selection slashes, radial command menus, RPG telemetry HUDs, theatrical screen wipes, and pluggable tactile/audio feedback — strictly Foundation-only and backwards-compatible with v1.

---

## Phase 7 — Punk-Zine Typography, Organic Shapes, Collage Backdrops & Stepped Selection (`:persona-ui:core`) *(Done)*

**Goal:** Expand `:persona-ui:core` from slanted quadrilaterals into the full Persona 5 punk-zine graphic engine.

- [x] Implement `PersonaRansomText` (`RansomStyle.Headline`, `RansomStyle.InvertedAccent`, `RansomStyle.CommandHighlight`, `RansomStyle.Impact`) with deterministic seeded per-character tilt/offset/scale/inversion and clean merged accessibility semantics (`contentDescription`).
- [x] Implement organic non-quad shapes: `PersonaStarburstShape`, `PersonaSteppedPanelShape`, and `PersonaSweepRibbonShape` (with deterministic math and RTL support).
- [x] Upgrade `PersonaBackdrop` with `PersonaBackdropPreset.StarSpiral` (concentric nested monochrome star zine pattern), optional tilted low-contrast background `watermarkText` (plus `PersonaScaffold.backdropWatermark`), and deterministic `Modifier.personaInkSplatter`.
- [x] Implement `Modifier.personaSelectionSlash` (`Modifier.Node` / `DrawModifierNode`) drawing dual colliding skewed accent shards oscillating at a crisp stepped ~12fps punk-zine cadence (automatically frozen under `LocalPersonaReducedMotion`).
- [x] Add Phase 7 visual showcase (`PersonaP5CoreShowcase`) and pure-Kotlin geometry/determinism unit tests (`PersonaP5CoreTest`) in `:persona-ui:core` + golden regression tests (`p5_core_collage_crimson`, `p5_core_collage_velvet_blue`) in `:persona-ui:gallery`.

**Exit Gate:**
- [x] Unit tests pass on Desktop, Android Host, and iOS Simulator (`15` core tests × 3 targets) verifying starburst vertex bounds, stepped panel RTL mirroring, deterministic ransom glyph assignment, splatter seed stability, and stepped selection slash frames.
- [x] Phase 7 golden PNGs visually inspected and verified passing alongside all 12 v1 goldens (`14 / 14` goldens), `./scripts/analyze-compose-stability.sh` confirms **131 / 131 (100%) skippable composables** (`0` unstable public classes), and `:detektCheck` passes.

---

## Phase 8 — Signature P5R Interactive Components & Telemetry HUD (`:persona-ui:components` & `:persona-ui:charts`) *(Done)*

**Goal:** Ship the unmistakable Persona 5 interactive hubs, badges, stamps, and RPG-grade telemetry gauges.

- [x] Implement `PersonaCommandMenu` (angled fan-out / staggered action menu with crimson laser-beam connector lines, keycap icons, ransom-highlighted active labels via `PersonaRansomText`, active `personaSelectionSlash`, and tilted subtitles).
- [x] Implement `PersonaStampBadge` (distressed rubber-stamp frame like `LEADER`), `PersonaStarburstBadge` (spiky `RANK 3 MAX` explosion badge), `PersonaKeycapPrompt` + `PersonaActionHintBar` (sticker-outlined footer prompts), and `PersonaModifierChip` (`ATK ↓` / `DEF ↑` directional chips).
- [x] Implement `PersonaSteppedStatCard` (cascading multi-tier header + `PersonaSteppedPanelShape` stat block) in `:persona-ui:components`.
- [x] Implement `PersonaTelemetryGauge` & `PersonaDualTelemetryStrip` (neon dual-tone skewed gauges with dimmed leading-zero slanted tabular numerals like `HP 068 / SP 030`) in `:persona-ui:charts`.
- [x] Add pure-Kotlin layout/formatting unit tests (`PersonaP5ComponentsTest`, `PersonaTelemetryGaugeTest`) and Gallery showcase (`PersonaP5HudShowcase`) + golden visual regression tests (`p5_hud_components_crimson`, `p5_hud_components_midnight_yellow`).

**Exit Gate:**
- [x] All KMP tests (`Desktop`, `Android Host`, `iOS Simulator`), all `16 / 16` golden diffs, **147 / 147 (100%) Compose skippability** (`0` unstable public classes), multiplatform builds, and `:detektCheck` pass.

---

## Phase 9 — Physical Screen Wipes, Theatrical Cut-Ins & Tactile/Audio Rhythm (`:persona-ui:core` & `:persona-ui:components`) *(Done)*

**Goal:** Bring Sudo's rhythmic motion and tactile feedback philosophy to screen navigation and celebratory moments.

- [x] Implement `LocalPersonaFeedback` and `PersonaFeedbackController` (`Select`, `Confirm`, `Cancel`, `TabSlash`, `Impact`) with crisp native Android haptic defaults (`androidMain`), KMP `LocalHapticFeedback` fallback (`nonAndroidMain`), and an open `onSoundEvent` callback for custom crunchy SFX.
- [x] Implement `PersonaTransitionHost` & `PersonaWipeOverlay` supporting `DiagonalSlashWipe`, `StarBurstWipe`, and `PaperCutSlide` screen/tab wipes (automatically degrading to instant swap under `LocalPersonaReducedMotion`).
- [x] Implement `PersonaImpactCallout` (`1 MORE!`-style theatrical ransom starburst overlay with radiating speed lines and auto-dismiss) and `PersonaCutInBanner` (dramatic horizontal diagonal eye-slash cut-in strip with halftone wash and portrait slot).
- [x] Add state/geometry unit tests (`PersonaTransitionAndFeedbackTest`), interactive showcase (`PersonaP5MotionShowcase`), and golden verification renders (`p5_theatrical_overlays_crimson`, `p5_screen_wipe_mid_slash_crimson`).

**Exit Gate:**
- [x] All KMP tests (`Desktop`, `Android Host`, `iOS Simulator`), all `18 / 18` golden verifications, **156 / 156 (100%) Compose skippability** (`0` unstable public classes), multiplatform builds, and `:detektCheck` pass.

---

## Phase 10 — Interactive Gallery v2 Upgrade, P5R Showcase Hub & Hardening (`:persona-ui:gallery` & `:persona-ui:gallery-android`) *(Done)*

**Goal:** Showcase the full v2 P5R experience live on Android while keeping every v1 reference screen and published artifact rock-solid.

- [x] Upgrade `PersonaGalleryApp` with live `PersonaTransitionHost` screen/tab wipes (`DiagonalSlashWipe`, `StarBurstWipe`, `PaperCutSlide` selectable in Theme Lab), `LocalPersonaFeedback` haptics, celebratory `PersonaImpactCallout` (`GOAL MET`) when budget moves under cap, and a `Core / P5 Collage / Type` segmented switcher in Core Engine.
- [x] Add an interactive **P5R Battle & HUD Hub** (`PersonaP5InteractiveHubScreen`) in `PersonaGalleryApp` featuring a live `PersonaCommandMenu` (`PERSONA` -8 SP, `BATON PASS` + Cut-In, `ITEM` +45 HP, `GUARD` +15 SP, `ATTACK` -> `1 MORE!`), tappable `PersonaModifierChip`s, `PersonaSteppedStatCard` + live `PersonaDualTelemetryStrip`, `PersonaStarburstBadge` + `PersonaStampBadge`, working `PersonaActionHintBar`, and `StarSpiral` + giant watermark backdrop.
- [x] Polish `PersonaP5MotionShowcase` to bundle `(cardNumber, style)` inside `PersonaTransitionHost`'s `targetState` (clean midpoint swap) and expose Back navigation.
- [x] Verify all `19 / 19` goldens (`12` v1 + `7` v2), `135 / 135` KMP test executions (Desktop, Android Host, iOS Simulator), `./scripts/analyze-compose-stability.sh` (**100% skippable**), `:gallery-android:assembleDebug`, `:gallery-android:lintDebug`, `:detektCheck`, and `publishToMavenLocal` (`15` publications, `0` `material3` dependencies, `5` bundled OFL fonts).

---

## Phase 11 — Component Library Expansion, Standalone Repo & Desktop Showcase *(Done)*

**Goal:** Expand the Foundation-only component catalog for real-world data & productivity apps, extract `persona-ui` into a standalone repository with Desktop JVM & Android launchers, and polish wide-screen layouts + visual documentation.

- [x] Extract production app building blocks into `:components` & `:core`: `PersonaBackdrop.statusBarScrim`, `PersonaDialogCard`, `PersonaInlineBanner`, `PersonaActionPlate`, `PersonaSheetHeader`, `PersonaSelectableOptionCard`, `PersonaPaletteSwatchStrip`, `PersonaStarburstSticker`, `PersonaCollapsibleSectionHeader`, `PersonaSettingRow`, `PersonaToggleRow`, `PersonaPinField`, and `PersonaNumericKeypad`.
- [x] Ship **Batch A** inputs & actions: `PersonaNumberStepper`, `PersonaFab` / `PersonaExtendedFab` (+ `PersonaScaffold` FAB slot), `PersonaSearchBar`, and `PersonaDropdownField`.
- [x] Ship **Batch B** navigation & disclosure: `PersonaTabRow` / `PersonaScrollableTabRow`, `PersonaStepIndicator`, `PersonaAccordion`, and `PersonaTooltipBox` / `PersonaTooltipBubble`.
- [x] Ship **Batch C** data display: `PersonaBarChart` (`:charts`, grouped vertical & ranked horizontal), pure-KMP `PersonaCalendarDatePicker`, and sortable `PersonaDataTable`.
- [x] Reorganize `PersonaGalleryApp` into 4 clear tabs (**Catalog** with live search, **Demos**, **P5R**, **Theme**), add standalone `:gallery-desktop` JVM launcher, and make wide desktop layouts adaptive (2-pane P5R Battle HUD, `PersonaCommandMenu.maxItemWidth`, centered readable showcase columns).
- [x] Add reproducible Compose Skia README media & animated motion GIF generator (`PersonaMediaGeneratorTest`), replace third-party reference images with 100% original Compose-rendered assets in `docs/media/`, and verify **24 / 24** headless Skia goldens, **100% Compose skippability**, and green Linux + macOS CI.
