<p align="center">
  <img src="docs/media/hero-banner.png" alt="Persona UI — Compose Multiplatform Design System & Tech Showcase" width="100%" />
</p>

<p align="center">
  <a href="https://johnlegasse.github.io/persona-ui/"><img src="https://img.shields.io/badge/▶%20Try%20Live%20Interactive%20Demo-GitHub%20Pages%20(WasmJs)-E60012?style=for-the-badge" alt="Launch Live Interactive Web Demo" /></a>
</p>

<p align="center">
  <a href="https://github.com/johnLegasse/persona-ui/actions/workflows/ci.yml"><img src="https://github.com/johnLegasse/persona-ui/actions/workflows/ci.yml/badge.svg" alt="CI" /></a>
  <img src="https://img.shields.io/badge/Compose%20Multiplatform-Android%20%7C%20Desktop%20%7C%20iOS%20%7C%20Web-111111?style=flat" alt="Compose Multiplatform" />
  <img src="https://img.shields.io/badge/Material%203-Zero%20Dependencies-111111?style=flat" alt="Zero Material 3" />
  <img src="https://img.shields.io/badge/Compose%20Skippability-100%25-1B8A3D?style=flat" alt="100% Skippable" />
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MITNC--1.0-FFD500?style=flat" alt="License" /></a>
</p>

# Persona UI

A Foundation-first **Compose Multiplatform** UI design system and technical showcase targeting **Android**, **Desktop JVM**, **iOS**, and **Web (WasmJs)** — exploring how far pure Compose Foundation, Canvas, custom `Layout`s, and `Modifier.Node`s can push a bold comic/zine visual language with **zero Material 3** and **zero third-party charting dependencies**.

Everything on this page — surfaces, slanted gutters, Ben-Day halftone screens, concentric star-spiral backdrops, ransom-note typography, custom charts, stepped selection slashes, physical screen wipes, and the animated GIF below — is rendered natively from shared Kotlin code on Skia.

---

## Live Motion, Multi-Palette & Wipes

<p align="center">
  <img src="docs/media/persona-motion.gif" width="320" alt="Animated Compose Multiplatform showcase cycling Phantom Crimson, Velvet Blue, and Midnight Yellow with DiagonalSlash, StarBurst, and PaperCut wipes plus 1 MORE! impact callout" />
</p>

<p align="center">
  <sub>Captured frame-by-frame directly from headless Compose Skia: <code>PhantomCrimson</code> → <code>DiagonalSlashWipe</code> → <code>VelvetBlue</code> → <code>StarBurstWipe</code> → <code>MidnightYellow</code> P5R HUD (stepped slash cursor + <code>1 MORE!</code> callout) → <code>PaperCutSlide</code>.</sub>
</p>

---

## Built-In Palettes (WCAG AA Verified)

Every color role is semantic and animated via `animatePersonaColorsAsState`. All 3 built-in palettes (`PhantomCrimson`, `VelvetBlue`, `MidnightYellow`) are verified by automated WCAG AA (`>= 4.5:1`) contrast tests — and `PersonaColors` is open for custom consumer themes.

<p align="center">
  <img src="docs/media/palette-crimson.png" width="250" alt="Phantom Crimson Palette" />
  <img src="docs/media/palette-velvet-blue.png" width="250" alt="Velvet Blue Palette" />
  <img src="docs/media/palette-midnight-yellow.png" width="250" alt="Midnight Yellow Palette" />
</p>

<p align="center">
  <sub><b>Phantom Crimson</b> (default) &nbsp;·&nbsp; <b>Velvet Blue</b> &nbsp;·&nbsp; <b>Midnight Yellow</b></sub>
</p>

---

## Adaptive Desktop & Wide-Screen Layouts

`PersonaScaffold` switches seamlessly between `PersonaBottomBar` and `PersonaNavigationRail` at `720.dp`, while wide screens adapt into balanced 2-pane HUDs and centered editorial columns without sacrificing full-bleed backdrops or corner ink splatter.

<table>
  <tr>
    <td align="center" width="50%">
      <img src="docs/media/desktop-p5r-hub.png" alt="Desktop 2-Pane P5R Battle HUD" /><br />
      <sub><b>2-Pane P5R Battle &amp; Status HUD</b> (<code>960×640dp</code>)</sub>
    </td>
    <td align="center" width="50%">
      <img src="docs/media/desktop-catalog-rail.png" alt="Desktop Searchable Catalog with Navigation Rail" /><br />
      <sub><b>Searchable Catalog + Adaptive Rail</b> (<code>960×640dp</code>)</sub>
    </td>
  </tr>
  <tr>
    <td align="center" width="50%">
      <img src="docs/media/desktop-data-display.png" alt="Desktop Velvet Blue Bar Charts" /><br />
      <sub><b>Custom Bar Charts in Velvet Blue</b> (<code>960×640dp</code>)</sub>
    </td>
    <td align="center" width="50%">
      <img src="docs/media/desktop-more-rail.png" alt="Desktop Menu Deck with Navigation Rail" /><br />
      <sub><b>Slanted Menu Deck + Adaptive Rail</b> (<code>960×640dp</code>)</sub>
    </td>
  </tr>
</table>

---

## Signature P5R Kit

Built on `PersonaRansomText`, organic non-quad shapes (`PersonaStarburstShape`, `PersonaSteppedPanelShape`, `PersonaSweepRibbonShape`), `StarSpiral` collage backdrops, stepped-cadence `personaSelectionSlash`, `PersonaCommandMenu`, `PersonaCutInBanner`, `PersonaImpactCallout`, and `PersonaTransitionHost`.

<p align="center">
  <img src="docs/media/p5r-hub-phone.png" width="195" alt="P5R Interactive HUD on Phone" />
  <img src="docs/media/p5r-collage-velvet.png" width="195" alt="Punk-Zine Collage & Ransom Typography" />
  <img src="docs/media/p5r-theatrical.png" width="195" alt="SHOWTIME Cut-In & 1 MORE! Impact Callout" />
  <img src="docs/media/p5r-mid-wipe.png" width="195" alt="Diagonal Slash Screen Wipe Mid-Frame" />
</p>

---

## Reference Finance App & Component Gallery

A full 4-screen interactive finance demo (**My Finances**, **Spending**, **Budget**, **More**) plus a searchable catalog of controls, custom charts, pure-KMP calendar picker, sortable data table, PIN keypad, and modal overlays.

<p align="center">
  <img src="docs/media/palette-crimson.png" width="195" alt="My Finances Reference Screen" />
  <img src="docs/media/demo-spending.png" width="195" alt="Spending Line & Pie Charts" />
  <img src="docs/media/demo-budget.png" width="195" alt="Budget Overflow Gauges & Slanted Stack" />
  <img src="docs/media/demo-more.png" width="195" alt="More Menu Deck & Cityscape Banner" />
</p>

<details open>
<summary><b>Component Gallery Highlights</b> — Catalog, Controls &amp; FABs, Charts &amp; Data Table, Calendar &amp; Stepper, App Patterns &amp; Overlays</summary>
<br />
<p align="center">
  <img src="docs/media/gallery-catalog.png" width="195" alt="Searchable Component Catalog" />
  <img src="docs/media/gallery-controls.png" width="195" alt="Controls, SearchBar, Dropdown, FABs & Slider" />
  <img src="docs/media/gallery-charts-table.png" width="195" alt="Grouped Bar Chart & Sortable Data Table" />
  <img src="docs/media/gallery-calendar-nav.png" width="195" alt="Tab Row, Step Indicator & Calendar Picker" />
</p>
<p align="center">
  <img src="docs/media/gallery-app-patterns.png" width="195" alt="Inline Banners, Number Stepper, Palette Picker & PIN Keypad" />
  <img src="docs/media/gallery-overlays.png" width="195" alt="Slanted Modal Dialog in Midnight Yellow" />
</p>
</details>

---

## Engineering Highlights

| Pillar | How It's Built |
| --- | --- |
| **Zero Material 3** | `:core`, `:components`, `:charts`, `:gallery`, `:gallery-android`, and `:gallery-desktop` depend strictly on Compose Foundation, Runtime, UI, and Animation — zero Material 2/3 or third-party chart libraries. |
| **Parametric Cutout Geometry** | Fixed-`Dp` `CutoutSpec` offsets with automatic safe-inset math, deterministic `PersonaJitter`, and RTL mirroring so cards never clip content across screen widths or `1.5x` font scales. |
| **Single-Pass Custom Layouts** | `PersonaSlantedColumn` (uniform diagonal comic gutters), `PersonaDialogueCallout` (4-layer speech stem), `PersonaBarChart`, and `PersonaScaffold` avoid subcomposition overhead. |
| **Draw-Phase Performance** | Ben-Day halftone screens, `StarSpiral` backdrops, corner ink splatter, spring-animated active tabs, and stepped `personaSelectionSlash` run in `drawWithCache` / `Modifier.Node` / `graphicsLayer` with zero per-frame allocations. |
| **Accessibility & Reduced Motion** | Automated WCAG AA contrast tests on all 3 palettes, `>= 48.dp` touch targets, merged TalkBack semantics on ransom typography, and `LocalPersonaReducedMotion` freezing particles, shimmers, and full-screen wipes. |
| **100% Compose Skippability** | Verified in CI via `./scripts/analyze-compose-stability.sh` — **100% skippable** restartable composables and **0 unstable** public state classes. |
| **Headless Skia Verification** | **24 automated Skia visual regression goldens** across phone, tablet/desktop (`900dp`–`960dp`), `1.5x` font scale, all 3 palettes, overlays, and P5R hubs — plus KMP tests across Desktop JVM, Android Host, and iOS Simulator. |

---

## Try the Interactive Gallery

### Web (Live in Browser — Zero Install)

Open the live Compose Multiplatform WasmJs demo on GitHub Pages: **[johnlegasse.github.io/persona-ui](https://johnlegasse.github.io/persona-ui/)** *(requires a WasmGC browser: Chrome 119+, Edge 119+, Firefox 120+, or Safari 18.2+)*.

To run the web dev server locally:

```bash
./gradlew :gallery-web:wasmJsBrowserDevelopmentRun
```

### Desktop (macOS / Linux / Windows — no Android SDK required)

```bash
./gradlew :gallery-desktop:run
```

Resize the window across `720.dp` to watch `PersonaBottomBar` ↔ `PersonaNavigationRail` and the 2-pane P5R Battle HUD adapt live.

### Android

```bash
./gradlew :gallery-android:installDebug
adb shell am start -n com.example.personaui.gallery/be.kichi.personaui.gallery.android.PersonaGalleryActivity
```

---

## Quick Start

```kotlin
import be.kichi.personaui.components.chrome.PersonaTopBar
import be.kichi.personaui.components.control.PersonaButton
import be.kichi.personaui.components.control.PersonaButtonVariant
import be.kichi.personaui.components.scaffold.PersonaScaffold
import be.kichi.personaui.core.color.PersonaPalettes
import be.kichi.personaui.core.texture.PersonaBackdropPreset
import be.kichi.personaui.core.theme.PersonaTheme

@Composable
fun MyPersonaScreen() {
    // Built-in WCAG AA palettes: PhantomCrimson (default), VelvetBlue, MidnightYellow
    PersonaTheme(colors = PersonaPalettes.PhantomCrimson) {
        PersonaScaffold(
            backdropPreset = PersonaBackdropPreset.CrimsonBurst,
            backdropWatermark = "BUDGET",
            topBar = { PersonaTopBar(title = "Budget") },
        ) { innerPadding ->
            PersonaButton(
                text = "Adjust Budget",
                onClick = { /* action */ },
                variant = PersonaButtonVariant.Primary,
                showTrailingChevron = true,
                modifier = Modifier.padding(innerPadding).padding(16.dp),
            )
        }
    }
}
```

If you want to experiment with the modules in another Gradle project locally, include this repository as a Gradle composite build (`includeBuild(...)`) or publish locally with `./gradlew :core:publishToMavenLocal :components:publishToMavenLocal :charts:publishToMavenLocal`.

---

## Modules

| Module | Role |
| --- | --- |
| `:core` | Multi-palette tokens (`PhantomCrimson`, `VelvetBlue`, `MidnightYellow`), bundled SIL OFL fonts, `PersonaRansomText`, slanted & organic shapes, `PersonaSurface`, Ben-Day halftones, `StarSpiral`/watermark backdrops, ink splatter, zero-GC pooled particles, stepped `personaSelectionSlash`, kinetic modifiers, and `LocalPersonaFeedback` |
| `:components` | Screen chrome, adaptive `PersonaBottomBar` / `PersonaNavigationRail`, `PersonaTabRow` / `PersonaScrollableTabRow`, `PersonaStepIndicator`, `PersonaAccordion`, `PersonaTooltipBox`, slanted cards/lists/decks, `PersonaDataTable`, `PersonaCommandMenu`, stamps/starbursts/keycaps/modifier chips, `PersonaSteppedStatCard`, buttons, FABs, `PersonaSearchBar`, `PersonaDropdownField`, `PersonaNumberStepper`, pure-KMP `PersonaCalendarDatePicker`, `PersonaPinField` & `PersonaNumericKeypad`, dialogue callouts, `PersonaTransitionHost`, `PersonaImpactCallout`, `PersonaCutInBanner`, dialogs, bottom sheets, snackbars, inline banners, loaders |
| `:charts` | Custom-drawn `PersonaProgressBar`, neon `PersonaTelemetryGauge` / `PersonaDualTelemetryStrip`, angular `PersonaSparkline`, interactive scrubbed `PersonaLineChart` + notched tooltip, comic-outlined `PersonaPieChart` + legend, and grouped vertical / ranked horizontal `PersonaBarChart` |
| `:gallery` | Shared KMP interactive `PersonaGalleryApp` (**Catalog**, **Demos**, **P5R Lab**, **Theme Lab**), 24 headless Skia visual regression tests, and on-demand README media/GIF generator |
| `:gallery-android` | Standalone Android launcher APK (`com.example.personaui.gallery`) |
| `:gallery-desktop` | Standalone Compose Desktop JVM launcher (`./gradlew :gallery-desktop:run`) |
| `:gallery-web` | Standalone Compose for Web (WasmJs) browser demo deployed to GitHub Pages |

---

## Verification & Reproducible Media

```bash
# 1. Static analysis (Detekt + Compose rules)
./gradlew :detektCheck

# 2. Unit tests + 24 headless Skia visual regression goldens (Desktop, Android Host, iOS Simulator)
./gradlew :core:allTests :components:allTests :charts:allTests :gallery:desktopTest

# 3. Compose compiler stability audit (must stay 100% skippable)
./scripts/analyze-compose-stability.sh

# 4. Re-record visual regression goldens after intentional UI changes
./gradlew :gallery:desktopTest -Dpersona.recordGoldens=true --rerun-tasks

# 5. Regenerate all docs/media/ PNGs & animated persona-motion.gif from Compose Skia
./gradlew :gallery:desktopTest -Dpersona.generateMedia=true --tests "*PersonaMediaGeneratorTest*"
```

## Documentation

- [Architecture & Rationale](docs/README.md)
- [Design System Specification](docs/DESIGN_SYSTEM.md)
- [Complete Component Inventory](docs/COMPONENTS.md)
- [Implementation Roadmap](docs/ROADMAP.md)
- [Module READMEs](core/README.md) · [Components](components/README.md) · [Charts](charts/README.md)
- [Contributing Guide](CONTRIBUTING.md)

## Disclaimer

This is an unofficial, non-commercial educational **Compose Multiplatform** technical showcase inspired by stylized comic/zine JRPG interfaces. It contains **100% original code, open-licensed (SIL OFL) fonts, and original geometric vector placeholders**, and is not affiliated with, sponsored by, or endorsed by ATLUS or SEGA.

## License

Licensed under the **MIT + NO CLAUDE License (`MITNC-1.0`)** — see [LICENSE](LICENSE) for full terms.
