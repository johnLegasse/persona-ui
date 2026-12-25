package be.kichi.personaui.components.avatar

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import be.kichi.personaui.core.shape.CutoutSpec
import be.kichi.personaui.core.shape.PersonaCutouts
import be.kichi.personaui.core.shape.PersonaJitter
import be.kichi.personaui.core.shape.PopOutClipShape
import be.kichi.personaui.core.shape.SlantedCutoutShape
import be.kichi.personaui.core.surface.PersonaSurface
import be.kichi.personaui.core.texture.HalftoneSpec
import be.kichi.personaui.core.theme.PersonaBorderStyle
import be.kichi.personaui.core.theme.PersonaShadowSpec
import be.kichi.personaui.core.theme.PersonaTheme
import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

/**
 * 3-layer asymmetric slanted avatar frame inspired by `persona-im`'s `Avatar.kt`:
 * - Stacked `ink` -> `surfacePaper` -> [accentColor] cutout backing
 * - [PopOutClipShape] allowing foreground [content] to break boldly above the slanted top edge
 *   while remaining cleanly clipped along the slanted bottom edge
 * - Optional micro-staggered pop-in reveal anchored at `TransformOrigin(0.5f, 1.15f)`
 */
@Composable
public fun PersonaPopOutAvatar(
    modifier: Modifier = Modifier,
    size: DpSize = DpSize(width = 96.dp, height = 76.dp),
    accentColor: Color = PersonaTheme.colors.accentPrimary,
    cutoutSpec: CutoutSpec = PersonaCutouts.RisingBold,
    halftone: HalftoneSpec? = HalftoneSpec.Subtle,
    animateEntrance: Boolean = false,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = PersonaTheme.colors
    val motion = PersonaTheme.motion
    val reducedMotion = PersonaTheme.reducedMotion

    val frameScale = remember { Animatable(if (animateEntrance && !reducedMotion) 0.65f else 1f) }
    val portraitScale = remember { Animatable(if (animateEntrance && !reducedMotion) 0f else 1f) }

    if (animateEntrance && !reducedMotion) {
        LaunchedEffect(Unit) {
            launch {
                frameScale.animateTo(1f, animationSpec = motion.popTween(motion.revealDurationMs))
            }
            launch {
                delay(motion.scaledDuration(120).milliseconds)
                portraitScale.snapTo(0.8f)
                portraitScale.animateTo(1f, animationSpec = motion.popTween(motion.quickDurationMs))
            }
        }
    }

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = frameScale.value
                scaleY = frameScale.value
            },
        contentAlignment = Alignment.BottomCenter,
    ) {
        PersonaSurface(
            modifier = Modifier.fillMaxSize(),
            shape = SlantedCutoutShape(cutoutSpec),
            backgroundColor = accentColor,
            contentColor = colors.onAccentPrimary,
            borderStyle = PersonaBorderStyle.Layered(
                outerColor = colors.ink,
                outerInsets = PaddingValues(start = 5.dp, top = 3.dp, end = 3.dp, bottom = 5.dp),
                middleColor = colors.surfacePaper,
                middleInsets = PaddingValues(start = 3.dp, top = 2.dp, end = 2.dp, bottom = 3.dp),
            ),
            shadow = PersonaShadowSpec.None,
            halftone = halftone?.copy(color = colors.halftoneOnAccent),
            applySafeInsets = false,
        ) {}

        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(
                    PopOutClipShape(
                        bottomStartOffsetY = cutoutSpec.bottomStartOffsetY + 6.dp,
                        bottomEndOffsetY = cutoutSpec.bottomEndOffsetY + 6.dp,
                        overflowTop = 48.dp,
                        overflowHorizontal = 20.dp,
                    ),
                )
                .graphicsLayer {
                    transformOrigin = TransformOrigin(pivotFractionX = 0.5f, pivotFractionY = 1.15f)
                    scaleX = portraitScale.value
                    scaleY = portraitScale.value
                },
            contentAlignment = Alignment.BottomCenter,
            content = content,
        )
    }
}

/**
 * Participant descriptor rendered inside [PersonaAvatarCluster].
 */
@Immutable
public data class PersonaAvatarClusterItem(
    public val id: String,
    public val accentColor: Color,
    public val content: @Composable BoxScope.() -> Unit,
)

/**
 * Overlapping cluster of tilted avatars inspired by `persona-im`'s `Portraits.kt`.
 *
 * Uses **two-pass Z-ordering**: all dark outer backings are drawn first (`zIndex = 0f`), followed
 * by all white-framed inner portraits (`zIndex = 1f`), so overlapping dark backings never occlude
 * neighboring portraits. Rotations and vertical jitter are deterministically seeded per item `id`.
 */
@Composable
public fun PersonaAvatarCluster(
    items: ImmutableList<PersonaAvatarClusterItem>,
    modifier: Modifier = Modifier,
    avatarSize: DpSize = DpSize(width = 62.dp, height = 68.dp),
    overlap: Dp = 12.dp,
) {
    if (items.isEmpty()) return

    val colors = PersonaTheme.colors
    val itemCount = items.size

    Layout(
        modifier = modifier,
        content = {
            // Pass 1: all dark outer backings
            items.forEach { item ->
                val rotation = PersonaJitter.angleDegrees(item.id, minDegrees = -8f, maxDegrees = 2f)
                PersonaSurface(
                    modifier = Modifier
                        .size(avatarSize)
                        .zIndex(0f)
                        .graphicsLayer { rotationZ = rotation },
                    shape = SlantedCutoutShape(PersonaCutouts.RisingSubtle),
                    backgroundColor = colors.ink,
                    contentColor = colors.onDark,
                    borderStyle = PersonaBorderStyle.None,
                    shadow = PersonaShadowSpec.None,
                    applySafeInsets = false,
                ) {}
            }

            // Pass 2: all framed inner cutouts + portraits
            items.forEach { item ->
                val outerRotation = PersonaJitter.angleDegrees(item.id, minDegrees = -8f, maxDegrees = 2f)
                val innerRotation = outerRotation + PersonaJitter.angleDegrees("${item.id}-inner", -2f, 0f)
                PersonaSurface(
                    modifier = Modifier
                        .size(
                            width = (avatarSize.width - 8.dp).coerceAtLeast(24.dp),
                            height = (avatarSize.height - 8.dp).coerceAtLeast(24.dp),
                        )
                        .zIndex(1f)
                        .graphicsLayer { rotationZ = innerRotation },
                    shape = SlantedCutoutShape(PersonaCutouts.RisingSubtle),
                    backgroundColor = item.accentColor,
                    contentColor = colors.onAccentPrimary,
                    borderStyle = PersonaBorderStyle.Uniform(
                        width = PersonaTheme.borders.standard,
                        color = colors.surfacePaper,
                    ),
                    shadow = PersonaShadowSpec.None,
                    applySafeInsets = false,
                    contentAlignment = Alignment.BottomCenter,
                    content = item.content,
                )
            }
        },
    ) { measurables, constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val backings = measurables.subList(0, itemCount).map { it.measure(loose) }
        val fronts = measurables.subList(itemCount, itemCount * 2).map { it.measure(loose) }

        val overlapPx = overlap.roundToPx()
        val itemW = backings.first().width
        val itemH = backings.first().height
        val stride = (itemW - overlapPx).coerceAtLeast(1)
        val totalWidth = (itemW + stride * (itemCount - 1)).coerceIn(constraints.minWidth, constraints.maxWidth)
        val totalHeight = (itemH + 8.dp.roundToPx()).coerceIn(constraints.minHeight, constraints.maxHeight)

        layout(totalWidth, totalHeight) {
            for (i in 0 until itemCount) {
                val x = i * stride
                val verticalJitterPx = PersonaJitter.angleDegrees("${items[i].id}-y", -3f, 3f).dp.roundToPx()
                val baseY = (4.dp.roundToPx() + verticalJitterPx).coerceIn(0, (totalHeight - itemH).coerceAtLeast(0))
                backings[i].placeRelative(x = x, y = baseY, zIndex = 0f)

                val dx = (backings[i].width - fronts[i].width) / 2
                val dy = (backings[i].height - fronts[i].height) / 2
                fronts[i].placeRelative(x = x + dx, y = baseY + dy, zIndex = 1f)
            }
        }
    }
}
