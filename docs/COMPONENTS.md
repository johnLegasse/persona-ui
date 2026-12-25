# Persona UI — Complete Component Catalog

This catalog defines every component required to build both the **4 reference screens** (*My Finances*, *Spending*, *Budget*, *More*) and **real-world interactive applications** using `persona-ui`.

**Origin Tags:**
- **`Ref S1`** — *My Finances* (Dashboard)
- **`Ref S2`** — *Spending* (Analytics)
- **`Ref S3`** — *Budget* (Targets & Progress)
- **`Ref S4`** — *More* (Menu & Settings)
- **`Completeness`** — Not shown in the 4 static mockups, but essential for any complete app UI library

---

## Tier 0 — Foundation Primitives (`:persona-ui:core`)

| Component / Primitive | Origin | Module | Description & Key API Highlights |
|---|---|---|---|
| `PersonaTheme` | Core | `:core` | Root theme composable providing `PersonaColors`, `PersonaTypography`, `PersonaShapes`, `PersonaSpacing`, `PersonaBorders`, `PersonaMotion`, `LocalPersonaReducedMotion`, and `LocalIndication`. Access via `PersonaTheme.colors`, etc. |
| `PersonaPalettes` | Core | `:core` | Built-in multi-palette presets: `PhantomCrimson` (default), `VelvetBlue`, `MidnightYellow`. |
| `PersonaText` | Core | `:core` | `BasicText`-backed text component reading `LocalPersonaTextStyle` & `LocalPersonaContentColor`, with optional `tabularNumbers: Boolean` helper. |
| `PersonaIcon` | Core | `:core` | `ImageVector` / `Painter` icon renderer tinted via `LocalPersonaContentColor` (no Material dependency). |
| `CutoutSpec` & `SlantedCutoutShape` | Core | `:core` | Fixed-`Dp` offset polygon `Shape` engine (trapezoids, slanted rectangles, parallelograms, notched ribbons, speech bubbles, `PopOutClipShape`) with built-in safe-inset math & `PersonaJitter` seeded variance. |
| `PersonaSurface` | Core | `:core` | Atomic building block: hard zero-blur offset polygon shadow + clipped fill + optional `HalftoneSpec` + `Uniform` or `Layered` asymmetric polygon borders + automatic safe content insets + `LocalPersonaContentColor` propagation. |
| `PersonaIndication` | Core | `:core` | Custom `IndicationNodeFactory` implementing press-flash, shadow-snap recoil, and keyboard/desktop hover-focus framing. |
| `Modifier.halftoneOverlay` | Ref S1–S4 | `:core` | Cached `drawWithCache` procedural Ben-Day dot pattern modifier (`HalftoneSpec`). |
| `PersonaBackdrop` & `PersonaParticleField` | Ref S1–S4 / Prior Art | `:core` | Full-bleed shattered diagonal shard & halftone canvas (`CrimsonBurst`, `NoirShards`, `SlashDiagonal`, `HighlightBurst`, or custom shards), plus an optional zero-GC object-pooled SVG `PersonaParticleField` overlay gated by `LocalPersonaReducedMotion`. |

---

## Tier 1 — Screen Chrome & Navigation (`:persona-ui:components`)

| Component | Origin | Description & Key API Highlights |
|---|---|---|
| `PersonaScaffold` | Ref S1–S4 | Edge-to-edge screen container coordinating full-bleed `PersonaBackdrop`, `topBar`, `bottomBar` (or adaptive side rail), `snackbarHost`, and `WindowInsets` safe padding. |
| `PersonaTitleRibbon` | Ref S1–S4 | Bold tilted `surfacePaper` trapezoid banner with thick `ink` border (`My Finances`, `Spending`, `Budget`, `More`). Supports subtle angle direction and optional single-character/word highlight. |
| `PersonaTopBar` | Ref S2, S3 | Navigation header with centered `PersonaTitleRibbon`, optional leading navigation action (`←`), and optional trailing action slot (e.g., filter sliders). |
| `PersonaHeroHeader` | Ref S1, S4 | Asymmetric top banner anchoring `PersonaTitleRibbon` on the start edge and an overlapping, bleeding **hero illustration / avatar slot** (`heroArt`) framed over an accent halftone burst on the end edge. |
| `PersonaBottomBar` | Ref S1, S4 | Pitch-black angled base bar with crisp white top bevel. **Active destination pops upward** out of the bar in an angled `accentPrimary` trapezoid tile with crisp white outline and spring-animated indicator transition. |
| `PersonaNavigationRail` | Completeness | Adaptive side-rail companion for wide/tablet/Desktop viewports using the same popped angled active tab tile language. |
| `PersonaSectionRibbon` | Ref S1–S3 | Compact slanted sticker-tape header glued onto the top edge of content groups. Two variants: `PaperOnDark` (*This Month*, *Top Categories*, *Categories*) and `DarkBordered` (*Recent Activity*). |

---

## Tier 2 — Slanted Layouts, Cards & Lists (`:persona-ui:components`)

| Component | Origin | Description & Key API Highlights |
|---|---|---|
| `PersonaSlantedColumn` | Ref S3, S4 | Custom `Layout` (`MeasurePolicy`) that stacks slanted children using their adjacent edge drops so the dark canvas forms **uniform diagonal comic gutters** with zero brittle negative-padding hacks. |
| `PersonaCard` | Ref S1–S4 | Versatile slanted container wrapping `PersonaSurface` with semantic tones (`Paper`, `AccentPrimary`, `AccentSecondary`, `Dark`) and `CutoutSpec` presets. |
| `PersonaSplitStatRow` & `PersonaStatTile` | Ref S1 | Two-up horizontal row of staggered trapezoid tiles (*Income* / *Expenses*) with opposing subtle tilts, aligned heights, label, bold tabular metric, and `PersonaDeltaBadge`. |
| `PersonaAccentHeroCard` | Ref S3 | High-impact `accentSecondary` (yellow/highlight) slanted banner card (*Monthly Budget — $3,000*) with label, hero tabular amount, and optional trailing inline action icon (e.g., edit pencil). |
| `PersonaListPanel` & `PersonaListRow` | Ref S1 | Continuous slanted `surfacePaper` slab separated internally by tilted hairline dividers (*Recent Activity*), with leading `PersonaIconBadge`, bold title, optional subtitle, and trailing tabular value + timestamp. |
| `PersonaMenuDeck` & `PersonaMenuTile` | Ref S4 | Stacked full-width alternating-tilt `surfacePaper` action strips (*Accounts*, *Goals*, *Reports*, *Notifications*, *Settings*) inside `PersonaSlantedColumn`, with chunky icon, bold title, subtitle, and tactile press inversion. |
| `PersonaDialogueCallout` | Ref S2 / Prior Art | Signature Persona comic speech callout: custom overlap `Layout` pairing a `mascot` / `PersonaPopOutAvatar` slot with a 4-layer painter's-algorithm jagged comic speech bubble (dynamic stem anchoring + dual-axis stem-pivoted pop animation). |
| `PersonaPopOutAvatar` & `PersonaAvatarCluster` | Ref S1, S4 / Prior Art | Layered 3-polygon slanted avatar frame where foreground artwork breaks above the top edge while clipping cleanly to the slanted bottom edge; `PersonaAvatarCluster` draws overlapping multi-participant portraits in 2 passes (all backings, then all frames/portraits). |
| `Modifier.personaConnectingSpine` | Prior Art | Optional jagged black connecting ribbon linking consecutive timeline/activity/chat rows with deterministic alternating horizontal shifts and animated draw progress (pure KMP Canvas, no `BlurMaskFilter`). |
| `PersonaSloganBanner` | Ref S4 | Angled `surfaceDark` box with crisp `borderOnDark` white outline (*"Plan smart. Live better."*) paired with an optional decorative silhouette/skyline artwork slot. |

---

## Tier 3 — Interactive Controls, Badges & Form Inputs (`:persona-ui:components`)

| Component | Origin | Description & Key API Highlights |
|---|---|---|
| `PersonaButton` | Ref S3 | Skewed parallelogram CTA (*Adjust Budget*) with contrast outline, hard offset shadow, optional leading icon, and optional signature trailing directional chevron (`>`). Variants: `Primary` (`accentPrimary`), `Secondary` (`accentSecondary`), `Paper`, `OutlineDark`, `Danger`. |
| `PersonaIconButton` | Ref S2, S3 | High-contrast icon button (back arrow, filter sliders, edit pencil) with guaranteed `48.dp` touch target and angular focus/press frame. |
| `PersonaSegmentedControl` | Ref S2 | Skewed horizontal selector strip (`1M / 3M / 6M / 1Y`). The selected `accentPrimary` parallelogram **smoothly animates position and rises taller** above the unselected strip bounds. |
| `PersonaIconBadge` | Ref S1, S3 | Color-blocked icon frame supporting `Circular` (Ref S1 *Recent Activity*) and `SkewedSticker` (Ref S3 *Categories*) shapes. |
| `PersonaDeltaBadge` | Ref S1 | Sharp triangular trend indicator (`▲ +12.5%`, `▲ +6.1%`, `▼ -3.2%`) using `positive`/`danger` semantic tones and tabular figures. |
| `PersonaAlertBadge` | Ref S3 | High-contrast warning glyph (`▲!`) and compact percentage/status pill (`104%`) for threshold/overflow states. |
| `PersonaTextField` | Completeness | Built on Foundation `BasicTextField` (`TextFieldState`) — slanted paper/dark container, tilted top label ribbon, `accentPrimary` cursor & selection highlight, helper/error message strip with alert shake. |
| `PersonaSwitch` | Completeness | Parallelogram track with thick ink outline and snapping angled/diamond thumb that flips fill to `accentPrimary` when checked. |
| `PersonaCheckbox` | Completeness | Slightly skewed square ink-bordered box with bold comic checkmark path animation. |
| `PersonaRadioButton` | Completeness | Angular diamond/rotated-square indicator with snappy inner `accentPrimary` fill. |
| `PersonaSlider` | Completeness | Skewed track bar with bold fill, sharp diamond/chevron thumb, and optional floating `PersonaChartTooltip` showing scrubbed value. |
| `PersonaChip` | Completeness | Compact slanted filter/choice tag toggling between `Paper`/`Dark` and `AccentPrimary` with crisp border inversion. |

---

## Tier 4 — Data Visualizations & Financial Widgets (`:persona-ui:charts`)

> Built from scratch inside `:charts` with **zero third-party charting dependencies**, consuming `:core` directly.

| Component | Origin | Description & Key API Highlights |
|---|---|---|
| `PersonaProgressBar` | Ref S3 | Skewed linear progress bar supporting standard `0f..1f` fills, custom series colors, and explicit **`>1f` overflow/danger mode** (shifts to `danger` fill with optional summary footer like `"$3,120.20 spent"` / `"104%"`). |
| `PersonaBudgetRow` | Ref S3 | Slanted category card combining `PersonaIconBadge`, category title, ratio readout (`$1,050 / $1,000`), inline `PersonaProgressBar`, and trailing `PersonaAlertBadge` when over limit. |
| `PersonaSparkline` | Ref S1 | Intentionally **angular jagged polyline** (sharp vertices, no soft Bezier smoothing) with translucent vertical fill wash underneath and animated trace-in reveal. |
| `PersonaHeroMetricCard` | Ref S1 | Asymmetric `surfacePaper` panel composing a title (`Total Balance`), `metricHero` tabular amount (`$4,320.50`), `PersonaDeltaBadge`, and trailing `PersonaSparkline`. |
| `PersonaLineChart` | Ref S2 | Dark canvas plot with subtle vertical gridlines, crisp Y/X axis ticks, angular white polyline, translucent dark gradient area fill, bold `accentPrimary` circular point markers, touch/pointer scrubbing, and animated floating `PersonaChartTooltip` (`$142.30`) with bottom pointer notch. |
| `PersonaPieChart` & `PersonaChartLegend` | Ref S2 | Thick ink-outlined pie (or optional donut) chart with vivid solid `chartSeries` slices, tap/hover slice pop-out, paired with an aligned colored-dot + label + right-aligned tabular percentage legend (`34%`, `28%`, `21%`, `17%`). |

---

## Tier 5 — Overlays, Feedback & Async States (`:persona-ui:components`)

| Component | Origin | Description & Key API Highlights |
|---|---|---|
| `PersonaDialog` | Completeness | Modal dialog with dark halftone scrim, diagonal cut-in entrance, overlapping `PersonaTitleRibbon`, body slot, and parallelogram action row. |
| `PersonaPopupMenu` | Completeness / Prior Art | Anchored `Popup` wrapped in a layered asymmetric polygon frame (inspired by `persona-im`'s `SeasonMenu`), with bold stacked action rows and keyboard/outside-tap dismissal. |
| `PersonaBottomSheet` | Completeness | Custom slanted top-edge sheet sliding up over a bold ink scrim (replaces rounded Material `ModalBottomSheet`), with swipe-to-dismiss gesture support. |
| `PersonaSnackbar` & `PersonaSnackbarHost` | Completeness | Angled ink-bordered notification ticker with semantic status stripe (`Info`, `Positive`, `Danger`) and optional slanted action button. |
| `PersonaLoadingIndicator` & `PersonaSkeleton` | Completeness / Prior Art | Kinetic diagonal-stripe ink shimmer clipped to any `CutoutSpec`, plus a bold geometric star/slash loader and a stepped organic comic dot-bubble indicator (inspired by `persona-im`'s `TypingIndicator`). |
| `PersonaStateBanner` | Completeness | Turnkey Empty / Error / Offline screen state composing `PersonaDialogueCallout` (with optional mascot slot) + retry `PersonaButton`. |

---

## Screen-to-Component Traceability Matrix

| Reference Screen | Composed From |
|---|---|
| **Screen 1 — My Finances** | `PersonaScaffold` + `PersonaBackdrop(CrimsonBurst)` + `PersonaHeroHeader` + `PersonaHeroMetricCard` (`PersonaSparkline` + `PersonaDeltaBadge`) + `PersonaSectionRibbon(PaperOnDark)` + `PersonaSplitStatRow` (`PersonaStatTile` ×2) + `PersonaSectionRibbon(DarkBordered)` + `PersonaListPanel` (`PersonaListRow` ×3 + `PersonaIconBadge(Circular)`) + `PersonaBottomBar` |
| **Screen 2 — Spending** | `PersonaScaffold` + `PersonaBackdrop(NoirShards)` + `PersonaTopBar` (`PersonaIconButton` ×2 + `PersonaTitleRibbon`) + `PersonaSegmentedControl` + `PersonaLineChart` (`PersonaChartTooltip`) + `PersonaSectionRibbon(PaperOnDark)` + `PersonaCard` (`PersonaPieChart` + `PersonaChartLegend`) + `PersonaDialogueCallout` |
| **Screen 3 — Budget** | `PersonaScaffold` + `PersonaBackdrop(SlashDiagonal)` + `PersonaTopBar` + `PersonaAccentHeroCard` + `PersonaProgressBar(overflow)` + `PersonaSectionRibbon(PaperOnDark)` + `PersonaSlantedColumn` (`PersonaBudgetRow` ×4 + `PersonaIconBadge(SkewedSticker)` + `PersonaAlertBadge`) + `PersonaButton(Primary, trailingChevron)` |
| **Screen 4 — More** | `PersonaScaffold` + `PersonaBackdrop(HighlightBurst)` + `PersonaHeroHeader` + `PersonaMenuDeck` (`PersonaSlantedColumn` + `PersonaMenuTile` ×5) + `PersonaSloganBanner` + `PersonaBottomBar` |

---

## Tier 6 — Authentic P5R Collage, Command & Theatrical Components *(v2 — Phases 7–9)*

**Origin Tags:** **`P5R Status`** (`p5r-status-hud.jpg`), **`P5R Command`** (`p5r-command-menu.jpg`), **`P5R Battle`** (`p5r-battle-pixie.jpg` / `p5r-battle-1more.jpg`), **`Sudo Interview`** (Famitsu / CEDEC).

| Component / Primitive | Origin | Module | Description & Key API Highlights |
|---|---|---|---|
| `PersonaRansomText` | P5R Battle / Command | `:core` | Deterministic per-character ransom-note cutout typography (`Headline`, `InvertedAccent`, `CommandHighlight`, `Impact`) with merged TalkBack semantics. |
| `PersonaStarburstShape`, `PersonaSteppedPanelShape`, `PersonaSweepRibbonShape` | P5R Status / Battle | `:core` | Organic non-quad silhouettes: spiky explosion polygons, multi-tier staircase panels, and curved-sweep dialogue ribbons. |
| `PersonaBackdropPreset.StarSpiral`, `watermarkText`, `Modifier.personaInkSplatter` | P5R Status / Command | `:core` | Concentric nested monochrome star-spiral zine backdrop, tilted low-contrast background watermark typography, and deterministic corner ink-splatter flecks. |
| `Modifier.personaSelectionSlash` | P5R Command / Battle | `:core` | Dual-layer colliding skewed accent shards oscillating at stepped ~12fps cut-out cadence on active/selected states (frozen under `LocalPersonaReducedMotion`). |
| `PersonaCommandMenu` | P5R Battle | `:components` | Iconic angled fan-out / staggered action menu with crimson laser-beam connector lines, keycap icons, ransom-highlighted active labels, and tilted subtitles. |
| `PersonaStampBadge` & `PersonaStarburstBadge` | P5R Status / Battle | `:components` | Distressed rubber-stamp frame (`LEADER`, `OVER CAP`) and spiky explosion rank/status badge (`RANK 3 MAX`). |
| `PersonaKeycapPrompt` & `PersonaActionHintBar` | P5R Battle / Command | `:components` | Sticker-cut white-outlined dark action hints (`Back`, `Confirm`, `Analyze`, `Rush`) for footers and keyboard/gamepad affordances. |
| `PersonaModifierChip` | P5R Battle | `:components` | Angled buff/debuff directional status chip (`ATK ↓`, `DEF ↑`, `AGI ↓`) with stacked vector chevrons. |
| `PersonaSteppedStatCard` | P5R Status | `:components` | Multi-tier cascading paper header + staircase-notched key-value telemetry card. |
| `PersonaTelemetryGauge` | P5R Status / Command | `:charts` | High-contrast neon-accented dual-stat gauge with dimmed leading-zero slanted tabular numerals (`068 / 593`). |
| `PersonaTransitionHost` | Sudo Interview | `:components` | Physical screen/tab switcher supporting `DiagonalSlashWipe`, `StarBurstWipe`, and `PaperCutSlide` wipes (honors `LocalPersonaReducedMotion`). |
| `PersonaImpactCallout` & `PersonaCutInBanner` | P5R Battle | `:components` | Theatrical full-impact ransom starburst overlay (`1 MORE!`, `GOAL MET!`) and horizontal eye-slash cut-in strip. |
| `LocalPersonaFeedback` | Sudo Interview | `:core` | Pluggable `PersonaFeedbackController` (`Select`, `Confirm`, `Cancel`, `TabSlash`, `Impact`) with Android haptic defaults and custom SFX hook. |
