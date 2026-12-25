package be.kichi.personaui.components.callout

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import be.kichi.personaui.core.primitive.PersonaText
import be.kichi.personaui.core.theme.PersonaTheme
import be.kichi.personaui.core.theme.ProvidePersonaContentColor
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

/** Side where the mascot and jagged comic stem sit in [PersonaDialogueCallout]. */
@Immutable
public enum class PersonaDialogueSide {
    Start,
    End,
}

/**
 * Signature Persona comic speech callout (Ref Screen 2 *"You spent 34% more on dining this month!"*,
 * combining `persona-im`'s custom overlap `Layout`, **4-layer painter's algorithm** for jagged
 * speech stems without `Path.op`, and optional dual-axis stem-pivoted pop animation).
 */
@Composable
public fun PersonaDialogueCallout(
    text: String,
    modifier: Modifier = Modifier,
    side: PersonaDialogueSide = PersonaDialogueSide.Start,
    mascotOverlap: Dp = 14.dp,
    backgroundColor: Color = PersonaTheme.colors.surfacePaper,
    contentColor: Color = PersonaTheme.colors.ink,
    borderColor: Color = PersonaTheme.colors.borderOnLight,
    backingShardColor: Color = PersonaTheme.colors.accentPrimary,
    animateEntrance: Boolean = false,
    mascot: (@Composable BoxScope.() -> Unit)? = null,
    badge: (@Composable BoxScope.() -> Unit)? = null,
) {
    PersonaDialogueCallout(
        modifier = modifier,
        side = side,
        mascotOverlap = mascotOverlap,
        backgroundColor = backgroundColor,
        contentColor = contentColor,
        borderColor = borderColor,
        backingShardColor = backingShardColor,
        animateEntrance = animateEntrance,
        mascot = mascot,
        badge = badge,
    ) {
        PersonaText(
            text = text,
            style = PersonaTheme.typography.title,
        )
    }
}

/**
 * Content-slot overload of [PersonaDialogueCallout] for rich dialogue layouts.
 */
@Composable
public fun PersonaDialogueCallout(
    modifier: Modifier = Modifier,
    side: PersonaDialogueSide = PersonaDialogueSide.Start,
    mascotOverlap: Dp = 14.dp,
    backgroundColor: Color = PersonaTheme.colors.surfacePaper,
    contentColor: Color = PersonaTheme.colors.ink,
    borderColor: Color = PersonaTheme.colors.borderOnLight,
    backingShardColor: Color = PersonaTheme.colors.accentPrimary,
    animateEntrance: Boolean = false,
    mascot: (@Composable BoxScope.() -> Unit)? = null,
    badge: (@Composable BoxScope.() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val motion = PersonaTheme.motion
    val reducedMotion = PersonaTheme.reducedMotion

    val scaleXAnim = remember { Animatable(if (animateEntrance && !reducedMotion) 0.35f else 1f) }
    val scaleYAnim = remember { Animatable(if (animateEntrance && !reducedMotion) 0.80f else 1f) }
    val textAlphaAnim = remember { Animatable(if (animateEntrance && !reducedMotion) 0f else 1f) }

    if (animateEntrance && !reducedMotion) {
        LaunchedEffect(Unit) {
            launch { scaleXAnim.animateTo(1f, animationSpec = motion.popTween(motion.standardDurationMs)) }
            launch { scaleYAnim.animateTo(1f, animationSpec = motion.popTween(motion.standardDurationMs)) }
            launch {
                delay(motion.scaledDuration(90).milliseconds)
                textAlphaAnim.animateTo(1f, animationSpec = motion.fastTween(motion.quickDurationMs))
            }
        }
    }

    val measuredMascotHeight = remember { IntArray(1) }

    Layout(
        modifier = modifier.fillMaxWidth(),
        content = {
            if (mascot != null) {
                Box(contentAlignment = Alignment.BottomCenter, content = mascot)
            } else {
                Box {}
            }

            Box {
                ProvidePersonaContentColor(contentColor) {
                    Box(
                        modifier = Modifier
                            .personaDialogueBubble(
                                side = side,
                                showStem = mascot != null,
                                mascotHeightProvider = { measuredMascotHeight[0].toFloat() },
                                backgroundColor = backgroundColor,
                                borderColor = borderColor,
                                backingShardColor = backingShardColor,
                                scaleXProvider = { scaleXAnim.value },
                                scaleYProvider = { scaleYAnim.value },
                            )
                            .padding(
                                start = if (mascot != null && side == PersonaDialogueSide.Start) 44.dp else 22.dp,
                                end = if (mascot != null && side == PersonaDialogueSide.End) 44.dp else 22.dp,
                                top = 16.dp,
                                bottom = 16.dp,
                            )
                            .graphicsLayer { alpha = textAlphaAnim.value },
                        content = content,
                    )
                }

                if (badge != null) {
                    Box(
                        modifier = Modifier.align(Alignment.TopEnd),
                        content = badge,
                    )
                }
            }
        },
    ) { measurables, constraints ->
        val hasMascot = mascot != null
        val overlapPx = if (hasMascot) mascotOverlap.roundToPx() else 0
        val loose = constraints.copy(minWidth = 0, minHeight = 0)

        val mascotPlaceable = measurables[0].measure(loose)
        measuredMascotHeight[0] = mascotPlaceable.height

        val bubbleMaxWidth = (constraints.maxWidth - mascotPlaceable.width + overlapPx).coerceAtLeast(0)
        val bubblePlaceable = measurables[1].measure(loose.copy(maxWidth = bubbleMaxWidth))

        val totalWidth = constraints.maxWidth
        val totalHeight = maxOf(mascotPlaceable.height, bubblePlaceable.height + 6.dp.roundToPx())

        layout(totalWidth, totalHeight) {
            val bubbleY = if (bubblePlaceable.height + 6.dp.roundToPx() > mascotPlaceable.height) {
                4.dp.roundToPx()
            } else {
                (totalHeight - bubblePlaceable.height - 4.dp.roundToPx()).coerceAtLeast(0)
            }

            if (side == PersonaDialogueSide.Start) {
                val bubbleX = (mascotPlaceable.width - overlapPx).coerceAtLeast(0)
                bubblePlaceable.placeRelative(x = bubbleX, y = bubbleY, zIndex = 0f)
                if (hasMascot) {
                    mascotPlaceable.placeRelative(
                        x = 0,
                        y = (totalHeight - mascotPlaceable.height).coerceAtLeast(0),
                        zIndex = 1f,
                    )
                }
            } else {
                val bubbleX = (totalWidth - mascotPlaceable.width + overlapPx - bubblePlaceable.width)
                    .coerceAtLeast(0)
                bubblePlaceable.placeRelative(x = bubbleX, y = bubbleY, zIndex = 0f)
                if (hasMascot) {
                    mascotPlaceable.placeRelative(
                        x = (totalWidth - mascotPlaceable.width).coerceAtLeast(0),
                        y = (totalHeight - mascotPlaceable.height).coerceAtLeast(0),
                        zIndex = 1f,
                    )
                }
            }
        }
    }
}

/**
 * Pure anchor Y calculation for the jagged comic speech stem relative to bubble height and mascot
 * height (adapted from `persona-im`'s `Entry.kt`).
 */
internal fun computeDialogueStemY(
    bubbleHeightPx: Float,
    mascotHeightPx: Float,
): Float {
    if (bubbleHeightPx <= 0f) return 0f
    return if (mascotHeightPx > 0f && bubbleHeightPx > mascotHeightPx) {
        (mascotHeightPx * 0.72f).coerceIn(bubbleHeightPx * 0.25f, bubbleHeightPx * 0.85f)
    } else {
        bubbleHeightPx * 0.78f
    }
}

private fun Modifier.personaDialogueBubble(
    side: PersonaDialogueSide,
    showStem: Boolean,
    mascotHeightProvider: () -> Float,
    backgroundColor: Color,
    borderColor: Color,
    backingShardColor: Color,
    scaleXProvider: () -> Float,
    scaleYProvider: () -> Float,
): Modifier = drawWithCache {
    val stemWidthPx = if (showStem) 22.dp.toPx() else 0f
    val borderInset = 4.dp.toPx()
    val slantY = 6.dp.toPx()
    val slantX = 8.dp.toPx()
    val shardOffsetX = 4.dp.toPx()
    val shardOffsetY = 5.dp.toPx()

    val isStart = side == PersonaDialogueSide.Start
    val bodyLeft = if (isStart) stemWidthPx else 0f
    val bodyRight = if (isStart) size.width else (size.width - stemWidthPx).coerceAtLeast(0f)

    // Outer border polygon
    val outerBox = Path().apply {
        moveTo(bodyLeft + slantX, slantY)
        lineTo(bodyRight, 0f)
        lineTo(bodyRight - slantX, size.height)
        lineTo(bodyLeft, size.height - slantY * 0.8f)
        close()
    }

    // Inner fill polygon with authentic asymmetric Persona hand-cut margins
    val innerBox = Path().apply {
        moveTo(bodyLeft + slantX + borderInset * 1.1f, slantY + borderInset * 0.9f)
        lineTo(bodyRight - borderInset * 1.3f, borderInset * 0.8f)
        lineTo(bodyRight - slantX - borderInset * 1.1f, size.height - borderInset * 1.2f)
        lineTo(bodyLeft + borderInset * 1.2f, size.height - slantY * 0.8f - borderInset * 0.9f)
        close()
    }

    val stemY = computeDialogueStemY(size.height, mascotHeightProvider())
    val outerStem = if (showStem) {
        buildJaggedStemPath(
            attachX = if (isStart) bodyLeft + slantX * 0.6f else bodyRight - slantX * 0.6f,
            tipX = if (isStart) 0f else size.width,
            stemY = stemY,
            heightPx = size.height,
            insetPx = 0f,
        )
    } else {
        null
    }
    val innerStem = if (showStem) {
        buildJaggedStemPath(
            attachX = if (isStart) bodyLeft + slantX * 0.6f + borderInset else bodyRight - slantX * 0.6f - borderInset,
            tipX = if (isStart) borderInset * 1.1f else size.width - borderInset * 1.1f,
            stemY = stemY,
            heightPx = size.height,
            insetPx = borderInset * 0.65f,
        )
    } else {
        null
    }

    val pivot = Offset(
        x = if (isStart) bodyLeft else bodyRight,
        y = stemY,
    )

    onDrawBehind {
        val sx = scaleXProvider()
        val sy = scaleYProvider()

        scale(scaleX = sx, scaleY = sy, pivot = pivot) {
            // Backing accent shard
            translate(left = shardOffsetX, top = shardOffsetY) {
                drawPath(path = outerBox, color = backingShardColor)
            }
            // 4-layer painter's algorithm: outerBox -> outerStem -> innerStem -> innerBox
            drawPath(path = outerBox, color = borderColor)
            outerStem?.let { drawPath(path = it, color = borderColor) }
            innerStem?.let { drawPath(path = it, color = backgroundColor) }
            drawPath(path = innerBox, color = backgroundColor)
        }
    }
}

private fun buildJaggedStemPath(
    attachX: Float,
    tipX: Float,
    stemY: Float,
    heightPx: Float,
    insetPx: Float,
): Path {
    val spanX = attachX - tipX
    val halfBase = (heightPx * 0.17f - insetPx).coerceAtLeast(4f)
    val midX = tipX + spanX * 0.56f
    val zigzagX = tipX + spanX * 0.62f
    val topAttachY = (stemY - halfBase * 1.3f).coerceAtLeast(4f)
    val bottomAttachY = (stemY + halfBase * 0.6f).coerceAtMost(heightPx - 4f)

    return Path().apply {
        moveTo(tipX, stemY)
        lineTo(midX, (stemY - halfBase).coerceAtLeast(2f))
        lineTo(zigzagX, stemY - halfBase * 0.35f)
        lineTo(attachX, topAttachY)
        lineTo(attachX, bottomAttachY)
        lineTo(midX - spanX * 0.1f, (stemY + halfBase * 0.45f).coerceAtMost(heightPx - 2f))
        close()
    }
}
