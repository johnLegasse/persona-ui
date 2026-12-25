package be.kichi.personaui.components.navigation

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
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

private val ActiveTabPopHeight: Dp = 10.dp
private val ActiveTabSkewX: Dp = 5.dp
private val BaseTopSlant: Dp = 4.dp

/**
 * Persona bottom navigation bar (Ref Screens 1 & 4): a pitch-black angled base bar with a crisp
 * contrast top edge where the selected tab **pops upward** as a skewed `accentPrimary` trapezoid
 * tile with a crisp contrast outline and draw-phase spring animation.
 */
@Composable
public fun PersonaBottomBar(
    items: ImmutableList<PersonaNavItem>,
    selectedId: String,
    onSelect: (PersonaNavItem) -> Unit,
    modifier: Modifier = Modifier,
    windowInsets: WindowInsets = WindowInsets.navigationBars,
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
        label = "PersonaBottomBarSelection",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .personaBottomBarBackground(
                itemCount = items.size,
                animatedIndex = { animatedIndexState.value },
                barColor = colors.surfaceDark,
                activeTileColor = colors.accentPrimary,
                borderColor = colors.borderOnDark,
                shadowColor = colors.shadowColor,
                borderWidth = borders.thin,
            )
            .windowInsetsPadding(windowInsets)
            .padding(top = ActiveTabPopHeight),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .selectableGroup()
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEachIndexed { index, item ->
                val isSelected = index == selectedIndex
                val contentColor = if (isSelected) colors.onAccentPrimary else colors.onDark
                val interactionSource = remember(item.id) { MutableInteractionSource() }

                ProvidePersonaContentColor(contentColor) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 58.dp)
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
                            .padding(
                                top = if (isSelected) 2.dp else 8.dp,
                                bottom = 8.dp,
                                start = 4.dp,
                                end = 4.dp,
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        item.icon()
                        Spacer(modifier = Modifier.height(3.dp))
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
    }
}

private fun Modifier.personaBottomBarBackground(
    itemCount: Int,
    animatedIndex: () -> Float,
    barColor: Color,
    activeTileColor: Color,
    borderColor: Color,
    shadowColor: Color,
    borderWidth: Dp,
): Modifier = drawWithCache {
    val popPx = ActiveTabPopHeight.toPx()
    val slantPx = BaseTopSlant.toPx()
    val skewPx = ActiveTabSkewX.toPx()
    val borderPx = borderWidth.toPx()
    val horizontalInsetPx = 4.dp.toPx()
    val tileSideInsetPx = 3.dp.toPx()
    val shadowOffsetPx = 3.dp.toPx()

    val basePath = Path().apply {
        moveTo(0f, popPx + slantPx)
        lineTo(size.width, popPx)
        lineTo(size.width, size.height)
        lineTo(0f, size.height)
        close()
    }
    val topBevelStart = Offset(0f, popPx + slantPx)
    val topBevelEnd = Offset(size.width, popPx)
    val tilePath = Path()
    val borderStroke = Stroke(width = borderPx, join = StrokeJoin.Miter)

    onDrawBehind {
        // 1. Pitch-black angled base bar + crisp top bevel
        drawPath(path = basePath, color = barColor)
        drawLine(
            color = borderColor,
            start = topBevelStart,
            end = topBevelEnd,
            strokeWidth = borderPx,
        )

        // 2. Popped skewed active tile animated cleanly in the draw phase
        val usableWidth = (size.width - horizontalInsetPx * 2f).coerceAtLeast(1f)
        val slotWidth = usableWidth / itemCount.coerceAtLeast(1)
        val idx = animatedIndex().coerceIn(0f, (itemCount - 1).coerceAtLeast(0).toFloat())
        val left = horizontalInsetPx + (idx * slotWidth) + tileSideInsetPx
        val right = left + slotWidth - (tileSideInsetPx * 2f)
        val topTiltPx = 3.dp.toPx()
        val bottomInsetPx = 3.dp.toPx()

        tilePath.rewind()
        tilePath.moveTo(left + skewPx, topTiltPx)
        tilePath.lineTo(right, 0f)
        tilePath.lineTo(right - skewPx * 0.5f, size.height - bottomInsetPx)
        tilePath.lineTo(left, size.height - bottomInsetPx)
        tilePath.close()

        translate(left = shadowOffsetPx, top = shadowOffsetPx) {
            drawPath(path = tilePath, color = shadowColor)
        }
        drawPath(path = tilePath, color = activeTileColor)
        drawPath(path = tilePath, color = borderColor, style = borderStroke)
    }
}
