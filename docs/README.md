# Persona Compose UI Library (`persona-ui`)

> [!NOTE]
> **Status:** v1 (Phases 0–6 + `:persona-ui:gallery-android`) and v2 (**Authentic P5R Edition — Phases 7–10**) complete, verified, and Maven Local publish-ready.

A standalone, publishable **Jetpack Compose / Compose Multiplatform** UI library delivering a bold, high-contrast comic/zine aesthetic inspired by the *Persona* game series — built **directly on Compose Foundation with zero Material 3 dependency**.

![Persona UI Reference Screens](./assets/reference-screens.jpg)

---

## Documentation Index

| Document | Purpose |
|---|---|
| [DESIGN_SYSTEM.md](./DESIGN_SYSTEM.md) | Visual DNA, multi-palette semantic token system, parametric slanted geometry, Ben-Day halftone & shard backdrops, typography, kinetic motion, and Compose engineering invariants |
| [COMPONENTS.md](./COMPONENTS.md) | Complete Tier 0–5 component catalog (both reference screens and app-completeness controls), API surface sketches, and screen-to-component traceability |
| [ROADMAP.md](./ROADMAP.md) | Phased implementation roadmap (v1 Phases 0–6 complete + v2 Authentic P5R Phases 7–10), visual milestones, verification gates, and publishing checklist |
| [PRIOR_ART_PERSONA_IM.md](./PRIOR_ART_PERSONA_IM.md) | Technical takeaways & pitfalls extracted from crawling [`chris-horner/persona-im`](https://github.com/chris-horner/persona-im) (layered polygons, pop-out clipping, 4-layer speech bubbles, pooled particles, choreography) |

---

## 1. The Need: Why Build a Custom Library Instead of Skinning Material 3?

The reference screens (*My Finances*, *Spending*, *Budget*, *More*) establish a visual language that is structurally incompatible with Material 3:

| Dimension | Material 3 Assumption | Persona UI Identity |
|---|---|---|
| **Geometry** | Orthogonal boxes with uniform `RoundedCornerShape` radii | Asymmetric trapezoids, slanted ribbons, skewed parallelograms, razor-sharp corners |
| **Elevation & Depth** | Soft Gaussian drop shadows + tonal surface ladder (`surfaceContainerLow..Highest`) | Zero-blur **hard offset polygon shadows**, thick comic ink borders (`2–4dp`), flat high-contrast cutouts |
| **Color Hierarchy** | Subtle tonal palettes derived from a single seed | Extreme print contrast: Pitch Black void, Paper White slabs, vivid brand accents (Crimson / Blue / Yellow) |
| **Backgrounds** | Flat canvas or subtle gradients | Multi-layered **shattered diagonal shards**, **Ben-Day halftone dot screens**, and optional silhouette vignettes |
| **Typography** | Orthogonal geometric sans-serif hierarchy | Heavy condensed display ribbons tilted with their container, bold tabular numerals, sticker-tape section labels |
| **Tactile Feedback** | Circular bounded/unbounded `ripple()` | Snappy press-skew/recoil, instant ink color inversion, diagonal flash, offset-shadow collapse |
| **Layout Rhythm** | Uniform vertical margins on aligned edges | Interlocking **alternating-angle panels** where the dark canvas forms tight diagonal comic gutters |

### Why Wrapping Material 3 Fails in Practice
Trying to override Material 3 (`Card`, `Button`, `NavigationBar`, `LinearProgressIndicator`, `TopAppBar`, `MaterialTheme`) introduces persistent friction:
1. **Broken clipping & shadow bounds**: Material `Surface`/`Card` elevation shadows cannot render hard zero-blur offset polygon silhouettes and clip active elements that intentionally break container bounds (such as the raised `1M` tab or popped-up `Home`/`More` bottom navigation tile).
2. **Fighting hidden defaults**: Circular ripples, hardcoded M3 padding/min-heights, tonal elevation overlays, and implicit `LocalContentColor` / `LocalTextStyle` leakage from `MaterialTheme`.
3. **Unnecessary transitive weight**: A standalone branded UI library should not drag `material3` into consumers' classpaths when every surface, control, and indication is custom.

### Core Goal
Build every primitive on **`compose.runtime`**, **`compose.foundation`**, **`compose.ui`**, and **`compose.animation`** so slanted polygons, safe inscribed padding, hard offset shadows, halftone overlays, diagonal gutters, and kinetic indications are **first-class, `@Immutable`, reusable primitives**.

---

## 2. Locked Architectural Decisions

| # | Area | Decision | Rationale |
|---|---|---|---|
| **1** | **Distribution & Platforms** | **Standalone publishable library** (`be.kichi:persona-ui-*`), **Android-first** with **KMP support (iOS + Desktop) out of the box** | Sticking strictly to Compose Multiplatform `foundation`/`ui`/`animation` + Compose Resources (no Android-only `android.graphics.*` or `RuntimeShader` hard requirements) gives iOS & Desktop support essentially for free. |
| **2** | **Styling Architecture** | **Classic stable Foundation design system** (`PersonaTheme` + `CompositionLocal` + `@Immutable` tokens + `*Defaults` objects + `Modifier.personaSurface`) | 100% stable across Compose versions and KMP targets; avoids experimental `androidx.compose.foundation.style.Style` API churn and opt-in leakage into consumer code. |
| **3** | **Charts Ownership** | **Dedicated `:charts` module** with **zero third-party charting dependencies** | Keeps `persona-ui` completely self-contained for external publishing and lets charts tightly integrate with `PersonaTheme`, `CutoutSpec`, and comic ink styling without coupling unrelated chart libraries. |
| **4** | **Theming & Palettes** | **Multi-palette from Day 1** | Semantic color roles power built-in presets (**Phantom Crimson** default, **Velvet Blue**, **Midnight Yellow**) plus an open `PersonaColors` constructor for custom consumer brand palettes. |
| **5** | **Material 3 Policy** | **Foundation-first in `:core` & `:charts`; pragmatic behavioral reuse allowed in `:components` / `:gallery`** | `:core` and `:charts` stay lean with zero Material 3 dependency so generic M3 visuals never leak in. In `:components` (e.g., Phase 5 bottom sheet drag/predictive-back physics or snackbar queueing), M3 behavioral primitives may be used selectively only if styled 100% into the Persona identity. |

---

## 3. Proposed Module Architecture

```mermaid
flowchart TD
    Core[":persona-ui:core<br/>Theme, Multi-Palette Tokens, Shapes,<br/>Surface, Halftone, Backdrop, Indication"]
    Components[":persona-ui:components<br/>Chrome, Slanted Layouts, Cards,<br/>Controls, Inputs, Overlays"]
    Charts[":persona-ui:charts<br/>ProgressBar, Sparkline, LineChart,<br/>PieChart, Budget & Metric Cards"]
    Gallery[":persona-ui:gallery (internal / non-published)<br/>4 Reference Screens + Interactive Catalog"]

    Components --> Core
    Charts --> Core
    Gallery --> Components
    Gallery --> Charts
```

### Artifact Mapping (Publishing)
Published under `groupId = "be.kichi"` via GitHub Packages:

- `be.kichi:persona-ui-core` — Design tokens, palettes, shapes, `PersonaSurface`, halftone/backdrop engine, `PersonaText`, `PersonaIcon`, `PersonaIndication`
- `be.kichi:persona-ui-components` — Screen chrome, navigation, slanted layouts, cards, interactive controls, form inputs, overlays, async states (transitively exposes `core` via `api`)
- `be.kichi:persona-ui-charts` — Persona-styled financial & analytical visualizations (`PersonaProgressBar`, `PersonaSparkline`, `PersonaLineChart`, `PersonaPieChart`, legends, tooltips)
- `:persona-ui:gallery` — Internal KMP sample app (`PersonaGalleryApp`), reference screens, and automated headless Skia golden regression suite (not published)
- `:persona-ui:gallery-android` — Standalone runnable Android launcher APK (`be.kichi.personaui.gallery`) for interactive on-device exploration (not published)

### v2 Authentic P5R Reference Material
Building on Masayoshi Sudo's *Persona 5* UI philosophy (Famitsu / CEDEC) and 4 in-game *Persona 5 Royal* captures archived in [`./assets/`](./assets/):
- [`p5r-status-hud.jpg`](./assets/p5r-status-hud.jpg) — Stepped stat blocks, spiky starburst rank badges, giant diagonal watermark typography (`WANTED`), rubber `LEADER` stamp, and neon HP/SP telemetry
- [`p5r-command-menu.jpg`](./assets/p5r-command-menu.jpg) — Concentric star-spiral zine backdrop, ransom-note `ComMAnD` title, dual-shard cyan/crimson active selection cursor, and dimmed leading-zero telemetry
- [`p5r-battle-pixie.jpg`](./assets/p5r-battle-pixie.jpg) — Radial fan-out command menu with crimson laser lines, single-letter inverted cutout accents (`Pixie`, `PERSONA`, `ATTACK`), curved sweep banner, and sticker-outlined action hint bar
- [`p5r-battle-1more.jpg`](./assets/p5r-battle-1more.jpg) — Theatrical `1 MORE` ransom starburst impact callout and angled directional buff/debuff chips (`ATK ↓`, `DEF ↓`, `AGI ↓`)

### Foundation-Only Gradle Architecture
All library modules (`:core`, `:components`, `:charts`) and `:gallery` depend strictly on Compose Multiplatform Foundation (`runtime`, `foundation`, `ui`, `ui-tooling-preview`, and `components-resources` in `:core`) so `material3` never enters the published dependency graph.
