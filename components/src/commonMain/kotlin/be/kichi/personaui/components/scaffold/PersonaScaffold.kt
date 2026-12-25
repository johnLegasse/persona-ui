package be.kichi.personaui.components.scaffold

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastForEach
import androidx.compose.ui.util.fastMap
import be.kichi.personaui.core.texture.BackdropShard
import be.kichi.personaui.core.texture.HalftoneSpec
import be.kichi.personaui.core.texture.PersonaBackdrop
import be.kichi.personaui.core.texture.PersonaBackdropPreset
import kotlinx.collections.immutable.ImmutableList

@Stable
private class ScaffoldPaddingValues : PaddingValues {
    var start: Dp by mutableStateOf(0.dp)
    var top: Dp by mutableStateOf(0.dp)
    var end: Dp by mutableStateOf(0.dp)
    var bottom: Dp by mutableStateOf(0.dp)

    override fun calculateLeftPadding(layoutDirection: LayoutDirection): Dp =
        if (layoutDirection == LayoutDirection.Ltr) start else end

    override fun calculateTopPadding(): Dp = top

    override fun calculateRightPadding(layoutDirection: LayoutDirection): Dp =
        if (layoutDirection == LayoutDirection.Ltr) end else start

    override fun calculateBottomPadding(): Dp = bottom
}

/**
 * Edge-to-edge Persona screen scaffold coordinating a full-bleed [PersonaBackdrop], optional
 * [topBar], mobile [bottomBar] or tablet/desktop [navigationRail], floating [snackbarHost], and
 * safe inset [PaddingValues] passed into [content].
 *
 * Uses a single-pass multi-content [Layout] with a stable [PaddingValues] holder so bars,
 * backdrop, and content lay out cleanly with zero subcomposition overhead.
 */
@Composable
public fun PersonaScaffold(
    modifier: Modifier = Modifier,
    backdropPreset: PersonaBackdropPreset = PersonaBackdropPreset.CrimsonBurst,
    customShards: ImmutableList<BackdropShard>? = null,
    halftoneSpec: HalftoneSpec = HalftoneSpec.Standard,
    backdropWatermark: String? = null,
    statusBarScrim: Boolean = false,
    contentWindowInsets: WindowInsets = WindowInsets.safeDrawing,
    topBar: (@Composable () -> Unit)? = null,
    bottomBar: (@Composable () -> Unit)? = null,
    navigationRail: (@Composable () -> Unit)? = null,
    floatingActionButton: (@Composable () -> Unit)? = null,
    snackbarHost: (@Composable () -> Unit)? = null,
    content: @Composable (PaddingValues) -> Unit,
) {
    val innerPadding = remember { ScaffoldPaddingValues() }

    Layout(
        modifier = modifier.fillMaxSize(),
        contents = listOf(
            {
                PersonaBackdrop(
                    preset = backdropPreset,
                    customShards = customShards,
                    halftoneSpec = halftoneSpec,
                    watermarkText = backdropWatermark,
                    statusBarScrim = statusBarScrim,
                    modifier = Modifier.fillMaxSize(),
                )
            },
            { navigationRail?.invoke() },
            { topBar?.invoke() },
            { bottomBar?.invoke() },
            { floatingActionButton?.invoke() },
            { snackbarHost?.invoke() },
            { content(innerPadding) },
        ),
    ) { measurables, constraints ->
        val layoutWidth = constraints.maxWidth
        val layoutHeight = constraints.maxHeight
        val looseConstraints = constraints.copy(minWidth = 0, minHeight = 0)

        val backdropPlaceables = measurables[0].fastMap { it.measure(constraints) }
        val railPlaceables = measurables[1].fastMap { it.measure(looseConstraints) }
        val railWidth = railPlaceables.maxOfOrNull { it.width } ?: 0

        val contentAreaConstraints = looseConstraints.copy(
            maxWidth = (layoutWidth - railWidth).coerceAtLeast(0),
        )

        val topBarPlaceables = measurables[2].fastMap { it.measure(contentAreaConstraints) }
        val topBarHeight = topBarPlaceables.maxOfOrNull { it.height } ?: 0

        val bottomBarPlaceables = measurables[3].fastMap { it.measure(contentAreaConstraints) }
        val bottomBarHeight = bottomBarPlaceables.maxOfOrNull { it.height } ?: 0

        val fabPlaceables = measurables[4].fastMap { it.measure(contentAreaConstraints) }
        val fabHeight = fabPlaceables.maxOfOrNull { it.height } ?: 0
        val fabWidth = fabPlaceables.maxOfOrNull { it.width } ?: 0

        val snackbarPlaceables = measurables[5].fastMap { it.measure(contentAreaConstraints) }
        val snackbarHeight = snackbarPlaceables.maxOfOrNull { it.height } ?: 0
        val snackbarWidth = snackbarPlaceables.maxOfOrNull { it.width } ?: 0

        val topInset = if (topBarPlaceables.isEmpty()) {
            contentWindowInsets.getTop(this).toDp()
        } else {
            topBarHeight.toDp()
        }
        val bottomInset = if (bottomBarPlaceables.isEmpty()) {
            contentWindowInsets.getBottom(this).toDp()
        } else {
            bottomBarHeight.toDp()
        }
        val isLtr = layoutDirection == LayoutDirection.Ltr
        val startInset = if (railPlaceables.isEmpty()) {
            val startPx = if (isLtr) {
                contentWindowInsets.getLeft(this, layoutDirection)
            } else {
                contentWindowInsets.getRight(this, layoutDirection)
            }
            startPx.toDp()
        } else {
            0.dp
        }
        val endInset = (
            if (isLtr) {
                contentWindowInsets.getRight(this, layoutDirection)
            } else {
                contentWindowInsets.getLeft(this, layoutDirection)
            }
            ).toDp()

        if (innerPadding.start != startInset) innerPadding.start = startInset
        if (innerPadding.top != topInset) innerPadding.top = topInset
        if (innerPadding.end != endInset) innerPadding.end = endInset
        if (innerPadding.bottom != bottomInset) innerPadding.bottom = bottomInset

        val contentConstraints = contentAreaConstraints.copy(
            minWidth = contentAreaConstraints.maxWidth,
            minHeight = layoutHeight,
        )
        val contentPlaceables = measurables[6].fastMap { it.measure(contentConstraints) }

        layout(layoutWidth, layoutHeight) {
            backdropPlaceables.fastForEach { it.placeRelative(0, 0) }
            contentPlaceables.fastForEach { it.placeRelative(railWidth, 0) }
            topBarPlaceables.fastForEach { it.placeRelative(railWidth, 0) }
            bottomBarPlaceables.fastForEach { it.placeRelative(railWidth, layoutHeight - bottomBarHeight) }
            railPlaceables.fastForEach { it.placeRelative(0, 0) }

            val bottomAnchorPx = if (bottomBarPlaceables.isEmpty()) {
                contentWindowInsets.getBottom(this@Layout)
            } else {
                bottomBarHeight
            }
            val fabMarginPx = 16.dp.roundToPx()
            val endInsetPx = endInset.roundToPx()
            val fabX = (layoutWidth - endInsetPx - fabWidth - fabMarginPx).coerceAtLeast(railWidth)
            val fabY = (layoutHeight - bottomAnchorPx - fabHeight - fabMarginPx).coerceAtLeast(0)
            fabPlaceables.fastForEach { it.placeRelative(fabX, fabY) }

            val snackbarX = railWidth + ((layoutWidth - railWidth - snackbarWidth) / 2).coerceAtLeast(0)
            val snackbarMarginPx = 12.dp.roundToPx()
            val snackbarY = (layoutHeight - bottomAnchorPx - snackbarHeight - snackbarMarginPx).coerceAtLeast(0)
            snackbarPlaceables.fastForEach { it.placeRelative(snackbarX, snackbarY) }
        }
    }
}
