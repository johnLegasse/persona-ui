# `:persona-ui:charts`

**Maven artifact:** `be.kichi:persona-ui-charts:0.1.0`

Dedicated, standalone Persona-styled charts and gauges built on `:core` with **zero third-party charting dependencies** and **zero Material 3**.

## Components

- **`PersonaProgressBar` & `PersonaProgressBarWithSummary`**: Skewed parallelogram progress gauge with automatic `>100%` overflow danger treatment and optional tabular summary footer.
- **`PersonaTelemetryGauge` & `PersonaDualTelemetryStrip`**: High-contrast neon-accented (`PersonaTelemetryCyan` / `PersonaTelemetryMagenta`) RPG/HUD gauges with dimmed leading-zero slanted tabular readouts (`068 / 593`) and razor-thin skewed bars.
- **`PersonaBudgetRow`**: Category budget row combining skewed icon sticker, progress bar, spend/cap summary, and over-budget warning triangle.
- **`PersonaSparkline` & `PersonaHeroMetricCard`**: Sharp angular polyline sparkline with vertical fade fill and trace-in animation (respects `LocalPersonaReducedMotion`), paired with a tilted hero balance card.
- **`PersonaLineChart` & `PersonaChartTooltip`**: Dark-grid angular line chart with tap and horizontal drag scrubbing, crimson nodes, and a clamped floating tooltip with bottom pointer notch.
- **`PersonaBarChart`**: Comic-outlined vertical (single & grouped columns with floating `PersonaChartTooltip`) and horizontal (ranked skewed bars) bar chart.
- **`PersonaPieChart` & `PersonaChartLegend`**: Comic ink-outlined pie/donut chart with radial slice pop-out selection synced to an accessible legend.

## Example

```kotlin
PersonaLineChart(
    points = persistentListOf(
        PersonaLinePoint(value = 105f, axisLabel = "Apr 1", tooltipLabel = "$105.00"),
        PersonaLinePoint(value = 198f, axisLabel = "Apr 8", tooltipLabel = "$198.00"),
        PersonaLinePoint(value = 242f, axisLabel = "Apr 15", tooltipLabel = "$142.30"),
        PersonaLinePoint(value = 210f, axisLabel = "Apr 22", tooltipLabel = "$210.00"),
    ),
    selectedIndex = selectedIndex,
    onSelectPoint = { selectedIndex = it },
)
```
