# Persona UI (`be.kichi:persona-ui-*`)

A standalone, Foundation-first **Compose Multiplatform** UI design system (**Android**, **Desktop JVM**, **iOS Arm64 & Simulator**) delivering an authentic *Persona 5* visual language: hand-cut diagonal & organic silhouettes, ransom-note typography, hard-ink borders, zero-blur offset shadows, Ben-Day halftones, concentric star-spiral collage backdrops, stepped-cadence selection slashes, physical screen wipes, tactile/audio feedback, and multi-palette support — with **zero Material 3** and **zero third-party charting dependencies**.

<p align="center">
  <img src="gallery/src/desktopTest/resources/goldens/gallery_catalog_crimson.png" width="180" alt="Persona UI Catalog" />
  <img src="gallery/src/desktopTest/resources/goldens/screen1_my_finances_crimson.png" width="180" alt="My Finances Reference Screen" />
  <img src="gallery/src/desktopTest/resources/goldens/p5_interactive_hub_crimson.png" width="180" alt="P5R Battle & HUD Sandbox" />
  <img src="gallery/src/desktopTest/resources/goldens/data_display_crimson.png" width="180" alt="Data Display: Bar Chart, Calendar & Table" />
</p>

## Modules & Maven Coordinates

| Module | Maven Artifact | Purpose |
| --- | --- | --- |
| `:core` | `be.kichi:persona-ui-core:0.1.0` | Multi-palette tokens (`PhantomCrimson`, `VelvetBlue`, `MidnightYellow`), bundled OFL typography, `PersonaRansomText`, slanted & organic shapes, `PersonaSurface`, halftones, `StarSpiral`/watermark backdrops, ink splatter, particles, stepped selection slash, kinetic modifiers, and `LocalPersonaFeedback` |
| `:components` | `be.kichi:persona-ui-components:0.1.0` | Screen chrome, adaptive bottom bar / nav rail, tab rows, step indicator, accordions, tooltips, slanted cards/lists/decks, `PersonaDataTable`, `PersonaCommandMenu`, stamps/starbursts/keycap hints/modifier chips, `PersonaSteppedStatCard`, buttons, FABs, search bar, dropdown field, number stepper, `PersonaCalendarDatePicker`, PIN keypad, dialogue callouts, `PersonaTransitionHost`, `PersonaImpactCallout`, `PersonaCutInBanner`, dialogs, bottom sheets, snackbars, loaders |
| `:charts` | `be.kichi:persona-ui-charts:0.1.0` | Dedicated Persona progress gauges, neon `PersonaTelemetryGauge` / `PersonaDualTelemetryStrip`, sparklines, interactive scrubbed line chart + notched tooltip, comic-outlined pie chart + legend, grouped vertical & ranked horizontal `PersonaBarChart` |
| `:gallery` *(internal)* | — | Shared KMP interactive `PersonaGalleryApp` (**Catalog** with live search, **Demos**, **P5R Lab**, **Theme Lab**) + 23 headless Skia visual regression tests |
| `:gallery-android` *(internal)* | — | Standalone runnable Android launcher APK (`be.kichi.personaui.gallery`) for exploring every component, live multi-palette animation, screen wipes, and haptics on device/emulator |
| `:gallery-desktop` *(internal)* | — | Standalone Compose Desktop JVM launcher (`./gradlew :gallery-desktop:run`) for exploring the gallery on macOS, Linux, or Windows with live BottomBar ↔ NavigationRail resizing |

## Installation (GitHub Packages)

Add the GitHub Packages repository to your `settings.gradle.kts`:

```kotlin
dependencyResolutionManagement {
    repositories {
        maven {
            name = "GitHubPackages"
            url = uri("https://maven.pkg.github.com/johnLegasse/persona-ui")
            credentials {
                username = providers.gradleProperty("gpr.user").orNull ?: System.getenv("GITHUB_ACTOR")
                password = providers.gradleProperty("gpr.key").orNull ?: System.getenv("GITHUB_TOKEN")
            }
        }
    }
}
```

Then declare the modules you need:

```kotlin
dependencies {
    implementation("be.kichi:persona-ui-core:0.1.0")
    implementation("be.kichi:persona-ui-components:0.1.0")
    implementation("be.kichi:persona-ui-charts:0.1.0")
}
```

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

## Running the Interactive Gallery

### Desktop (macOS / Linux / Windows — no Android SDK required)

```bash
./gradlew :gallery-desktop:run
```

Resize the window across `720dp` width to preview adaptive `PersonaBottomBar` ↔ `PersonaNavigationRail` switching live, and press `Esc` to navigate back.

### Android

```bash
./gradlew :gallery-android:installDebug
adb shell am start -n be.kichi.personaui.gallery/be.kichi.personaui.gallery.android.PersonaGalleryActivity
```

## Verification & Visual Regression Tests

```bash
# Run all Desktop, Android Host, and iOS Simulator unit tests + 23 visual regression goldens
./gradlew :core:allTests :components:allTests :charts:allTests :gallery:desktopTest

# Re-record golden PNG baselines after intentional UI changes
./gradlew :gallery:desktopTest -Dpersona.recordGoldens=true --rerun-tasks

# Run Detekt static analysis
./gradlew :detektCheck

# Verify 100% Compose compiler skippability
./scripts/analyze-compose-stability.sh

# Publish all 3 library modules to Maven Local (~/.m2/repository)
./gradlew :core:publishToMavenLocal :components:publishToMavenLocal :charts:publishToMavenLocal
```

## Documentation

- [Design System Specification](docs/DESIGN_SYSTEM.md)
- [Component Inventory](docs/COMPONENTS.md)
- [Roadmap](docs/ROADMAP.md)
- [Module READMEs](core/README.md) · [Components](components/README.md) · [Charts](charts/README.md)
- [Contributing Guide](CONTRIBUTING.md)

## License

Licensed under the **MIT + NO CLAUDE License (`MITNC-1.0`)** — see [LICENSE](LICENSE) for full terms.
