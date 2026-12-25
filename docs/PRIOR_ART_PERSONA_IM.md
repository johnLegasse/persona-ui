# Prior Art Study: `chris-horner/persona-im`

**Source:** [github.com/chris-horner/persona-im](https://github.com/chris-horner/persona-im) (Apache 2.0, by Chris Horner — DroidKaigi 2024 / KotlinConf 2025)

A focused crawl of all 16 Kotlin source files in `persona-im` reveals battle-tested Jetpack Compose techniques that nail the authentic *Persona 5* feel, alongside demo-app shortcuts that a standalone, publishable KMP library (`persona-ui`) must harden against.

---

## 1. High-Value Techniques to Extract & Generalize

### 1.1 Layered Asymmetric Polygons Instead of Uniform Strokes
- **Observed in:** `Avatar.kt`, `Entry.kt`, `Reply.kt`, `SeasonMenu.kt`, `Portraits.kt`
- **How it works:** Authentic Persona borders rarely use uniform `Stroke(width)`. Instead, components stack 2–3 slightly mismatched `GenericShape` polygons back-to-front (`black outer` → `white middle` → `colored inner`) with uneven per-edge margins (e.g., thicker on the left/bottom than the right/top), producing a bold hand-cut paper / comic-ink flare.
- **Application in `persona-ui`:** Support both crisp uniform strokes (`PersonaBorderStyle.Uniform`) for clean analytical cards (as in the finance reference screens) **and** stacked asymmetric polygons (`PersonaBorderStyle.Layered`) for dialogue callouts, popups, hero avatars, and dramatic badges.

### 1.2 Pop-Out Overflow Clipping for Portraits & Mascots
- **Observed in:** `Avatar.kt`
- **How it works:** The character portrait breaks *above* the slanted top edge of its frame while remaining cleanly clipped along the slanted *bottom* edge. This is achieved with a dedicated clip `Shape` whose top coordinate extends into negative Y (`(-5.6).dp`) while its bottom edge mirrors the inner colored polygon's exact slope. Combined with `TransformOrigin(pivotFractionX = 0.5f, pivotFractionY = 1.15f)`, the portrait springs *upward out of the frame*.
- **Application in `persona-ui`:** Directly solves the overflowing character portrait in Reference Screens 1 (*My Finances*) and 4 (*More*) inside `PersonaHeroHeader`, as well as `PersonaPopOutAvatar` and `PersonaDialogueCallout`.

### 1.3 Two-Pass Layer Drawing for Overlapping Skewed Elements
- **Observed in:** `Portraits.kt`
- **How it works:** When overlapping slanted frames sit adjacent to each other, drawing each item's black backing + white frame in one loop causes item *N*'s black backing to paint over item *N-1*'s foreground. `Portraits.kt` solves this with two loops:
  1. Pass 1: Draw all black outer backings/shadows.
  2. Pass 2: Draw all white middle frames + clipped foreground content.
- **Application in `persona-ui`:** Apply multi-pass (or explicit backing-layer) drawing to `PersonaAvatarCluster`, `PersonaSlantedColumn` shadows, and overlapping tab/segment strips so hard shadows never bleed over adjacent content.

### 1.4 4-Layer Painter's Algorithm for Speech Bubbles (No `Path.op`)
- **Observed in:** `Entry.kt`, `Reply.kt`
- **How it works:** Rather than running expensive boolean `Path.op(Union)` to fuse a jagged lightning-bolt tail onto a skewed speech bubble, draw four simple cached outlines in order:
  1. `outerBox` (border color)
  2. `outerStem` (border color)
  3. `innerStem` (fill color)
  4. `innerBox` (fill color)
- Pairing this with a custom `Layout` (`EntryLayout`) that overlaps the bubble into the avatar by `18.dp` and anchors `stemY` dynamically based on whether the text box is taller or shorter than the avatar produces seamless, allocation-free comic dialogue boxes.
- **Application in `persona-ui`:** Adopt directly for `PersonaDialogueCallout` and `PersonaChartTooltip`.

### 1.5 Authentic Persona Choreography: Dual-Axis Overshoot & Draw-Phase Reads
- **Observed in:** `TranscriptState.kt`, `Entry.kt`, `animations.kt`
- **Key motion insights:**
  - **Snappy durations:** `100ms`–`180ms` (rarely >`300ms`).
  - **Asymmetric dual-axis scale from the anchor pivot:** Speech boxes expand faster horizontally (`0.3f → 1.0f`) than vertically (`0.8f → 1.0f`), anchored at the speech stem pivot (`Offset(stemWidth, stemY)`), giving a spring-loaded comic pop instead of a generic center zoom.
  - **Micro-staggered reveal:** Backing frame expands at `t=0ms`, text fades in at `t=100ms`, foreground artwork pops at `t=160ms` (`snapTo(0.8f)` → `1.0f`), punctuation/alert badge pops at `t=130ms` (`snapTo(0.4f)` → `1.0f`).
  - **Defensive `EaseOutBack`:** Wraps `EaseOutBack.transform(fraction)` in a safe helper (`BetterEaseOutBack`) catching Compose's `IllegalArgumentException` edge case.
  - **Zero-recomposition animations:** `State<Float>` values are read strictly inside `onDrawBehind` and `graphicsLayer { ... }`, never triggering composition on every frame.
  - **Debug speed multiplier:** Exposing `durationScale` in `PersonaMotion` makes tuning complex animations dramatically easier.

### 1.6 Zero-Allocation Pooled Canvas Particles & Pure-Compose SVG Paths
- **Observed in:** `BackgroundParticles.kt`, `drawing.kt`
- **How it works:**
  - `String.asPath(density, width, height)` converts compact SVG path data via `androidx.compose.ui.graphics.vector.PathParser` + `Matrix` scaling — **100% pure Compose UI, fully KMP-safe**.
  - `BackgroundParticles` drives ambient floating shapes via `withFrameMillis` using a fixed-capacity `ArrayList` + `ArrayDeque` **object pool** (zero GC pressure per frame) and sinusoidal drift (`period * sin(amplitude * x)`).
- **Application in `persona-ui`:** Extract `parseSvgPath(density, ...)` as an internal utility in `:persona-ui:core`, and offer an optional `PersonaParticleField` atmospheric overlay for `PersonaBackdrop` (disabled when `LocalPersonaReducedMotion.current == true`).

### 1.7 Stepped Organic Comic Loader & Connecting Spine
- **Observed in:** `TypingIndicator.kt`, `connectingLineModifier.kt`
- **How it works:**
  - `TypingIndicator` avoids smooth sine-wave M3 spinners, instead toggling 3 slightly irregular hand-drawn SVG dots on a punchy stepped cadence (`300ms` on, `100ms` cascade off) inside a tilted speech bubble.
  - `drawConnectingLine` renders an animated, alternating-shift jagged black ribbon connecting consecutive list rows (ideal as an optional `Modifier.personaConnectingSpine` for timelines, feeds, and steppers).

---

## 2. Demo-App Shortcuts We Must Fix for `persona-ui`

| Pattern in `persona-im` | Risk for a Publishable KMP Library | `persona-ui` Mitigation |
|---|---|---|
| **Android-only imports** (`android.graphics.BlurMaskFilter` in `connectingLineModifier.kt`; `Resources` / `R.drawable.*` in `Portraits.kt`) | Breaks iOS & Desktop KMP compilation | Zero `android.graphics.*` or `R.*` in `:persona-ui:*`. Use pure Compose UI drawing (hard offset polygon shadows need no blur) and Compose Multiplatform Resources. |
| **Unseeded `Random.nextFloat()`** (`Portraits.kt`, `TypingIndicator.kt`, `TranscriptState.kt`) | Breaks deterministic screenshot golden tests and causes jitter across recompositions/process death | Introduce **seeded deterministic jitter** (`PersonaJitter` via `Random(seed = key.hashCode())`) and deterministic index presets (`PersonaCutouts.alternating(index)`). |
| **Shape/Outline allocations inside `drawBehind`** (`Avatar.kt`, `SeasonMenu.kt`) | Allocates `GenericShape` + `Path` + `Outline` on every draw frame | Enforce `Modifier.drawWithCache` across every custom draw modifier (following `Entry.kt`'s good pattern). |
| **Magic fixed-dp polygon vertices & hardcoded inner padding** (`31.7.dp`, `padding(start = 42.dp, ...)`) | Doesn't adapt cleanly to responsive widths or `fontScale = 2.0x` | Parameterize shapes with clamped `CutoutSpec` edge offsets and compute safe inscribed padding mathematically. |
| **Stray Material 3 `Text` imports** (`Entry.kt`, `Reply.kt`, `SeasonMenu.kt`) | Pulls in `material3` needlessly | Use `PersonaText` on `BasicText` exclusively. |
| **Copyrighted Atlus art & proprietary font** (`optima_nova_black.ttf`, character PNGs) | Cannot be legally redistributed in a published library | Ship SIL OFL fonts + generic composable illustration slots (`heroArt`, `mascot`, `avatarContent`). |
| **Missing semantics, focus frames & reduced-motion checks** (`indication = null`, infinite loops unconditionally running) | Fails accessibility audits and Desktop keyboard UX | Provide `PersonaIndication` (`IndicationNodeFactory`), full `Role`/semantics, ≥`48.dp` hit targets, and `LocalPersonaReducedMotion` gating on particles/choreographies. |
| **Hardcoded single accent color** (`PersonaRed`) | Locks consumers into red-only styling | Multi-palette semantic `PersonaColors` from Day 1. |
