# Persona UI — Design System & Engineering Specification

This document specifies the design tokens, multi-palette color architecture, parametric slanted geometry, print textures, typography, kinetic motion, and Compose engineering invariants that power `:persona-ui:core`.

---

## 1. Multi-Palette Color Architecture (`PersonaColors`)

Rather than encoding red/yellow literally into component names, every component consumes **semantic ink-and-paper roles**. Built-in presets swap the entire identity cleanly while preserving strict print contrast.

### 1.1 Semantic Token Contract (`@Immutable`)

| Token | Role | Usage Examples |
|---|---|---|
| `canvas` | Primary deep backdrop void | Screen background, diagonal gutters between stacked panels |
| `canvasElevated` | Secondary dark plane | Dark geometric shards, chart plot canvas, dark list separators |
| `surfacePaper` | High-contrast primary cutout slab | Cards, menu tiles, title ribbons, inactive segment strip, speech bubbles |
| `surfaceDark` | High-contrast dark cutout slab | Bottom bar base, dark section ribbons (*Recent Activity*), slogan banner |
| `ink` | Heavy graphic outline & primary text on light surfaces | Card borders, hard offset shadows, headlines on `surfacePaper` / `accentSecondary` |
| `onDark` | Primary text/icons on `canvas` & `surfaceDark` | Top bar icons, axis labels, bottom bar inactive icons, white contrast outlines |
| `onDarkMuted` | Secondary metadata on dark surfaces | Axis timestamps, subtle labels on dark panels |
| `onPaperMuted` | Secondary metadata on paper surfaces | Transaction dates (`Mon, Apr 21`), menu subtitles (`Manage your accounts`), progress tracks |
| `accentPrimary` | Dominant signature brand color | Active bottom nav tile, active segment (`1M`), primary CTA button, hero burst shard, chart points |
| `onAccentPrimary` | Foreground over `accentPrimary` | CTA label text, active nav icon/label |
| `accentSecondary` | Secondary high-energy highlight color | Hero accent banner (*Monthly Budget*), alternate portrait halftone burst |
| `onAccentSecondary` | Foreground over `accentSecondary` | Text & edit icon on the yellow/highlight hero card |
| `positive` | Positive financial/status trend | `▲ +12.5%`, sparkline stroke & gradient fill |
| `danger` | Over-limit, warning, negative delta | `104%`, over-budget bar, `▲!` warning icon, destructive actions |
| `onDanger` | Foreground over `danger` | Text/icons on danger badges |
| `borderOnLight` | Thick comic outline around paper/accent cutouts | Usually `ink` (`#000000`) |
| `borderOnDark` | Crisp contrast outline around dark/accent cutouts | Usually `surfacePaper` (`#FFFFFF`) |
| `shadowColor` | Hard zero-blur offset polygon shadow fill | Usually `ink` (`#000000`) or tinted dark accent |
| `halftoneOnAccent` | Ben-Day dot tint over primary/secondary shards | Darker shade of active shard color at controlled alpha |
| `halftoneOnCanvas` | Ben-Day dot tint over dark/gray background shards | Muted charcoal/ash dots for texture depth |
| `chartSeries` | `ImmutableList<Color>` (min 6 distinct high-contrast colors) | Pie slices, category badges, multi-series legends |

### 1.2 Built-In Palette Presets (Day 1)

| Semantic Role | `PersonaPalettes.PhantomCrimson` *(Default — P5)* | `PersonaPalettes.VelvetBlue` *(P3R)* | `PersonaPalettes.MidnightYellow` *(P4G)* |
|---|---|---|---|
| `canvas` | `#0A0A0A` (Pitch Void) | `#060B18` (Midnight Abyss) | `#12110C` (Noir Ink) |
| `canvasElevated` | `#1A1A1A` (Charcoal) | `#0F1C36` (Deep Navy) | `#211F16` (Warm Charcoal) |
| `surfacePaper` | `#F8F8F6` (Newsprint White) | `#F4F8FF` (Crisp Ice White) | `#FFFDF5` (Warm Paper) |
| `surfaceDark` | `#0D0D0D` (Obsidian) | `#081226` (Velvet Dark) | `#16150E` (Deep Slate) |
| `ink` | `#000000` | `#040812` | `#0D0C08` |
| `onDark` | `#FFFFFF` | `#F4F8FF` | `#FFFDF5` |
| `accentPrimary` | `#E60012` (Phantom Crimson) | `#0070FF` (Velvet Cobalt) | `#FFCC00` (Midnight Gold) |
| `onAccentPrimary` | `#FFFFFF` | `#FFFFFF` | `#0D0C08` *(dark ink for ≥4.5:1 contrast!)* |
| `accentSecondary` | `#FFD400` (Signal Yellow) | `#00E5FF` (Aether Cyan) | `#FF3B30` (TV Static Red) |
| `onAccentSecondary` | `#000000` | `#040812` | `#FFFFFF` |
| `positive` | `#16A34A` | `#00C896` | `#16A34A` |
| `danger` | `#E60012` | `#FF2E55` | `#E11D48` |
| `chartSeries` | Red `#E60012`, Blue `#1D74F5`, Yellow `#FACC15`, Ash `#9CA3AF`, Green `#16A34A`, Violet `#8B5CF6` | Cobalt `#0070FF`, Cyan `#00D4FF`, Coral `#FF4D6D`, Mint `#10B981`, Amber `#F59E0B`, Silver `#94A3B8` | Gold `#F5B800`, Crimson `#E63946`, Teal `#0EA5E9`, Emerald `#16A34A`, Orange `#F97316`, Stone `#A8A29E` |

> [!IMPORTANT]
> Notice how `MidnightYellow` pairs `#FFCC00` (`accentPrimary`) with dark `onAccentPrimary` (`#0D0C08`). Components must **always** read `onAccentPrimary` / `onAccentSecondary` rather than hardcoding `Color.White` or `Color.Black`, guaranteeing WCAG ≥4.5:1 readability across every built-in and custom palette.

### 1.3 Palette Switching & Custom Palettes
- `PersonaTheme(colors = PersonaPalettes.PhantomCrimson, ...)` accepts any `@Immutable PersonaColors` instance.
- Consumers can create custom palettes via `PersonaPalettes.PhantomCrimson.copy(...)` or the primary `PersonaColors(...)` constructor.
- Optional smooth animated transitions (`animatePersonaColorsAsState`) are opt-in so static theme usage has zero animation overhead.

---

## 2. Parametric Slanted Geometry (`PersonaShapes` & `CutoutSpec`)

### 2.1 Fixed-Drop vs. Degree-Angle Rule (Responsive Geometry)
Defining wide cards with a fixed rotation angle (e.g., `4°`) breaks on wide screens: a `4°` tilt drops `~25dp` on a `360dp` phone, but `~70dp` on a `1000dp` tablet/desktop window.

**Design Rule:** Every slanted polygon shape is defined by **clamped `Dp` corner offsets (`CutoutSpec`)**, NOT raw degrees:

```kotlin
@Immutable
public data class CutoutSpec(
    val topStartOffsetY: Dp = 0.dp,
    val topEndOffsetY: Dp = 0.dp,
    val bottomStartOffsetY: Dp = 0.dp,
    val bottomEndOffsetY: Dp = 0.dp,
    val topStartOffsetX: Dp = 0.dp,
    val topEndOffsetX: Dp = 0.dp,
    val bottomStartOffsetX: Dp = 0.dp,
    val bottomEndOffsetX: Dp = 0.dp,
)
```

- All offsets are **clamped dynamically** against the measured `Size` (e.g., max 35% of height/width) inside `createOutline(...)` so degenerate or tiny containers never self-intersect.
- Every `CutoutSpec` computes its own **safe inscribed content padding**:
  - `safeTop = max(topStartOffsetY, topEndOffsetY)`
  - `safeBottom = max(bottomStartOffsetY, bottomEndOffsetY)`
  - `safeStart = max(topStartOffsetX, bottomStartOffsetX)`
  - `safeEnd = max(topEndOffsetX, bottomEndOffsetX)`
- `PersonaSurface` automatically adds these safe insets to `contentPadding`, guaranteeing text and icons never clip against slanted borders.

### 2.2 Built-In Geometry Presets (`PersonaCutouts`)
- `RisingSubtle` / `RisingBold`: Left edge lower than right edge (e.g., `My Finances` header, `Food & Dining` card).
- `FallingSubtle` / `FallingBold`: Left edge higher than right edge (alternating rhythm in stacked lists).
- `TaperedRight` / `TaperedLeft`: Comic perspective trapezoid (wider on one vertical side than the other — e.g., `Spending` ribbon, `Total Balance` card).
- `Parallelogram(skewX: Dp)`: Parallel diagonal left & right edges (e.g., `1M/3M/6M/1Y` segments, `Adjust Budget` CTA button, `PersonaProgressBar`).
- `NotchedSpeechBubble(tailPosition, tailWidth, tailHeight)`: Angled polygon with integrated directional callout tail (e.g., dialogue banner & `$142.30` chart tooltip). For jagged comic stems, use the **4-layer painter's algorithm** (`outerBody` → `outerStem` → `innerStem` → `innerBody` via cached `Outline`s, learned from `persona-im`) to avoid expensive boolean `Path.op(Union)` calls.
- `Alternating(index: Int)` & **Seeded Deterministic Jitter (`PersonaJitter`)**: Deterministic micro-variations computed from `Random(seed = key.hashCode())` so panels feel organically hand-cut while remaining 100% reproducible in Compose Previews and screenshot golden tests (never unseeded `Random`).

### 2.3 Pop-Out Overflow Clipping (`PopOutClipShape`)
For hero character busts (*Ref S1*, *Ref S4*) and comic avatars where artwork intentionally breaks past the slanted top edge while remaining cleanly clipped along the slanted bottom edge:
- Render the layered polygon backing behind the slot.
- Clip the foreground artwork with a derived shape whose top extends into negative Y (unclipped overflow) while its bottom edge mirrors the exact bottom slope of the inner polygon (pattern proven in `persona-im`'s `Avatar.kt`).

---

## 3. Borders, Hard Offset Shadows & Print Textures

### 3.1 Borders & Hard Offset Polygon Shadows (`PersonaBorderStyle` & `PersonaShadowSpec`)
Standard Compose `Modifier.shadow(...)` draws blurred elevation shadows that look completely wrong in a comic/zine UI.

`PersonaSurface` renders shadows and borders via `Modifier.drawWithCache` (zero per-frame allocations):
1. Compute `Outline` from `shape.createOutline(size, layoutDirection, density)`.
2. Translate canvas by `(shadowOffsetX, shadowOffsetY)` (e.g., `4.dp, 5.dp`) and fill the exact `Outline` with solid `shadowColor` (**zero blur**).
3. Support **two border modes**:
   - **`PersonaBorderStyle.Uniform`**: Fill `Outline` (`backgroundColor` + optional `HalftoneSpec`), then stroke the exact `Outline` with `borderWidth` (`2.dp`–`3.5.dp`) and `StrokeJoin.Miter` (clean analytical card style from Ref S1–S4).
   - **`PersonaBorderStyle.Layered`**: Stack 2–3 nested polygons with uneven per-edge offsets (`outer` → optional `middle` → `inner`), creating the authentic *Persona 5* hand-cut paper / variable ink-weight look (as seen in `persona-im` avatars, speech bubbles, and popup menus).
4. **Two-Pass Layering for Overlapping Groups**: In overlapping containers (`PersonaAvatarCluster`, overlapping tabs/stacked decks), draw all outer backings/shadows in Pass 1 and all inner frames/foregrounds in Pass 2 so adjacent backings never clip neighboring foregrounds.

### 3.2 Procedural Ben-Day Halftone Engine (`HalftoneSpec`)
- Rendered procedurally inside `Modifier.drawWithCache` by generating a small repeatable tile or dot pattern (pure Compose Canvas / `ImageBitmap` tile + `ImageShader` / `ShaderBrush` — **100% KMP-safe across Android, iOS, and Desktop**, no Android-only `AGSL RuntimeShader` requirement!).
- Configurable parameters: `dotRadius: Dp`, `spacing: Dp`, `angleDegrees: Float` (typically `30°` or `45°` for authentic print screen feel), `color: Color`, and optional linear fade mask across a shard.

### 3.3 Shattered Shard Backdrops (`PersonaBackdropPreset`)
Full-bleed multi-layer geometric collage drawn behind `PersonaScaffold`:
- **`CrimsonBurst`** *(Ref Screen 1)*: Pitch-black canvas with bold `accentPrimary` top-left & top-right diagonal burst shards, halftone dot overlay on top-right burst, and mid-gray diagonal shards peeking mid-screen.
- **`NoirShards`** *(Ref Screen 2)*: Stealth black/charcoal shard composition with subtle halftone texture behind top bar and minimal red edge accents near the bottom.
- **`SlashDiagonal`** *(Ref Screen 3)*: Bold `accentPrimary` upper-left slash cutting across dark gray shards toward bottom-left/right corners.
- **`HighlightBurst`** *(Ref Screen 4)*: Split `accentPrimary` top-left halftone shard + `accentSecondary` top-right burst frame + bottom-right accent glow behind optional cityscape silhouette.
- **`Custom(shards: ImmutableList<BackdropShard>)`**: Open declarative API for app-specific screens.
- **`StarSpiral`** *(v2 — P5R Collage)*: Hypnotic concentric nested monochrome stars and torn diagonal accent sweeps inspired by the P5R skill/command menu.
- **Collage Overlays** *(v2)*: Optional tilted giant low-contrast **background watermark typography** (`watermarkText`, e.g., `"WANTED"` / `"FINANCES"`) and deterministic **corner ink-splatter flecks** (`Modifier.personaInkSplatter`).

### 3.4 Organic & Broken-Edge Shapes *(v2)*
Beyond 4-vertex slanted quads (`CutoutSpec`), v2 adds authentic P5R punk-zine silhouettes in `:persona-ui:core`:
- **`PersonaStarburstShape`**: Deterministic spiky comic explosion polygon (`points`, `innerRadiusRatio`, `jitterSeed`) for rank/impact badges (*Baton Pass*, *1 MORE!*).
- **`PersonaSteppedPanelShape`**: Multi-tier staircase-notched polygon hugging variable-width rows (inspired by P5R's *Melee Atk / Ranged Atk / Defense* panel).
- **`PersonaSweepRibbonShape`**: Dynamic curved-sweep comic banner with sharp trailing/leading tips (inspired by battle callout banners).

### 3.5 Stepped-Cadence Selection Cursor (`Modifier.personaSelectionSlash`) *(v2)*
In *Persona 5*, active focus blasts **two colliding skewed shards** (primary + secondary/neon accent) oscillating between discrete paper-cut frames at a crisp **stepped ~12fps cadence** (never smooth generic sine oscillation). Automatically freezes into a crisp static highlight under `LocalPersonaReducedMotion`.

---

## 4. Typography (`PersonaTypography`)

### 4.1 Font Strategy (Open-Licensed & KMP-Bundled)
Bundled via Compose Multiplatform Resources inside `:persona-ui:core` (with full override capability via `PersonaTypography`):
- **Display / Ribbon Font**: Heavy condensed impact grotesque (SIL OFL — e.g., **Archivo Black** or **Oswald Heavy** / **Anton**) for screen titles, section ribbons, and punchy slogans.
- **UI & Tabular Numeric Font**: Sharp geometric / semi-condensed sans (SIL OFL — e.g., **Barlow SemiCondensed** or **Space Grotesk**) with `fontFeatureSettings = "tnum"` on numeric styles so currency, percentages, and chart ticks align cleanly.

### 4.2 Type Scale
| Style Token | Default Size / Weight | Tracking / Features | Primary Use |
|---|---|---|---|
| `displayRibbon` | `28.sp` / `Black` | Tight (`-0.02.em`) | Screen header ribbons (*My Finances*, *Budget*, *More*) |
| `metricHero` | `32.sp` / `Black` | Tight (`-0.02.em`), `tnum` | Hero balances (`$4,320.50`, `$3,000`) |
| `metricCard` | `20.sp` / `ExtraBold` | `tnum` | Split stat numbers (`$3,850.00`), tooltips (`$142.30`) |
| `sectionRibbon` | `15.sp` / `ExtraBold` | Slight tight | Section tape headers (*This Month*, *Categories*) |
| `title` | `17.sp` / `ExtraBold` | Normal | Menu tiles (*Accounts*, *Goals*), list primary labels, CTA buttons |
| `body` | `14.sp` / `SemiBold` | Normal | Dialogue callouts, budget ratios, legend names |
| `label` | `13.sp` / `Bold` | `tnum` | Segmented tabs (`1M`), deltas (`+12.5%`), legend percentages (`34%`) |
| `caption` | `11.sp` / `SemiBold` | Normal | Subtitles (`Manage your accounts`), timestamps (`Mon, Apr 21`), nav labels, axis ticks |

### 4.3 `PersonaText` & `PersonaIcon`
- `PersonaText` wraps `androidx.compose.foundation.text.BasicText` and reads `LocalPersonaTextStyle` + `LocalPersonaContentColor`.
- `PersonaIcon` renders `ImageVector` or `Painter` using `ColorFilter.tint(tint)` defaulting to `LocalPersonaContentColor.current`.
- Neither component touches `androidx.compose.material3`.

### 4.4 Ransom-Note / Cutout Typography (`PersonaRansomText`) *(v2)*
Implements P5's signature punk-zine lettering while preserving full accessibility (`semantics(mergeDescendants = true) { contentDescription = text }`):
- **`RansomStyle.Headline`** (*`TOTAL EXP`*, *`ComMAnD`*): Deterministic per-character rotation (`±4°..8°`), baseline bounce, alternating scale jumps, and mixed ink-on-paper / paper-on-ink tiles.
- **`RansomStyle.InvertedAccent`** (*`Pixie`*, *`Satiated Bird God`*): Crisp white-on-ink label with a single deterministic or caller-chosen character inverted inside a stark tilted paper square.
- **`RansomStyle.CommandHighlight`** (*`PERSONA`*, *`ATTACK`*, *`ORDER`*): Bold condensed command label with an accent/paper rotated cutout glyph on the highlighted character.
- **`RansomStyle.Impact`** (*`1 MORE`*): Oversized theatrical staggered cutout letters with optional punch-out starburst glyph styling.

---

## 5. Kinetic Motion & Tactile Feedback (`PersonaMotion` & `PersonaIndication`)

### 5.1 `PersonaIndication` (`IndicationNodeFactory`)
Provided globally via `LocalIndication` inside `PersonaTheme`:
- Built on Compose's modern **`IndicationNodeFactory` + `Modifier.Node`** API (zero legacy `rememberUpdatedInstance` overhead).
- **Press behavior**: Instant high-contrast diagonal flash / ink wash + micro recoil shift (collapsing the hard offset shadow visually by ~2dp so the cutout physically slams onto the page!).
- **Hover / Focus behavior** (Desktop & keyboard accessibility): Crisp contrasting high-visibility outline frame + subtle accent highlight.

### 5.2 Signature Motion Specs (`PersonaMotion`)
- **Snappy comic timing**: Keep entrances & snaps brisk (`100ms`–`180ms`, max `300ms`) with a configurable `durationScale: Float = 1f` hook for debugging/tuning.
- `safeEaseOutBack`: Defensive `EaseOutBack` easing wrapper (guarding against Compose's `IllegalArgumentException` edge case on boundary fractions, as observed in `persona-im`).
- `snapSpring`: `spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow)` — tab pop-up, active segment slide, switch snap.
- **Asymmetric dual-axis pop & micro-stagger**: Popouts expand asymmetrically from their anchor pivot (e.g., `scaleX: 0.3f → 1f`, `scaleY: 0.8f → 1f` pivoted at the speech stem; foreground portraits popping upward from `TransformOrigin(0.5f, 1.15f)` ~`120–160ms` after the backing frame).
- **Zero-recomposition animation reads**: Pass `State<Float>` / lambdas directly into `onDrawBehind` and `graphicsLayer { ... }` so 60/120fps motion never triggers recomposition.
- `chartDrawSpec`: Crisp trace (`450ms`) for jagged sparklines, line chart reveals, and progress fills.
- **`LocalPersonaReducedMotion`**: Boolean `CompositionLocal` (hooked to platform animator scale on Android by default) that disables ambient particles and replaces diagonal cut-ins/recoils with clean instant/short crossfades while keeping the bold static aesthetic intact.

### 5.3 Physical Screen Wipes & Pluggable Tactile/Audio Rhythm *(v2)*
- **`PersonaTransitionHost`**: Fast (`~220–280ms`) `DiagonalSlashWipe`, `StarBurstWipe`, and `PaperCutSlide` screen/tab transitions that collapse to clean instant/short crossfades under `LocalPersonaReducedMotion`.
- **`LocalPersonaFeedback`**: Pluggable `PersonaFeedbackController` receiving semantic events (`Select`, `Confirm`, `Cancel`, `TabSlash`, `Impact`) — wired to crisp Android haptics by default and open for custom crunchy SFX playback.

---

## 6. Engineering Invariants & Quality Bar

1. **Zero Allocations in Draw**: All `Path`, `Outline`, `ShaderBrush`, and halftone patterns are created inside `Modifier.drawWithCache`.
2. **Compose Stability (>95% Skippable)**:
   - Every token class, `CutoutSpec`, `PersonaShadowSpec`, `HalftoneSpec`, and chart dataset is `@Immutable`.
   - All collection parameters use `kotlinx.collections.immutable.ImmutableList`.
   - Verified with `./scripts/analyze-compose-stability.sh` against the repository's `compose-stability.conf`.
3. **Explicit API Mode**: All library modules (`:core`, `:components`, `:charts`) enforce `explicitApi()` with clean `public` vs `internal` separation.
4. **Accessibility & Font Scaling**:
   - Every interactive control enforces `>= 48.dp` minimum touch targets even on compact slanted strips.
   - All controls expose accurate `SemanticsPropertyReceiver` roles (`Role.Button`, `Role.Tab`, `Role.Switch`, `Role.Checkbox`, `Role.RadioButton`) and merged content descriptions.
   - All cards and rows degrade gracefully up to `fontScale = 2.0f` without clipping text against angled edges.
5. **Legal & Asset Hygiene**:
   - Zero copyrighted *Persona* / Atlus character art, mascots, or proprietary fonts in the library.
   - Character portraits, mascot speech callouts, and footer cityscapes are exposed as composable **illustration slots** so consumers plug in their own brand artwork.
