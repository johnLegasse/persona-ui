package be.kichi.personaui.components.layout

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.ParentDataModifierNode
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.util.fastMap
import be.kichi.personaui.core.shape.CutoutSpec
import be.kichi.personaui.core.theme.PersonaTheme
import kotlin.math.roundToInt

/**
 * Scope for children of [PersonaSlantedColumn], allowing each child to declare its [CutoutSpec]
 * so the layout can compute exact diagonal gutter packing without collisions.
 */
@Immutable
public interface PersonaSlantedColumnScope {
    /**
     * Associates [spec] with this child so [PersonaSlantedColumn] interlocks adjacent slanted
     * edges with a uniform [gutter] while never overlapping opposite slopes.
     */
    @Stable
    public fun Modifier.slantedItemCutout(spec: CutoutSpec): Modifier
}

private object PersonaSlantedColumnScopeInstance : PersonaSlantedColumnScope {
    override fun Modifier.slantedItemCutout(spec: CutoutSpec): Modifier =
        this.then(SlantedItemParentDataElement(spec))
}

private data class SlantedItemParentDataElement(
    val spec: CutoutSpec,
) : ModifierNodeElement<SlantedItemParentDataNode>() {
    override fun create(): SlantedItemParentDataNode = SlantedItemParentDataNode(spec)

    override fun update(node: SlantedItemParentDataNode) {
        node.spec = spec
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "slantedItemCutout"
        properties["spec"] = spec
    }
}

private val DefaultCutoutSpec: CutoutSpec = CutoutSpec()

private class SlantedItemParentDataNode(
    var spec: CutoutSpec,
) : Modifier.Node(), ParentDataModifierNode {
    override fun Density.modifyParentData(parentData: Any?): Any = spec
}

/**
 * Stacks slanted cutout panels vertically so adjacent diagonal edges interlock cleanly, leaving
 * a consistent comic-panel [gutter] revealing the canvas behind.
 *
 * Tag each child with [PersonaSlantedColumnScope.slantedItemCutout] matching its card/tile
 * [CutoutSpec] for exact diagonal packing.
 */
@Composable
public fun PersonaSlantedColumn(
    modifier: Modifier = Modifier,
    gutter: Dp = PersonaTheme.spacing.gutter,
    content: @Composable PersonaSlantedColumnScope.() -> Unit,
) {
    Layout(
        content = { PersonaSlantedColumnScopeInstance.content() },
        modifier = modifier,
    ) { measurables, constraints ->
        if (measurables.isEmpty()) {
            return@Layout layout(constraints.minWidth, constraints.minHeight) {}
        }

        val childConstraints = constraints.copy(minHeight = 0)
        val placeables = measurables.fastMap { it.measure(childConstraints) }
        val specs = measurables.fastMap { (it.parentData as? CutoutSpec) ?: DefaultCutoutSpec }
        val gutterPx = gutter.toPx()

        val yPositions = IntArray(placeables.size)
        var currentY = 0
        for (i in placeables.indices) {
            yPositions[i] = currentY
            if (i < placeables.lastIndex) {
                val step = computeSlantedStackStep(
                    prevHeightPx = placeables[i].height,
                    nextHeightPx = placeables[i + 1].height,
                    prevSpec = specs[i],
                    nextSpec = specs[i + 1],
                    gutterPx = gutterPx,
                    density = this,
                    layoutDirection = layoutDirection,
                )
                currentY += step
            }
        }

        val totalHeight = (yPositions.last() + placeables.last().height)
            .coerceIn(constraints.minHeight, constraints.maxHeight)
        val totalWidth = placeables.maxOf { it.width }
            .coerceIn(constraints.minWidth, constraints.maxWidth)

        layout(totalWidth, totalHeight) {
            for (i in placeables.indices) {
                placeables[i].placeRelative(x = 0, y = yPositions[i])
            }
        }
    }
}

/**
 * Pure vertical step calculation between two stacked slanted children.
 *
 * Given two linear edges (bottom of previous child, top of next child), their minimum separation
 * across `x in [0, 1]` occurs at one of the two horizontal endpoints. Interlocking by
 * `min(prevBottomLeft + nextTopLeft, prevBottomRight + nextTopRight)` ensures exact [gutterPx]
 * separation at the closest point with zero edge overlap.
 */
internal fun computeSlantedStackStep(
    prevHeightPx: Int,
    nextHeightPx: Int,
    prevSpec: CutoutSpec,
    nextSpec: CutoutSpec,
    gutterPx: Float,
    density: Density,
    layoutDirection: LayoutDirection,
): Int = with(density) {
    val isRtl = layoutDirection == LayoutDirection.Rtl
    val prevMaxY = prevHeightPx * prevSpec.maxOffsetFraction
    val nextMaxY = nextHeightPx * nextSpec.maxOffsetFraction

    val prevBottomLeft = (if (isRtl) prevSpec.bottomEndOffsetY else prevSpec.bottomStartOffsetY)
        .toPx()
        .coerceIn(0f, prevMaxY)
    val prevBottomRight = (if (isRtl) prevSpec.bottomStartOffsetY else prevSpec.bottomEndOffsetY)
        .toPx()
        .coerceIn(0f, prevMaxY)

    val nextTopLeft = (if (isRtl) nextSpec.topEndOffsetY else nextSpec.topStartOffsetY)
        .toPx()
        .coerceIn(0f, nextMaxY)
    val nextTopRight = (if (isRtl) nextSpec.topStartOffsetY else nextSpec.topEndOffsetY)
        .toPx()
        .coerceIn(0f, nextMaxY)

    val safeInterlock = minOf(prevBottomLeft + nextTopLeft, prevBottomRight + nextTopRight)
    (prevHeightPx + gutterPx - safeInterlock).roundToInt().coerceAtLeast(0)
}
