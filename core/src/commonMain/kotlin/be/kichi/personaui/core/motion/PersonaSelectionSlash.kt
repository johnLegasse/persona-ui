package be.kichi.personaui.core.motion

import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.ObserverModifierNode
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.node.observeReads
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import be.kichi.personaui.core.theme.LocalPersonaColors
import be.kichi.personaui.core.theme.LocalPersonaReducedMotion
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

/**
 * Authentic Persona 5 dual-shard active selection cursor built on [Modifier.Node] + [DrawModifierNode].
 *
 * When [active] is `true`, draws two colliding skewed shards ([secondaryColor] peeking diagonally
 * behind [primaryColor]) oscillating through discrete paper-cut frames at a crisp stepped cadence
 * (`~11–12fps`). Automatically freezes onto frame `0` under [LocalPersonaReducedMotion] and incurs
 * zero idle coroutine or recomposition cost when inactive.
 */
public fun Modifier.personaSelectionSlash(
    active: Boolean,
    primaryColor: Color = Color.Unspecified,
    secondaryColor: Color = Color.Unspecified,
    overhang: Dp = 8.dp,
    stepIntervalMs: Int = 85,
): Modifier = this.then(
    PersonaSelectionSlashElement(
        active = active,
        primaryColor = primaryColor,
        secondaryColor = secondaryColor,
        overhang = overhang,
        stepIntervalMs = stepIntervalMs,
    ),
)

private data class PersonaSelectionSlashElement(
    val active: Boolean,
    val primaryColor: Color,
    val secondaryColor: Color,
    val overhang: Dp,
    val stepIntervalMs: Int,
) : ModifierNodeElement<PersonaSelectionSlashNode>() {
    override fun create(): PersonaSelectionSlashNode = PersonaSelectionSlashNode(
        active = active,
        primaryColor = primaryColor,
        secondaryColor = secondaryColor,
        overhang = overhang,
        stepIntervalMs = stepIntervalMs,
    )

    override fun update(node: PersonaSelectionSlashNode) {
        val tickerChanged = node.active != active || node.stepIntervalMs != stepIntervalMs
        val visualChanged = tickerChanged ||
            node.primaryColor != primaryColor ||
            node.secondaryColor != secondaryColor ||
            node.overhang != overhang
        node.active = active
        node.primaryColor = primaryColor
        node.secondaryColor = secondaryColor
        node.overhang = overhang
        node.stepIntervalMs = stepIntervalMs
        if (tickerChanged) {
            node.syncTicker()
        }
        if (visualChanged) {
            node.invalidateGeometry()
            node.invalidateDraw()
        }
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "personaSelectionSlash"
        properties["active"] = active
        properties["overhang"] = overhang
        properties["stepIntervalMs"] = stepIntervalMs
    }
}

private class PersonaSelectionSlashNode(
    var active: Boolean,
    var primaryColor: Color,
    var secondaryColor: Color,
    var overhang: Dp,
    var stepIntervalMs: Int,
) : Modifier.Node(), DrawModifierNode, CompositionLocalConsumerModifierNode, ObserverModifierNode {

    override val shouldAutoInvalidate: Boolean = false

    private var frameIndex: Int = 0
    private var tickerJob: Job? = null
    private var reducedMotion: Boolean = false

    private val primaryPath = Path()
    private val secondaryPath = Path()
    private var cachedWidth: Float = Float.NaN
    private var cachedHeight: Float = Float.NaN
    private var cachedOverhangPx: Float = Float.NaN
    private var cachedFrameIndex: Int = -1

    override fun onAttach() {
        observeReducedMotion()
        syncTicker()
    }

    override fun onDetach() {
        tickerJob?.cancel()
        tickerJob = null
    }

    override fun onReset() {
        tickerJob?.cancel()
        tickerJob = null
        frameIndex = 0
        invalidateGeometry()
    }

    override fun onObservedReadsChanged() {
        val previous = reducedMotion
        observeReducedMotion()
        if (previous != reducedMotion) {
            syncTicker()
            invalidateDraw()
        }
    }

    private fun observeReducedMotion() {
        observeReads {
            reducedMotion = currentValueOf(LocalPersonaReducedMotion)
        }
    }

    fun invalidateGeometry() {
        cachedFrameIndex = -1
    }

    fun syncTicker() {
        tickerJob?.cancel()
        tickerJob = null
        frameIndex = 0
        invalidateGeometry()
        if (!isAttached || !active) return
        if (reducedMotion || stepIntervalMs <= 0) return

        val interval = stepIntervalMs.coerceAtLeast(40).milliseconds
        tickerJob = coroutineScope.launch {
            while (true) {
                delay(interval)
                frameIndex = (frameIndex + 1) % SlashFrameCount
                invalidateDraw()
            }
        }
    }

    override fun ContentDrawScope.draw() {
        if (active && size.width > 0f && size.height > 0f) {
            val colors = currentValueOf(LocalPersonaColors)
            val resolvedPrimary = if (primaryColor == Color.Unspecified) colors.accentPrimary else primaryColor
            val resolvedSecondary = if (secondaryColor == Color.Unspecified) colors.accentSecondary else secondaryColor
            val overhangPx = overhang.toPx()

            if (
                cachedWidth != size.width ||
                cachedHeight != size.height ||
                cachedOverhangPx != overhangPx ||
                cachedFrameIndex != frameIndex
            ) {
                populateSelectionSlashPaths(
                    size = size,
                    overhangPx = overhangPx,
                    frameIndex = frameIndex,
                    primaryPath = primaryPath,
                    secondaryPath = secondaryPath,
                )
                cachedWidth = size.width
                cachedHeight = size.height
                cachedOverhangPx = overhangPx
                cachedFrameIndex = frameIndex
            }

            drawPath(path = secondaryPath, color = resolvedSecondary)
            drawPath(path = primaryPath, color = resolvedPrimary)
        }
        drawContent()
    }
}

internal const val SlashFrameCount: Int = 4

@Immutable
internal data class SelectionSlashVertices(
    val primary: List<Offset>,
    val secondary: List<Offset>,
)

/**
 * Pure Kotlin stepped-frame vertex generator for [personaSelectionSlash], testable across all KMP
 * host targets without platform `Path` allocation.
 */
internal fun computeSelectionSlashVertices(
    size: Size,
    overhangPx: Float,
    frameIndex: Int,
): SelectionSlashVertices {
    val w = size.width
    val h = size.height
    val f = frameIndex.mod(SlashFrameCount)

    val pTopL = primaryTopLeftX(overhangPx, f)
    val pTopR = primaryTopRightX(w, overhangPx, f)
    val pBotR = primaryBottomRightX(w, overhangPx, f)
    val pBotL = primaryBottomLeftX(overhangPx, f)
    val sShiftY = secondaryShiftY(overhangPx, f)
    val sShiftX = secondaryShiftX(overhangPx, f)

    return SelectionSlashVertices(
        primary = listOf(
            Offset(pTopL, overhangPx * 0.15f),
            Offset(pTopR, -overhangPx * 0.35f),
            Offset(pBotR, h + overhangPx * 0.25f),
            Offset(pBotL, h - overhangPx * 0.1f),
        ),
        secondary = listOf(
            Offset(sShiftX, sShiftY),
            Offset(w * 0.82f + overhangPx * 0.6f, sShiftY * 0.35f),
            Offset(w * 0.68f, h + overhangPx * 0.45f),
            Offset(sShiftX * 0.4f, h - overhangPx * 0.15f),
        ),
    )
}

/**
 * Populates caller-owned [Path] instances in draw phase with zero intermediate list allocations,
 * using `Path.rewind()` to preserve internal path buffers across stepped animation frames.
 */
internal fun populateSelectionSlashPaths(
    size: Size,
    overhangPx: Float,
    frameIndex: Int,
    primaryPath: Path,
    secondaryPath: Path,
) {
    val w = size.width
    val h = size.height
    val f = frameIndex.mod(SlashFrameCount)

    val sShiftY = secondaryShiftY(overhangPx, f)
    val sShiftX = secondaryShiftX(overhangPx, f)

    secondaryPath.rewind()
    secondaryPath.moveTo(sShiftX, sShiftY)
    secondaryPath.lineTo(w * 0.82f + overhangPx * 0.6f, sShiftY * 0.35f)
    secondaryPath.lineTo(w * 0.68f, h + overhangPx * 0.45f)
    secondaryPath.lineTo(sShiftX * 0.4f, h - overhangPx * 0.15f)
    secondaryPath.close()

    primaryPath.rewind()
    primaryPath.moveTo(primaryTopLeftX(overhangPx, f), overhangPx * 0.15f)
    primaryPath.lineTo(primaryTopRightX(w, overhangPx, f), -overhangPx * 0.35f)
    primaryPath.lineTo(primaryBottomRightX(w, overhangPx, f), h + overhangPx * 0.25f)
    primaryPath.lineTo(primaryBottomLeftX(overhangPx, f), h - overhangPx * 0.1f)
    primaryPath.close()
}

private fun primaryTopLeftX(overhangPx: Float, frame: Int): Float = when (frame) {
    0 -> -overhangPx * 0.9f
    1 -> -overhangPx * 1.15f
    2 -> -overhangPx * 0.75f
    else -> -overhangPx * 1.05f
}

private fun primaryTopRightX(width: Float, overhangPx: Float, frame: Int): Float = when (frame) {
    0 -> width + overhangPx * 1.2f
    1 -> width + overhangPx * 0.9f
    2 -> width + overhangPx * 1.35f
    else -> width + overhangPx * 1.0f
}

private fun primaryBottomRightX(width: Float, overhangPx: Float, frame: Int): Float = when (frame) {
    0 -> width + overhangPx * 0.6f
    1 -> width + overhangPx * 0.95f
    2 -> width + overhangPx * 0.45f
    else -> width + overhangPx * 0.8f
}

private fun primaryBottomLeftX(overhangPx: Float, frame: Int): Float = when (frame) {
    0 -> -overhangPx * 0.4f
    1 -> -overhangPx * 0.65f
    2 -> -overhangPx * 0.3f
    else -> -overhangPx * 0.55f
}

private fun secondaryShiftY(overhangPx: Float, frame: Int): Float = when (frame) {
    0 -> -overhangPx * 0.65f
    1 -> -overhangPx * 0.9f
    2 -> -overhangPx * 0.5f
    else -> -overhangPx * 0.8f
}

private fun secondaryShiftX(overhangPx: Float, frame: Int): Float = when (frame) {
    0 -> -overhangPx * 1.1f
    1 -> -overhangPx * 0.8f
    2 -> -overhangPx * 1.25f
    else -> -overhangPx * 0.95f
}
