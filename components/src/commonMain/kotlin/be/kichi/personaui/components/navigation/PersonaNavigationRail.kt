package be.kichi.personaui.components.navigation

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import be.kichi.personaui.core.primitive.PersonaText
import be.kichi.personaui.core.theme.PersonaTheme
import be.kichi.personaui.core.theme.ProvidePersonaContentColor
import kotlinx.collections.immutable.ImmutableList

private val RailBaseWidth: Dp = 84.dp
private val RailActivePopWidth: Dp = 10.dp
private val RailItemHeight: Dp = 68.dp
private val RailItemSpacing: Dp = 6.dp

/**
 * Adaptive vertical navigation rail companion to [PersonaBottomBar] for tablet and desktop
 * viewports. Renders a pitch-black angled rail with a crisp end bevel where the active item pops
 * outward as a skewed `accentPrimary` trapezoid tile.
 */
@Composable
public fun PersonaNavigationRail(
    items: ImmutableList<PersonaNavItem>,
    selectedId: String,
    onSelect: (PersonaNavItem) -> Unit,
    modifier: Modifier = Modifier,
    windowInsets: WindowInsets = WindowInsets.systemBars,
    header: (@Composable ColumnScope.() -> Unit)? = null,
    footer: (@Composable ColumnScope.() -> Unit)? = null,
) {
    if (items.isEmpty()) return

    val colors = PersonaTheme.colors
    val motion = PersonaTheme.motion
    val reducedMotion = PersonaTheme.reducedMotion
    val borders = PersonaTheme.borders

    val selectedIndex = items.indexOfFirst { it.id == selectedId }.coerceAtLeast(0)
    val animatedIndexState: State<Float> = animateFloatAsState(
        targetValue = selectedIndex.toFloat(),
        animationSpec = if (reducedMotion) motion.fastTween(60) else motion.snapSpring(),
        label = "PersonaNavigationRailSelection",
    )

    Column(
        modifier = modifier
            .fillMaxHeight()
            .width(RailBaseWidth + RailActivePopWidth)
            .personaRailBaseBackground(
                railColor = colors.surfaceDark,
                borderColor = colors.borderOnDark,
                borderWidth = borders.thin,
            )
            .windowInsetsPadding(windowInsets)
            .padding(vertical = PersonaTheme.spacing.md),
        horizontalAlignment = Alignment.Start,
    ) {
        if (header != null) {
            Box(
                modifier = Modifier
                    .width(RailBaseWidth)
                    .padding(bottom = PersonaTheme.spacing.md),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, content = header)
            }
        }

        Column(
            modifier = Modifier
                .width(RailBaseWidth + RailActivePopWidth)
                .selectableGroup()
                .personaRailActiveIndicator(
                    animatedIndex = { animatedIndexState.value },
                    activeTileColor = colors.accentPrimary,
                    borderColor = colors.borderOnDark,
                    shadowColor = colors.shadowColor,
                    borderWidth = borders.thin,
                ),
            verticalArrangement = Arrangement.spacedBy(RailItemSpacing),
        ) {
            items.forEachIndexed { index, item ->
                val isSelected = index == selectedIndex
                val contentColor = if (isSelected) colors.onAccentPrimary else colors.onDark
                val interactionSource = remember(item.id) { MutableInteractionSource() }

                ProvidePersonaContentColor(contentColor) {
                    Column(
                        modifier = Modifier
                            .width(if (isSelected) RailBaseWidth + RailActivePopWidth else RailBaseWidth)
                            .defaultMinSize(minHeight = RailItemHeight)
                            .selectable(
                                selected = isSelected,
                                interactionSource = interactionSource,
                                indication = LocalIndication.current,
                                role = Role.Tab,
                                onClick = { onSelect(item) },
                            )
                            .semantics {
                                item.contentDescription?.let { contentDescription = it }
                            }
                            .padding(horizontal = 6.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        item.icon()
                        Spacer(modifier = Modifier.height(4.dp))
                        PersonaText(
                            text = item.label,
                            style = PersonaTheme.typography.caption,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        if (footer != null) {
            Spacer(modifier = Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .width(RailBaseWidth)
                    .padding(top = PersonaTheme.spacing.md),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, content = footer)
            }
        }
    }
}

private fun Modifier.personaRailBaseBackground(
    railColor: Color,
    borderColor: Color,
    borderWidth: Dp,
): Modifier = drawWithCache {
    val railWidthPx = RailBaseWidth.toPx()
    val slantPx = 4.dp.toPx()
    val borderPx = borderWidth.toPx()

    val basePath = Path().apply {
        moveTo(0f, 0f)
        lineTo(railWidthPx, 0f)
        lineTo(railWidthPx - slantPx, size.height)
        lineTo(0f, size.height)
        close()
    }
    val edgeTop = Offset(railWidthPx, 0f)
    val edgeBottom = Offset(railWidthPx - slantPx, size.height)

    onDrawBehind {
        drawPath(path = basePath, color = railColor)
        drawLine(
            color = borderColor,
            start = edgeTop,
            end = edgeBottom,
            strokeWidth = borderPx,
        )
    }
}

private fun Modifier.personaRailActiveIndicator(
    animatedIndex: () -> Float,
    activeTileColor: Color,
    borderColor: Color,
    shadowColor: Color,
    borderWidth: Dp,
): Modifier = drawWithCache {
    val itemHeightPx = RailItemHeight.toPx()
    val itemSpacingPx = RailItemSpacing.toPx()
    val stepPx = itemHeightPx + itemSpacingPx
    val skewYPx = 5.dp.toPx()
    val startInsetPx = 4.dp.toPx()
    val shadowOffsetPx = 3.dp.toPx()
    val borderStroke = Stroke(width = borderWidth.toPx(), join = StrokeJoin.Miter)
    val tilePath = Path()

    onDrawBehind {
        val top = animatedIndex() * stepPx
        val bottom = top + itemHeightPx

        tilePath.rewind()
        tilePath.moveTo(startInsetPx, top + skewYPx)
        tilePath.lineTo(size.width, top)
        tilePath.lineTo(size.width - 3.dp.toPx(), bottom - skewYPx * 0.5f)
        tilePath.lineTo(startInsetPx, bottom)
        tilePath.close()

        translate(left = shadowOffsetPx, top = shadowOffsetPx) {
            drawPath(path = tilePath, color = shadowColor)
        }
        drawPath(path = tilePath, color = activeTileColor)
        drawPath(path = tilePath, color = borderColor, style = borderStroke)
    }
}
