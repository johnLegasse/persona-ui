package be.kichi.personaui.components.overlay

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import be.kichi.personaui.components.chrome.PersonaTitleRibbon
import be.kichi.personaui.core.shape.CutoutSpec
import be.kichi.personaui.core.shape.SlantedCutoutShape
import be.kichi.personaui.core.surface.PersonaSurface
import be.kichi.personaui.core.theme.PersonaBorderStyle
import be.kichi.personaui.core.theme.PersonaShadowSpec
import be.kichi.personaui.core.theme.PersonaTheme
import kotlinx.coroutines.launch

private val SheetTopSlantSpec: CutoutSpec = CutoutSpec(
    topStartOffsetY = 14.dp,
    topEndOffsetY = 0.dp,
)

/**
 * Custom slanted top-edge Persona bottom sheet with swipe-down drag-to-dismiss, Back/Escape
 * dismissal, bold ink scrim, skewed drag handle, and safe `WindowInsets.navigationBars` padding.
 */
@Composable
public fun PersonaBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    dismissOnBackPress: Boolean = true,
    dismissOnScrimClick: Boolean = true,
    showDragHandle: Boolean = true,
    windowInsets: WindowInsets = WindowInsets.navigationBars,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = PersonaTheme.colors
    val motion = PersonaTheme.motion
    val reducedMotion = PersonaTheme.reducedMotion
    val spacing = PersonaTheme.spacing
    val scope = rememberCoroutineScope()
    val latestDismiss by rememberUpdatedState(onDismissRequest)

    val dragOffsetY = remember { Animatable(0f) }
    val enterProgress = remember { Animatable(if (reducedMotion) 1f else 0f) }

    LaunchedEffect(reducedMotion) {
        if (reducedMotion) {
            enterProgress.snapTo(1f)
        } else {
            enterProgress.animateTo(1f, animationSpec = motion.snapSpring())
        }
    }

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            dismissOnBackPress = dismissOnBackPress,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false,
        ),
    ) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.BottomCenter,
        ) {
            // Bold dark ink scrim (deferred to Draw phase)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        drawRect(colors.ink.copy(alpha = 0.72f * enterProgress.value.coerceIn(0f, 1f)))
                    }
                    .then(
                        if (dismissOnScrimClick) {
                            val scrimInteraction = remember { MutableInteractionSource() }
                            Modifier
                                .semantics { contentDescription = "Dismiss sheet" }
                                .clickable(
                                    interactionSource = scrimInteraction,
                                    indication = null,
                                    onClick = onDismissRequest,
                                )
                        } else {
                            Modifier
                        },
                    ),
            )

            PersonaSurface(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .graphicsLayer {
                        val sheetH = size.height.takeIf { it > 0f } ?: 320f
                        val enterShift = (1f - enterProgress.value) * sheetH
                        translationY = (enterShift + dragOffsetY.value).coerceAtLeast(0f)
                    }
                    .pointerInput(Unit) {
                        var lastVelocityY = 0f
                        detectVerticalDragGestures(
                            onVerticalDrag = { change, dragAmount ->
                                change.consume()
                                lastVelocityY = dragAmount
                                scope.launch {
                                    dragOffsetY.snapTo((dragOffsetY.value + dragAmount).coerceAtLeast(0f))
                                }
                            },
                            onDragEnd = {
                                if (shouldDismissBottomSheet(dragOffsetY.value, size.height.toFloat(), lastVelocityY)) {
                                    latestDismiss()
                                } else {
                                    scope.launch {
                                        dragOffsetY.animateTo(
                                            targetValue = 0f,
                                            animationSpec = if (reducedMotion) motion.fastTween(60) else motion.snapSpring(),
                                        )
                                    }
                                }
                            },
                            onDragCancel = {
                                scope.launch {
                                    dragOffsetY.animateTo(0f, animationSpec = motion.snapSpring())
                                }
                            },
                        )
                    },
                shape = SlantedCutoutShape(SheetTopSlantSpec),
                backgroundColor = colors.surfacePaper,
                contentColor = colors.ink,
                borderStyle = PersonaBorderStyle.Uniform(
                    width = PersonaTheme.borders.bold,
                    color = colors.borderOnLight,
                ),
                shadow = PersonaShadowSpec.None,
                contentPadding = PaddingValues(0.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(windowInsets)
                        .padding(horizontal = spacing.lg, vertical = spacing.md),
                    verticalArrangement = Arrangement.spacedBy(spacing.md),
                ) {
                    if (showDragHandle) {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center,
                        ) {
                            SkewedDragHandle(color = colors.ink)
                        }
                    }

                    if (title != null) {
                        PersonaTitleRibbon(
                            title = title,
                            rotationDegrees = -2f,
                            backgroundColor = colors.surfaceDark,
                            contentColor = colors.onDark,
                            borderStyle = PersonaBorderStyle.Uniform(
                                width = PersonaTheme.borders.thin,
                                color = colors.accentPrimary,
                            ),
                            textStyle = PersonaTheme.typography.title,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 5.dp),
                        )
                    }

                    content()
                }
            }
        }
    }
}

@Composable
private fun SkewedDragHandle(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Spacer(
        modifier = modifier
            .size(width = 48.dp, height = 6.dp)
            .drawWithCache {
                val skew = 5.dp.toPx()
                val path = Path().apply {
                    moveTo(skew, 0f)
                    lineTo(size.width, 0f)
                    lineTo(size.width - skew, size.height)
                    lineTo(0f, size.height)
                    close()
                }
                onDrawBehind {
                    drawPath(path = path, color = color)
                }
            },
    )
}

internal fun shouldDismissBottomSheet(
    dragOffsetPx: Float,
    sheetHeightPx: Float,
    lastDragDeltaPx: Float,
): Boolean {
    if (dragOffsetPx <= 0f) return false
    val heightThreshold = if (sheetHeightPx > 0f) sheetHeightPx * 0.28f else 120f
    return dragOffsetPx >= heightThreshold || (dragOffsetPx > 32f && lastDragDeltaPx > 18f)
}
