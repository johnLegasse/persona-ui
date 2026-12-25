package be.kichi.personaui.components.control

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import be.kichi.personaui.core.primitive.PersonaText
import be.kichi.personaui.core.theme.PersonaTheme
import kotlinx.collections.immutable.ImmutableList

private val SegmentPopTop: Dp = 6.dp
private val SegmentSkewX: Dp = 8.dp
private val StripTopSlant: Dp = 3.dp

/**
 * Option item displayed inside [PersonaSegmentedControl].
 */
@Immutable
public data class PersonaSegmentOption(
    public val id: String,
    public val label: String,
)

/**
 * Skewed multi-segment selector bar (Ref Screen 2: `1M / 3M / 6M / 1Y`).
 *
 * The active segment renders as an `accentPrimary` skewed parallelogram that **breaks taller**
 * above the paper strip's upper edge and glides smoothly across options in the draw phase.
 */
@Composable
public fun PersonaSegmentedControl(
    options: ImmutableList<PersonaSegmentOption>,
    selectedId: String,
    onSelect: (PersonaSegmentOption) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (options.isEmpty()) return

    val colors = PersonaTheme.colors
    val motion = PersonaTheme.motion
    val reducedMotion = PersonaTheme.reducedMotion
    val borders = PersonaTheme.borders

    val selectedIndex = resolveSelectedSegmentIndex(options, selectedId)
    val animatedIndexState: State<Float> = animateFloatAsState(
        targetValue = selectedIndex.toFloat(),
        animationSpec = if (reducedMotion) motion.fastTween(60) else motion.snapSpring(),
        label = "PersonaSegmentedControlSelection",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .personaSegmentedBackground(
                count = options.size,
                animatedIndex = { animatedIndexState.value },
                stripColor = colors.surfacePaper,
                activeColor = colors.accentPrimary,
                borderColor = colors.borderOnLight,
                activeBorderColor = colors.borderOnLight,
                shadowColor = colors.shadowColor,
                borderWidth = borders.standard,
            )
            .padding(top = SegmentPopTop),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .selectableGroup()
                .padding(horizontal = SegmentSkewX / 2),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            options.forEachIndexed { index, option ->
                val isSelected = index == selectedIndex
                val interactionSource = remember(option.id) { MutableInteractionSource() }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .selectable(
                            selected = isSelected,
                            interactionSource = interactionSource,
                            indication = LocalIndication.current,
                            role = Role.Tab,
                            onClick = { onSelect(option) },
                        )
                        .padding(
                            top = if (isSelected) 0.dp else 4.dp,
                            bottom = 4.dp,
                            start = 4.dp,
                            end = 4.dp,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    PersonaText(
                        text = option.label,
                        style = PersonaTheme.typography.title,
                        color = if (isSelected) colors.onAccentPrimary else colors.ink,
                        tabularNumbers = true,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

internal fun resolveSelectedSegmentIndex(
    options: List<PersonaSegmentOption>,
    selectedId: String,
): Int {
    if (options.isEmpty()) return 0
    return options.indexOfFirst { it.id == selectedId }.coerceAtLeast(0)
}

internal fun computeSegmentBounds(
    totalWidthPx: Float,
    skewPx: Float,
    count: Int,
    animatedIndex: Float,
): Pair<Float, Float> {
    val safeCount = count.coerceAtLeast(1)
    val clampedIndex = animatedIndex.coerceIn(0f, (safeCount - 1).toFloat())
    val usableWidth = (totalWidthPx - skewPx).coerceAtLeast(1f)
    val slotWidth = usableWidth / safeCount
    val left = clampedIndex * slotWidth
    val right = left + slotWidth + skewPx
    return left to right.coerceAtMost(totalWidthPx)
}

private fun Modifier.personaSegmentedBackground(
    count: Int,
    animatedIndex: () -> Float,
    stripColor: Color,
    activeColor: Color,
    borderColor: Color,
    activeBorderColor: Color,
    shadowColor: Color,
    borderWidth: Dp,
): Modifier = drawWithCache {
    val popPx = SegmentPopTop.toPx()
    val skewPx = SegmentSkewX.toPx()
    val slantPx = StripTopSlant.toPx()
    val shadowOffsetX = 3.dp.toPx()
    val shadowOffsetY = 4.dp.toPx()
    val borderStroke = Stroke(width = borderWidth.toPx(), join = StrokeJoin.Miter)

    val stripPath = Path().apply {
        moveTo(skewPx, popPx + slantPx)
        lineTo(size.width, popPx)
        lineTo(size.width - skewPx, size.height)
        lineTo(0f, size.height)
        close()
    }
    val activePath = Path()

    val safeCount = count.coerceAtLeast(1)
    val usableWidth = (size.width - skewPx).coerceAtLeast(1f)
    val slotWidth = usableWidth / safeCount
    val maxIndex = (safeCount - 1).toFloat()

    onDrawBehind {
        translate(left = shadowOffsetX, top = shadowOffsetY) {
            drawPath(path = stripPath, color = shadowColor)
        }
        drawPath(path = stripPath, color = stripColor)
        drawPath(path = stripPath, color = borderColor, style = borderStroke)

        val clampedIndex = animatedIndex().coerceIn(0f, maxIndex)
        val left = clampedIndex * slotWidth
        val right = (left + slotWidth + skewPx).coerceAtMost(size.width)
        activePath.rewind()
        activePath.moveTo(left + skewPx, 0f)
        activePath.lineTo(right, 0f)
        activePath.lineTo((right - skewPx).coerceAtLeast(left), size.height)
        activePath.lineTo(left, size.height)
        activePath.close()

        drawPath(path = activePath, color = activeColor)
        drawPath(path = activePath, color = activeBorderColor, style = borderStroke)
    }
}
