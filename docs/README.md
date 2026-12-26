# Persona UI — Architecture & Design Overview

> [!NOTE]
> **Status:** Complete Foundation-only Compose Multiplatform showcase (**Android**, **Desktop JVM**, **iOS**, **Web WasmJs**) covering v1 Reference Screens, v2 Authentic P5R Collage/Command/Wipe Engine, expanded app & data-display components (Batch A/B/C), interactive Android, Desktop & Web galleries, and **24 headless Skia visual regression goldens**.

![Persona UI Hero Banner](./media/hero-banner.png)

---

## Documentation Index

| Document | Purpose |
|---|---|
| [DESIGN_SYSTEM.md](./DESIGN_SYSTEM.md) | Visual DNA, multi-palette semantic token system, parametric slanted geometry, Ben-Day halftone & shard backdrops, typography, kinetic motion, and Compose engineering invariants |
| [COMPONENTS.md](./COMPONENTS.md) | Complete Tier 0–6 component catalog (reference screens, P5R signature kit, data visualizations, and app-completeness controls) plus screen-to-component traceability |
| [ROADMAP.md](./ROADMAP.md) | Phased implementation history (Phases 0–11), visual milestones, and verification gates |
| [PRIOR_ART_PERSONA_IM.md](./PRIOR_ART_PERSONA_IM.md) | Technical takeaways & pitfalls extracted from studying [`chris-horner/persona-im`](https://github.com/chris-horner/persona-im) (layered polygons, pop-out clipping, 4-layer speech bubbles, pooled particles, choreography) |

---

## 1. Why Build on Compose Foundation Instead of Skinning Material 3?

A comic/zine Persona-inspired visual language is structurally incompatible with Material 3's defaults:

| Dimension | Material 3 Assumption | Persona UI Identity |
|---|---|---|
| **Geometry** | Orthogonal boxes with uniform `RoundedCornerShape` radii | Asymmetric trapezoids, slanted ribbons, skewed parallelograms, jagged starbursts, stepped panels |
| **Elevation & Depth** | Soft Gaussian drop shadows + tonal surface ladder (`surfaceContainerLow..Highest`) | Zero-blur **hard offset polygon shadows**, thick comic ink borders (`2–4dp`), flat high-contrast cutouts |
| **Color Hierarchy** | Subtle tonal palettes derived from a single seed | Extreme print contrast: Pitch Black void, Paper White slabs, vivid brand accents (Crimson / Blue / Yellow) |
| **Backgrounds** | Flat canvas or subtle gradients | Multi-layered **shattered diagonal shards**, **Ben-Day halftone dot screens**, `StarSpiral` zine bursts, diagonal watermarks, and corner ink splatter |
| **Typography** | Orthogonal geometric sans-serif hierarchy | Heavy condensed display ribbons tilted with their container, ransom-note per-character cutouts, bold tabular numerals |
| **Tactile Feedback** | Circular bounded/unbounded `ripple()` | Snappy press-skew/recoil, instant ink color inversion, stepped selection slashes, offset-shadow collapse |
| **Layout Rhythm** | Uniform vertical margins on aligned edges | Interlocking **alternating-angle panels** where the dark canvas forms tight diagonal comic gutters |

### Why Wrapping Material 3 Fails in Practice
Trying to override Material 3 (`Card`, `Button`, `NavigationBar`, `LinearProgressIndicator`, `TopAppBar`, `MaterialTheme`) introduces persistent friction:
1. **Broken clipping & shadow bounds**: Material `Surface`/`Card` elevation shadows cannot render hard zero-blur offset polygon silhouettes and clip active elements that intentionally break container bounds (such as the raised active segment or popped-up bottom navigation tile).
2. **Fighting hidden defaults**: Circular ripples, hardcoded M3 padding/min-heights, tonal elevation overlays, and implicit `LocalContentColor` / `LocalTextStyle` leakage from `MaterialTheme`.
3. **Unnecessary transitive weight**: A pure Foundation showcase stays lean, deterministic across Skia targets, and completely free of `material3` dependencies.

---

## 2. Locked Architectural Decisions

| # | Area | Decision | Rationale |
|---|---|---|---|
| **1** | **Platforms** | **Compose Multiplatform** (**Android**, **Desktop JVM**, **iOS Arm64 & Simulator**) | Sticking strictly to Compose Multiplatform `runtime`/`foundation`/`ui`/`animation` + Compose Resources (no Android-only `android.graphics.*` or `RuntimeShader` hard requirements) makes every visual primitive portable across all targets. |
| **2** | **Styling Architecture** | **Classic stable Foundation design system** (`PersonaTheme` + `CompositionLocal` + `@Immutable` tokens + `*Defaults` objects + `Modifier.personaSurface`) | 100% stable across Compose versions and KMP targets; avoids experimental API churn. |
| **3** | **Charts Ownership** | **Dedicated `:charts` module** with **zero third-party charting dependencies** | Keeps visualizations tightly integrated with `PersonaTheme`, `CutoutSpec`, tabular typography, and comic ink outlines. |
| **4** | **Theming & Palettes** | **Multi-palette from Day 1** | Semantic color roles power built-in WCAG AA presets (**Phantom Crimson** default, **Velvet Blue**, **Midnight Yellow**) plus an open `PersonaColors` constructor for custom themes. |
| **5** | **Zero Material 3 Policy** | **Strictly Foundation-only across every module** (`:core`, `:components`, `:charts`, `:gallery`, `:gallery-android`, `:gallery-desktop`) | Even dialogs, bottom sheets, dropdowns, snackbars, tooltips, calendars, and data tables are built cleanly on Compose Foundation primitives without dragging `material3` into the classpath. |

---

## 3. Module Architecture

```mermaid
flowchart TD
    Core[":core<br/>Multi-Palette Tokens, Fonts, Ransom Text,<br/>Shapes, Surface, Halftone, Backdrop, Motion"]
    Components[":components<br/>Chrome, Nav, Tabs, Stepper, Accordion, DataTable,<br/>Calendar, Cards, Controls, Inputs, CommandMenu, Overlays"]
    Charts[":charts<br/>ProgressBar, TelemetryGauge, Sparkline,<br/>LineChart, PieChart, BarChart"]
    Gallery[":gallery<br/>Shared KMP PersonaGalleryApp + 24 Skia Goldens"]
    GalleryAndroid[":gallery-android<br/>Android Launcher APK"]
    GalleryDesktop[":gallery-desktop<br/>Desktop JVM Launcher"]
    GalleryWeb[":gallery-web<br/>Web (WasmJs) GitHub Pages Demo"]

    Components --> Core
    Charts --> Core
    Gallery --> Components
    Gallery --> Charts
    GalleryAndroid --> Gallery
    GalleryDesktop --> Gallery
    GalleryWeb --> Gallery
```

### Module Breakdown
- **`:core`** — Design tokens, palettes, bundled SIL OFL fonts, `PersonaRansomText`, slanted & organic shapes, `PersonaSurface`, halftone/backdrop/splatter/particle engine, `PersonaText`, `PersonaIcon`, `PersonaIndication`, `personaSelectionSlash`, and `LocalPersonaFeedback`.
- **`:components`** — Screen chrome, navigation, tabs, step indicator, accordions, tooltips, slanted layouts, cards, data tables, interactive controls, FABs, search bar, dropdowns, number stepper, pure-KMP calendar date picker, PIN keypad, P5R command menu & badges, theatrical cut-ins & screen wipes, dialogs, bottom sheets, snackbars, and async states (transitively exposes `:core` via `api`).
- **`:charts`** — Persona-styled data visualizations (`PersonaProgressBar`, `PersonaTelemetryGauge` / `PersonaDualTelemetryStrip`, `PersonaSparkline`, `PersonaLineChart`, `PersonaPieChart`, `PersonaBarChart`, legends, notched tooltips).
- **`:gallery`** — Shared KMP interactive `PersonaGalleryApp`, reference screens, 24 automated headless Skia visual regression goldens, and the reproducible `docs/media/` PNG & animated GIF generator.
- **`:gallery-android`** — Standalone runnable Android launcher APK (`com.example.personaui.gallery`).
- **`:gallery-desktop`** — Standalone runnable Compose Desktop JVM gallery (`./gradlew :gallery-desktop:run`).
- **`:gallery-web`** — Standalone Compose for Web (WasmJs) interactive gallery published via GitHub Pages.
