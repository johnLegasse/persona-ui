package be.kichi.personaui.core.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.LayoutModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.node.invalidatePlacement
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import be.kichi.personaui.core.theme.LocalPersonaMotion
import be.kichi.personaui.core.theme.LocalPersonaReducedMotion
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

/**
 * Staggered diagonal cut-in entrance modifier built on [Modifier.Node] + [LayoutModifierNode].
 *
 * Reads animated state strictly inside `placeWithLayer` (zero per-frame recompositions) and
 * honors [LocalPersonaReducedMotion] by skipping displacement and settling instantly.
 */
public fun Modifier.personaCutIn(
    visible: Boolean = true,
    delayMillis: Int = 0,
    slideOffsetX: Dp = (-28).dp,
    slideOffsetY: Dp = 12.dp,
): Modifier = this.then(
    PersonaCutInElement(
        visible = visible,
        delayMillis = delayMillis,
        slideOffsetX = slideOffsetX,
        slideOffsetY = slideOffsetY,
    ),
)

/**
 * Authentic Persona dual-axis overshoot pop entrance (`scaleX: 0.35 -> 1f`, `scaleY: 0.80 -> 1f`
 * pivoted at [pivot], inspired by `persona-im`'s `Entry.kt`), built on [Modifier.Node].
 */
public fun Modifier.personaDualAxisPop(
    visible: Boolean = true,
    delayMillis: Int = 0,
    pivot: TransformOrigin = TransformOrigin.Center,
): Modifier = this.then(
    PersonaDualAxisPopElement(
        visible = visible,
        delayMillis = delayMillis,
        pivot = pivot,
    ),
)

private data class PersonaCutInElement(
    val visible: Boolean,
    val delayMillis: Int,
    val slideOffsetX: Dp,
    val slideOffsetY: Dp,
) : ModifierNodeElement<PersonaCutInNode>() {
    override fun create(): PersonaCutInNode = PersonaCutInNode(
        visible = visible,
        delayMillis = delayMillis,
        slideOffsetX = slideOffsetX,
        slideOffsetY = slideOffsetY,
    )

    override fun update(node: PersonaCutInNode) {
        val visibilityChanged = node.visible != visible
        val offsetChanged = node.slideOffsetX != slideOffsetX || node.slideOffsetY != slideOffsetY
        node.visible = visible
        node.delayMillis = delayMillis
        node.slideOffsetX = slideOffsetX
        node.slideOffsetY = slideOffsetY
        if (visibilityChanged) {
            node.triggerAnimation()
        }
        if (offsetChanged) {
            node.invalidatePlacement()
        }
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "personaCutIn"
        properties["visible"] = visible
        properties["delayMillis"] = delayMillis
        properties["slideOffsetX"] = slideOffsetX
        properties["slideOffsetY"] = slideOffsetY
    }
}

private class PersonaCutInNode(
    var visible: Boolean,
    var delayMillis: Int,
    var slideOffsetX: Dp,
    var slideOffsetY: Dp,
) : Modifier.Node(), LayoutModifierNode, CompositionLocalConsumerModifierNode {

    override val shouldAutoInvalidate: Boolean = false

    private val progress = Animatable(0f)
    private var animationJob: Job? = null

    override fun onAttach() {
        triggerAnimation()
    }

    override fun onDetach() {
        animationJob?.cancel()
        animationJob = null
    }

    override fun onReset() {
        animationJob?.cancel()
        animationJob = null
    }

    fun triggerAnimation() {
        animationJob?.cancel()
        val reducedMotion = currentValueOf(LocalPersonaReducedMotion)
        val motion = currentValueOf(LocalPersonaMotion)

        animationJob = coroutineScope.launch {
            if (reducedMotion) {
                progress.snapTo(if (visible) 1f else 0f)
            } else {
                if (visible && delayMillis > 0) {
                    delay(motion.scaledDuration(delayMillis).milliseconds)
                }
                progress.animateTo(
                    targetValue = if (visible) 1f else 0f,
                    animationSpec = motion.popTween(motion.revealDurationMs),
                )
            }
        }
    }

    override fun MeasureScope.measure(
        measurable: Measurable,
        constraints: Constraints,
    ): MeasureResult {
        val placeable = measurable.measure(constraints)
        return layout(placeable.width, placeable.height) {
            placeable.placeWithLayer(x = 0, y = 0) {
                val reducedMotion = currentValueOf(LocalPersonaReducedMotion)
                val p = progress.value
                val remaining = 1f - p
                alpha = p.coerceIn(0f, 1f)
                if (!reducedMotion) {
                    translationX = slideOffsetX.toPx() * remaining
                    translationY = slideOffsetY.toPx() * remaining
                }
            }
        }
    }
}

private data class PersonaDualAxisPopElement(
    val visible: Boolean,
    val delayMillis: Int,
    val pivot: TransformOrigin,
) : ModifierNodeElement<PersonaDualAxisPopNode>() {
    override fun create(): PersonaDualAxisPopNode = PersonaDualAxisPopNode(
        visible = visible,
        delayMillis = delayMillis,
        pivot = pivot,
    )

    override fun update(node: PersonaDualAxisPopNode) {
        val visibilityChanged = node.visible != visible
        val pivotChanged = node.pivot != pivot
        node.visible = visible
        node.delayMillis = delayMillis
        node.pivot = pivot
        if (visibilityChanged) {
            node.triggerAnimation()
        }
        if (pivotChanged) {
            node.invalidatePlacement()
        }
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "personaDualAxisPop"
        properties["visible"] = visible
        properties["delayMillis"] = delayMillis
        properties["pivot"] = pivot
    }
}

private class PersonaDualAxisPopNode(
    var visible: Boolean,
    var delayMillis: Int,
    var pivot: TransformOrigin,
) : Modifier.Node(), LayoutModifierNode, CompositionLocalConsumerModifierNode {

    override val shouldAutoInvalidate: Boolean = false

    private val scaleXAnim = Animatable(0.35f)
    private val scaleYAnim = Animatable(0.80f)
    private val alphaAnim = Animatable(0f)
    private var animationJob: Job? = null

    override fun onAttach() {
        triggerAnimation()
    }

    override fun onDetach() {
        animationJob?.cancel()
        animationJob = null
    }

    override fun onReset() {
        animationJob?.cancel()
        animationJob = null
    }

    fun triggerAnimation() {
        animationJob?.cancel()
        val reducedMotion = currentValueOf(LocalPersonaReducedMotion)
        val motion = currentValueOf(LocalPersonaMotion)

        animationJob = coroutineScope.launch {
            if (reducedMotion) {
                scaleXAnim.snapTo(1f)
                scaleYAnim.snapTo(1f)
                alphaAnim.snapTo(if (visible) 1f else 0f)
            } else {
                if (visible && delayMillis > 0) {
                    delay(motion.scaledDuration(delayMillis).milliseconds)
                }
                val targetX = if (visible) 1f else 0.35f
                val targetY = if (visible) 1f else 0.80f
                val targetAlpha = if (visible) 1f else 0f
                launch { scaleXAnim.animateTo(targetX, animationSpec = motion.popTween(motion.standardDurationMs)) }
                launch { scaleYAnim.animateTo(targetY, animationSpec = motion.popTween(motion.standardDurationMs)) }
                launch { alphaAnim.animateTo(targetAlpha, animationSpec = motion.fastTween(motion.quickDurationMs)) }
            }
        }
    }

    override fun MeasureScope.measure(
        measurable: Measurable,
        constraints: Constraints,
    ): MeasureResult {
        val placeable = measurable.measure(constraints)
        return layout(placeable.width, placeable.height) {
            placeable.placeWithLayer(x = 0, y = 0) {
                transformOrigin = pivot
                scaleX = scaleXAnim.value
                scaleY = scaleYAnim.value
                alpha = alphaAnim.value.coerceIn(0f, 1f)
            }
        }
    }
}
