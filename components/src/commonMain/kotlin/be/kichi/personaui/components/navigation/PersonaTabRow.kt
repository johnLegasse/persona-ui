package be.kichi.personaui.components.navigation

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastForEach
import androidx.compose.ui.util.fastMap
import be.kichi.personaui.core.feedback.PersonaFeedbackEvent
import be.kichi.personaui.core.primitive.PersonaText
import be.kichi.personaui.core.shape.CutoutSpec
import be.kichi.personaui.core.shape.SlantedCutoutShape
import be.kichi.personaui.core.surface.PersonaSurface
import be.kichi.personaui.core.theme.PersonaBorderStyle
import be.kichi.personaui.core.theme.PersonaShadowSpec
import be.kichi.personaui.core.theme.PersonaTheme
import kotlinx.collections.immutable.ImmutableList

private val TabMinHeight: Dp = 48.dp
private val TabIndicatorHeight: Dp = 5.dp
private val TabIndicatorSkewX: Dp = 6.dp
private val TabIndicatorInset: Dp = 8.dp
private val TabBottomRuleHeight: Dp = 2.dp
private val TabBadgeCutoutSpec: CutoutSpec = CutoutSpec(
    topStartOffsetX = 3.dp,
    bottomEndOffsetX = 3.dp,
)

/**
 * Tab definition displayed inside [PersonaTabRow] and [PersonaScrollableTabRow].
 */
@Immutable
public data class PersonaTabItem(
    public val id: String,
    public val label: String,
    public val badgeText: String? = null,
    public val enabled: Boolean = true,
    public val icon: (@Composable () -> Unit)? = null,
)

/**
 * Surface contrast styles for [PersonaTabRow] and [PersonaScrollableTabRow].
 */
@Immutable
public enum class PersonaTabRowStyle {
    /** Pitch-dark obsidian tab strip with light bottom rule and vivid active slash indicator. */
    DarkStrip,

    /** Crisp paper tab strip with ink bottom rule and vivid active slash indicator. */
    PaperStrip,
}

/**
 * Resolves the active index matching [selectedId] within [tabs], clamping safely to `0` when
 * [tabs] is non-empty and `-1` when empty.
 */
public fun resolveSelectedTabIndex(
    tabs: List<PersonaTabItem>,
    selectedId: String,
): Int {
    if (tabs.isEmpty()) return -1
    val found = tabs.indexOfFirst { it.id == selectedId }
    return if (found >= 0) found else 0
}

/**
 * Computes the inset `(startPx, widthPx)` horizontal span for the skewed active tab indicator,
 * clamping safely for narrow tabs.
 */
public fun computeTabIndicatorSegment(
    tabLeftPx: Float,
    tabWidthPx: Float,
    insetPx: Float,
): Pair<Float, Float> {
    val safeWidth = tabWidthPx.coerceAtLeast(0f)
    val clampedInset = insetPx.coerceIn(0f, safeWidth * 0.35f)
    val start = tabLeftPx + clampedInset
    val width = (safeWidth - (clampedInset * 2f)).coerceAtLeast(0f)
    return start to width
}

/**
 * Fixed equal-width Persona horizontal tab strip with a sliding skewed `accentPrimary` indicator
 * bar drawn in the Draw phase, optional leading icons, and optional slanted count badges.
 *
 * Distinct from [be.kichi.personaui.components.control.PersonaSegmentedControl]: suited for
 * section tabs across content panes rather than compact pill toggles.
 */
@Composable
public fun PersonaTabRow(
    tabs: ImmutableList<PersonaTabItem>,
    selectedId: String,
    onSelect: (PersonaTabItem) -> Unit,
    modifier: Modifier = Modifier,
    style: PersonaTabRowStyle = PersonaTabRowStyle.DarkStrip,
) {
    if (tabs.isEmpty()) return

    val motion = PersonaTheme.motion
    val reducedMotion = PersonaTheme.reducedMotion
    val feedback = PersonaTheme.feedback
    val palette = resolveTabRowPalette(style)

    val selectedIndex = resolveSelectedTabIndex(tabs, selectedId)
    val animatedIndexState: State<Float> = animateFloatAsState(
        targetValue = selectedIndex.toFloat(),
        animationSpec = if (reducedMotion) motion.fastTween(0) else motion.snapSpring(),
        label = "PersonaTabRowSelection",
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(palette.backgroundColor)
            .fixedTabIndicatorOverlay(
                tabCount = tabs.size,
                animatedIndex = { animatedIndexState.value },
                indicatorColor = palette.indicatorColor,
                ruleColor = palette.ruleColor,
            )
            .selectableGroup(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        tabs.forEachIndexed { index, tab ->
            val isSelected = index == selectedIndex
            PersonaTabCell(
                tab = tab,
                selected = isSelected,
                palette = palette,
                onClick = {
                    if (!isSelected) {
                        feedback.trigger(PersonaFeedbackEvent.Select)
                        onSelect(tab)
                    }
                },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

/**
 * Horizontally scrollable Persona tab strip supporting 4–12+ variable-width tabs with automatic
 * scroll-into-view and a sliding skewed `accentPrimary` indicator bar.
 */
@Composable
public fun PersonaScrollableTabRow(
    tabs: ImmutableList<PersonaTabItem>,
    selectedId: String,
    onSelect: (PersonaTabItem) -> Unit,
    modifier: Modifier = Modifier,
    style: PersonaTabRowStyle = PersonaTabRowStyle.DarkStrip,
    edgePadding: Dp = 12.dp,
    tabSpacing: Dp = 4.dp,
) {
    if (tabs.isEmpty()) return

    val motion = PersonaTheme.motion
    val reducedMotion = PersonaTheme.reducedMotion
    val feedback = PersonaTheme.feedback
    val density = LocalDensity.current
    val palette = resolveTabRowPalette(style)
    val scrollState = rememberScrollState()

    val selectedIndex = resolveSelectedTabIndex(tabs, selectedId)
    val measuredLefts = remember(tabs.size) { FloatArray(tabs.size) }
    val measuredWidths = remember(tabs.size) { FloatArray(tabs.size) }
    var targetLeftPx by remember { mutableFloatStateOf(0f) }
    var targetWidthPx by remember { mutableFloatStateOf(0f) }

    val animatedLeftState: State<Float> = animateFloatAsState(
        targetValue = targetLeftPx,
        animationSpec = if (reducedMotion) motion.fastTween(0) else motion.snapSpring(),
        label = "PersonaScrollableTabLeft",
    )
    val animatedWidthState: State<Float> = animateFloatAsState(
        targetValue = targetWidthPx,
        animationSpec = if (reducedMotion) motion.fastTween(0) else motion.snapSpring(),
        label = "PersonaScrollableTabWidth",
    )

    LaunchedEffect(selectedIndex, targetLeftPx, targetWidthPx) {
        if (targetWidthPx <= 0f) return@LaunchedEffect
        val scrollPaddingPx = with(density) { 48.dp.toPx() }
        val desiredScroll = (targetLeftPx - scrollPaddingPx).toInt().coerceAtLeast(0)
        if (reducedMotion) {
            scrollState.scrollTo(desiredScroll)
        } else {
            scrollState.animateScrollTo(desiredScroll)
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(palette.backgroundColor)
            .drawWithCache {
                val rulePx = TabBottomRuleHeight.toPx()
                onDrawBehind {
                    drawLine(
                        color = palette.ruleColor,
                        start = Offset(0f, size.height - rulePx / 2f),
                        end = Offset(size.width, size.height - rulePx / 2f),
                        strokeWidth = rulePx,
                    )
                }
            },
    ) {
        ScrollableTabStripLayout(
            edgePadding = edgePadding,
            tabSpacing = tabSpacing,
            modifier = Modifier
                .horizontalScroll(scrollState)
                .scrollableTabIndicatorOverlay(
                    animatedLeft = { animatedLeftState.value },
                    animatedWidth = { animatedWidthState.value },
                    indicatorColor = palette.indicatorColor,
                )
                .selectableGroup(),
        ) {
            tabs.forEachIndexed { index, tab ->
                val isSelected = index == selectedIndex
                PersonaTabCell(
                    tab = tab,
                    selected = isSelected,
                    palette = palette,
                    onClick = {
                        if (!isSelected) {
                            feedback.trigger(PersonaFeedbackEvent.Select)
                            onSelect(tab)
                        }
                    },
                    modifier = Modifier.onPlaced { coords ->
                        val left = coords.positionInParent().x
                        val width = coords.size.width.toFloat()
                        measuredLefts[index] = left
                        measuredWidths[index] = width
                        if (index == selectedIndex) {
                            targetLeftPx = left
                            targetWidthPx = width
                        }
                    },
                )
            }
        }
    }

    LaunchedEffect(selectedIndex, tabs) {
        if (selectedIndex in measuredLefts.indices && measuredWidths[selectedIndex] > 0f) {
            targetLeftPx = measuredLefts[selectedIndex]
            targetWidthPx = measuredWidths[selectedIndex]
        }
    }
}

@Composable
private fun ScrollableTabStripLayout(
    edgePadding: Dp,
    tabSpacing: Dp,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Layout(
        content = content,
        modifier = modifier,
    ) { measurables, constraints ->
        val edgePx = edgePadding.roundToPx()
        val gapPx = tabSpacing.roundToPx()
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val placeables = measurables.fastMap { it.measure(loose) }
        val totalContentWidth = placeables.sumOf { it.width } +
            (gapPx * (placeables.size - 1).coerceAtLeast(0)) +
            (edgePx * 2)
        val layoutWidth = totalContentWidth.coerceAtLeast(constraints.minWidth)
        val layoutHeight = (placeables.maxOfOrNull { it.height } ?: 0).coerceAtLeast(constraints.minHeight)

        layout(layoutWidth, layoutHeight) {
            var x = edgePx
            placeables.fastForEach { placeable ->
                val y = (layoutHeight - placeable.height) / 2
                placeable.placeRelative(x, y)
                x += placeable.width + gapPx
            }
        }
    }
}

@Composable
private fun PersonaTabCell(
    tab: PersonaTabItem,
    selected: Boolean,
    palette: TabRowPalette,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PersonaTheme.colors
    val interactionSource = remember(tab.id) { MutableInteractionSource() }
    val contentColor = when {
        !tab.enabled -> palette.disabledContentColor
        selected -> palette.selectedContentColor
        else -> palette.unselectedContentColor
    }

    Row(
        modifier = modifier
            .defaultMinSize(minHeight = TabMinHeight)
            .selectable(
                selected = selected,
                enabled = tab.enabled,
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                role = Role.Tab,
                onClick = onClick,
            )
            .padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (tab.icon != null) {
            tab.icon.invoke()
            Spacer(modifier = Modifier.width(5.dp))
        }

        PersonaText(
            text = tab.label,
            style = PersonaTheme.typography.label,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )

        if (!tab.badgeText.isNullOrBlank()) {
            Spacer(modifier = Modifier.width(5.dp))
            PersonaSurface(
                shape = SlantedCutoutShape(TabBadgeCutoutSpec),
                backgroundColor = if (selected) colors.accentPrimary else palette.badgeUnselectedBg,
                contentColor = if (selected) colors.onAccentPrimary else palette.badgeUnselectedFg,
                borderStyle = PersonaBorderStyle.Uniform(
                    width = PersonaTheme.borders.hairline,
                    color = palette.badgeBorderColor,
                ),
                shadow = PersonaShadowSpec.None,
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 1.dp),
                applySafeInsets = false,
            ) {
                PersonaText(
                    text = tab.badgeText,
                    style = PersonaTheme.typography.caption,
                    color = if (selected) colors.onAccentPrimary else palette.badgeUnselectedFg,
                    tabularNumbers = true,
                    maxLines = 1,
                )
            }
        }
    }
}

private fun Modifier.fixedTabIndicatorOverlay(
    tabCount: Int,
    animatedIndex: () -> Float,
    indicatorColor: Color,
    ruleColor: Color,
): Modifier = drawWithCache {
    val indicatorHeightPx = TabIndicatorHeight.toPx()
    val skewPx = TabIndicatorSkewX.toPx()
    val insetPx = TabIndicatorInset.toPx()
    val rulePx = TabBottomRuleHeight.toPx()
    val indicatorPath = Path()

    onDrawWithContent {
        drawContent()
        drawLine(
            color = ruleColor,
            start = Offset(0f, size.height - rulePx / 2f),
            end = Offset(size.width, size.height - rulePx / 2f),
            strokeWidth = rulePx,
        )
        if (tabCount <= 0) return@onDrawWithContent
        val cellWidth = size.width / tabCount.toFloat()
        val rawIdx = animatedIndex().coerceIn(0f, (tabCount - 1).toFloat())
        val effectiveIdx = if (layoutDirection == LayoutDirection.Rtl) {
            (tabCount - 1).toFloat() - rawIdx
        } else {
            rawIdx
        }
        val (startX, width) = computeTabIndicatorSegment(
            tabLeftPx = effectiveIdx * cellWidth,
            tabWidthPx = cellWidth,
            insetPx = insetPx,
        )
        if (width > 0f) {
            drawSkewedIndicator(
                path = indicatorPath,
                startX = startX,
                width = width,
                bottomY = size.height,
                heightPx = indicatorHeightPx,
                skewPx = skewPx,
                color = indicatorColor,
            )
        }
    }
}

private fun Modifier.scrollableTabIndicatorOverlay(
    animatedLeft: () -> Float,
    animatedWidth: () -> Float,
    indicatorColor: Color,
): Modifier = drawWithCache {
    val indicatorHeightPx = TabIndicatorHeight.toPx()
    val skewPx = TabIndicatorSkewX.toPx()
    val insetPx = TabIndicatorInset.toPx()
    val indicatorPath = Path()

    onDrawWithContent {
        drawContent()
        val tabWidth = animatedWidth()
        if (tabWidth <= 0f) return@onDrawWithContent
        val (startX, width) = computeTabIndicatorSegment(
            tabLeftPx = animatedLeft(),
            tabWidthPx = tabWidth,
            insetPx = insetPx,
        )
        if (width > 0f) {
            drawSkewedIndicator(
                path = indicatorPath,
                startX = startX,
                width = width,
                bottomY = size.height,
                heightPx = indicatorHeightPx,
                skewPx = skewPx,
                color = indicatorColor,
            )
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSkewedIndicator(
    path: Path,
    startX: Float,
    width: Float,
    bottomY: Float,
    heightPx: Float,
    skewPx: Float,
    color: Color,
) {
    val clampedSkew = skewPx.coerceAtMost(width * 0.25f)
    val topY = (bottomY - heightPx).coerceAtLeast(0f)
    path.rewind()
    path.moveTo(startX + clampedSkew, topY)
    path.lineTo(startX + width, topY)
    path.lineTo(startX + width - clampedSkew, bottomY)
    path.lineTo(startX, bottomY)
    path.close()
    drawPath(path = path, color = color)
}

private data class TabRowPalette(
    val backgroundColor: Color,
    val selectedContentColor: Color,
    val unselectedContentColor: Color,
    val disabledContentColor: Color,
    val indicatorColor: Color,
    val ruleColor: Color,
    val badgeUnselectedBg: Color,
    val badgeUnselectedFg: Color,
    val badgeBorderColor: Color,
)

@Composable
private fun resolveTabRowPalette(style: PersonaTabRowStyle): TabRowPalette {
    val colors = PersonaTheme.colors
    return when (style) {
        PersonaTabRowStyle.DarkStrip -> TabRowPalette(
            backgroundColor = colors.surfaceDark,
            selectedContentColor = colors.onDark,
            unselectedContentColor = colors.onDarkMuted,
            disabledContentColor = colors.onDarkMuted.copy(alpha = 0.45f),
            indicatorColor = colors.accentPrimary,
            ruleColor = colors.borderOnDark.copy(alpha = 0.28f),
            badgeUnselectedBg = colors.canvasElevated,
            badgeUnselectedFg = colors.onDark,
            badgeBorderColor = colors.borderOnDark.copy(alpha = 0.6f),
        )

        PersonaTabRowStyle.PaperStrip -> TabRowPalette(
            backgroundColor = colors.surfacePaper,
            selectedContentColor = colors.ink,
            unselectedContentColor = colors.onPaperMuted,
            disabledContentColor = colors.onPaperMuted.copy(alpha = 0.45f),
            indicatorColor = colors.accentPrimary,
            ruleColor = colors.borderOnLight,
            badgeUnselectedBg = colors.surfaceDark,
            badgeUnselectedFg = colors.onDark,
            badgeBorderColor = colors.borderOnLight,
        )
    }
}
