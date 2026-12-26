# Contributing to Persona UI

Thank you for your interest in **Persona UI**!

## Architecture Rules

1. **Foundation-first, Zero Material 3**: `:core`, `:components`, and `:charts` MUST depend only on Compose Foundation / Runtime / UI — never on Material 2, Material 3, or third-party charting libraries.
2. **Explicit Public API**: All library modules enable Kotlin `explicitApi()`. Document new public APIs with concise KDoc.
3. **100% Compose Skippability**: Keep public state classes `@Immutable` / `@Stable`, prefer `ImmutableList` / `ImmutableSet`, defer animation reads to Draw / `graphicsLayer` phases, and verify with `./scripts/analyze-compose-stability.sh`.
4. **WCAG AA Contrast & Reduced Motion**: Honor `LocalPersonaReducedMotion` across animations and verify contrast across all 3 built-in palettes (`PhantomCrimson`, `VelvetBlue`, `MidnightYellow`).

## Local Verification

```bash
# 1. Static analysis (Detekt + Compose rules)
./gradlew :detektCheck

# 2. All unit tests + 24 headless Skia visual regression goldens
./gradlew :core:desktopTest :core:testAndroidHostTest \
          :components:desktopTest :components:testAndroidHostTest \
          :charts:desktopTest :charts:testAndroidHostTest \
          :gallery:desktopTest

# 3. iOS Simulator tests (macOS)
./gradlew :core:iosSimulatorArm64Test :components:iosSimulatorArm64Test :charts:iosSimulatorArm64Test

# 4. Compose stability audit (must stay 100% skippable)
./scripts/analyze-compose-stability.sh

# 5. Standalone Android APK, Desktop & Web (WasmJs) Launchers
./gradlew :gallery-android:assembleDebug :gallery-desktop:compileKotlin :gallery-web:wasmJsBrowserDistribution

# 6. Launch Interactive Desktop or Web Gallery locally
./gradlew :gallery-desktop:run
./gradlew :gallery-web:wasmJsBrowserDevelopmentRun
```

## Updating Visual Goldens

When making intentional visual changes, re-record only the affected golden and inspect the PNG diff carefully before committing:

```bash
./gradlew :gallery:desktopTest -Dpersona.recordGoldens=true --tests "*<test pattern>*"
```

## Regenerating README Media & Motion GIF

All showcase PNGs and `docs/media/persona-motion.gif` are generated deterministically from headless Compose Skia:

```bash
./gradlew :gallery:desktopTest -Dpersona.generateMedia=true --tests "*PersonaMediaGeneratorTest*"
```

## License

By contributing, you agree that your contributions will be licensed under the repository's [MIT + NO CLAUDE License (MITNC-1.0)](LICENSE).
