# `:persona-ui:core`

**Maven artifact:** `be.kichi:persona-ui-core:0.1.0`

The visual engine and design-token foundation for Persona UI. Built strictly on Compose Foundation (`androidx.compose.foundation`) with zero Material 3 dependencies.

## What's Included

- **Multi-Palette Theme (`PersonaTheme`)**: Semantic ink-and-paper `PersonaColors` with 3 WCAG AA-verified presets (`PersonaPalettes.PhantomCrimson`, `PersonaPalettes.VelvetBlue`, `PersonaPalettes.MidnightYellow`), animated transitions (`animatePersonaColorsAsState`), automatic system reduced-motion detection (`LocalPersonaReducedMotion`), and pluggable tactile/audio rhythm (`LocalPersonaFeedback` + `PersonaFeedbackController`).
- **Bundled Typography & Punk-Zine Lettering**: SIL OFL `Archivo Black` (display/titles) and `Barlow Semi Condensed` (condensed labels, body, tabular figures) via Compose Multiplatform Resources, plus deterministic ransom-note `PersonaRansomText` (`Headline`, `InvertedAccent`, `CommandHighlight`, `Impact`) with merged TalkBack semantics.
- **Parametric Slanted & Organic Geometry**: Fixed-Dp `CutoutSpec` (aspect-ratio-safe across phone, tablet, and desktop), `SlantedCutoutShape`, `ParallelogramShape`, `NotchedRibbonShape`, `SpeechBubbleShape`, `PopOutClipShape`, `PersonaStarburstShape`, RTL-aware `PersonaSteppedPanelShape`, `PersonaSweepRibbonShape`, deterministic `PersonaJitter`, and KMP `PersonaSvgPath` parser.
- **Surfaces & Collage Textures**: `PersonaSurface` (hard zero-blur offset shadows, `Uniform` & `Layered` borders, slant-safe content insets), cached 45° Ben-Day `HalftoneOverlay` / `createHalftoneShaderBrush`, `PersonaBackdrop` (`CrimsonBurst`, `NoirShards`, `SlashDiagonal`, `HighlightBurst`, `StarSpiral`, plus diagonal `watermarkText` and optional `statusBarScrim`), `Modifier.personaInkSplatter`, `PersonaIndication` (`IndicationNodeFactory`), `PersonaText` (with optional `TextAutoSize`), and `PersonaIcon`.
- **Kinetic Motion & Particles**: `PersonaMotion` (`SafeEaseOutBack` + snap springs), `Modifier.personaCutIn`, `Modifier.personaDualAxisPop`, stepped-cadence dual-shard `Modifier.personaSelectionSlash`, and zero-GC object-pooled `PersonaParticleField`.

## Example

```kotlin
PersonaTheme(colors = PersonaPalettes.VelvetBlue) {
    PersonaSurface(
        shape = SlantedCutoutShape(PersonaCutouts.RisingBold),
        backgroundColor = PersonaTheme.colors.surfacePaper,
        contentColor = PersonaTheme.colors.ink,
        borderStyle = PersonaBorderStyle.Uniform(
            width = PersonaTheme.borders.bold,
            color = PersonaTheme.colors.borderOnLight,
        ),
        shadow = PersonaShadowSpec.Bold,
    ) {
        PersonaRansomText(
            text = "TOTAL BALANCE",
            style = PersonaRansomStyle.Headline,
            textStyle = PersonaTheme.typography.title,
        )
    }
}
```
