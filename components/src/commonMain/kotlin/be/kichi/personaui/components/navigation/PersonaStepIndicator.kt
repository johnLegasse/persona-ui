package be.kichi.personaui.components.navigation

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.State
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import be.kichi.personaui.core.feedback.PersonaFeedbackEvent
import be.kichi.personaui.core.primitive.PersonaText
import be.kichi.personaui.core.shape.CutoutSpec
import be.kichi.personaui.core.shape.SlantedCutoutShape
import be.kichi.personaui.core.surface.PersonaSurface
import be.kichi.personaui.core.theme.PersonaBorderStyle
import be.kichi.personaui.core.theme.PersonaShadowSpec
import be.kichi.personaui.core.theme.PersonaTheme
import kotlinx.collections.immutable.ImmutableList

private val StepNodeCutoutSpec = CutoutSpec(
    topStartOffsetY = 2.dp,
    bottomEndOffsetY = 2.dp,
    topStartOffsetX = 4.dp,
    bottomEndOffsetX = 4.dp,
)

private val ConnectorHeight: Dp = 6.dp
private val ConnectorSkewX: Dp = 4.dp

/**
 * Step entry rendered inside [PersonaStepIndicator].
 */
@Immutable
public data class PersonaStepItem(
    public val label: String,
    public val subtitle: String? = null,
)

/**
 * Visual completion state for a single node in [PersonaStepIndicator].
 */
@Immutable
public enum class PersonaStepState {
    Completed,
    Active,
    Upcoming,
}

/**
 * Resolves the [PersonaStepState] for [stepIndex] given the 0-based [currentStep] and optional
 * [allCompleted] flag.
 */
public fun resolveStepState(
    stepIndex: Int,
    currentStep: Int,
    allCompleted: Boolean = false,
): PersonaStepState = when {
    allCompleted || (stepIndex < currentStep) -> PersonaStepState.Completed
    stepIndex == currentStep -> PersonaStepState.Active
    else -> PersonaStepState.Upcoming
}

/**
 * Computes the normalized `[0f, 1f]` progression fraction across [totalSteps] for accessibility
 * range semantics and connector animations.
 */
public fun computeStepProgressFraction(
    currentStep: Int,
    totalSteps: Int,
    allCompleted: Boolean = false,
): Float {
    if (totalSteps <= 1) return if (allCompleted) 1f else 0f
    if (allCompleted) return 1f
    val clamped = currentStep.coerceIn(0, totalSteps - 1)
    return clamped.toFloat() / (totalSteps - 1).toFloat()
}

/**
 * Multi-step Persona wizard / onboarding progress bar featuring skewed numbered cutout nodes,
 * Foundation-drawn completion checkmarks, and animated slanted connector beams.
 *
 * When [onStepClick] is supplied, each step node becomes an accessible interactive jump button.
 */
@Composable
public fun PersonaStepIndicator(
    steps: ImmutableList<PersonaStepItem>,
    currentStep: Int,
    modifier: Modifier = Modifier,
    allCompleted: Boolean = false,
    onStepClick: ((Int) -> Unit)? = null,
    nodeSize: Dp = 34.dp,
    showLabels: Boolean = true,
) {
    if (steps.isEmpty()) return

    val clampedCurrent = currentStep.coerceIn(0, steps.lastIndex)
    val progressFraction = computeStepProgressFraction(
        currentStep = clampedCurrent,
        totalSteps = steps.size,
        allCompleted = allCompleted,
    )
    val feedback = PersonaTheme.feedback

    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics {
                stateDescription = if (allCompleted) {
                    "All ${steps.size} steps completed"
                } else {
                    "Step ${clampedCurrent + 1} of ${steps.size}"
                }
                progressBarRangeInfo = ProgressBarRangeInfo(
                    current = progressFraction,
                    range = 0f..1f,
                )
            },
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            steps.forEachIndexed { index, step ->
                val stepState = resolveStepState(
                    stepIndex = index,
                    currentStep = clampedCurrent,
                    allCompleted = allCompleted,
                )

                StepNode(
                    stepNumber = index + 1,
                    stepState = stepState,
                    nodeSize = nodeSize,
                    contentDescription = "${index + 1}. ${step.label}",
                    onClick = onStepClick?.let { jump ->
                        {
                            feedback.trigger(PersonaFeedbackEvent.Select)
                            jump(index)
                        }
                    },
                )

                if (index < steps.lastIndex) {
                    val isConnectorFilled = allCompleted || (index < clampedCurrent)
                    StepConnectorBeam(
                        filled = isConnectorFilled,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        if (showLabels) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                steps.forEachIndexed { index, step ->
                    val stepState = resolveStepState(
                        stepIndex = index,
                        currentStep = clampedCurrent,
                        allCompleted = allCompleted,
                    )
                    val alignment = when (index) {
                        0 -> Alignment.Start
                        steps.lastIndex -> Alignment.End
                        else -> Alignment.CenterHorizontally
                    }
                    val textAlign = when (index) {
                        0 -> TextAlign.Start
                        steps.lastIndex -> TextAlign.End
                        else -> TextAlign.Center
                    }
                    StepLabelColumn(
                        item = step,
                        stepState = stepState,
                        alignment = alignment,
                        textAlign = textAlign,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun StepNode(
    stepNumber: Int,
    stepState: PersonaStepState,
    nodeSize: Dp,
    contentDescription: String,
    onClick: (() -> Unit)?,
) {
    val colors = PersonaTheme.colors
    val borders = PersonaTheme.borders
    val shape = SlantedCutoutShape(StepNodeCutoutSpec)

    val (bgColor, fgColor, borderColor, borderWidth, shadow) = when (stepState) {
        PersonaStepState.Active -> StepNodeVisuals(
            bgColor = colors.accentPrimary,
            fgColor = colors.onAccentPrimary,
            borderColor = colors.borderOnDark,
            borderWidth = borders.standard,
            shadow = PersonaShadowSpec.Subtle,
        )

        PersonaStepState.Completed -> StepNodeVisuals(
            bgColor = colors.surfacePaper,
            fgColor = colors.accentPrimary,
            borderColor = colors.borderOnLight,
            borderWidth = borders.standard,
            shadow = PersonaShadowSpec.None,
        )

        PersonaStepState.Upcoming -> StepNodeVisuals(
            bgColor = colors.surfaceDark,
            fgColor = colors.onDarkMuted,
            borderColor = colors.borderOnDark.copy(alpha = 0.55f),
            borderWidth = borders.thin,
            shadow = PersonaShadowSpec.None,
        )
    }

    val nodeContent: @Composable androidx.compose.foundation.layout.BoxScope.() -> Unit = {
        if (stepState == PersonaStepState.Completed) {
            StepCheckmarkGlyph(color = fgColor)
        } else {
            PersonaText(
                text = stepNumber.toString(),
                style = PersonaTheme.typography.title,
                color = fgColor,
                tabularNumbers = true,
                maxLines = 1,
            )
        }
    }

    val surfaceModifier = Modifier.size(nodeSize)
    if (onClick != null) {
        Box(
            modifier = Modifier.defaultMinSize(minWidth = 44.dp, minHeight = 44.dp),
            contentAlignment = Alignment.Center,
        ) {
            PersonaSurface(
                onClick = onClick,
                modifier = surfaceModifier.semantics {
                    stateDescription = contentDescription
                },
                shape = shape,
                backgroundColor = bgColor,
                contentColor = fgColor,
                borderStyle = PersonaBorderStyle.Uniform(width = borderWidth, color = borderColor),
                shadow = shadow,
                contentPadding = PaddingValues(0.dp),
                applySafeInsets = false,
                contentAlignment = Alignment.Center,
                role = Role.Button,
                content = nodeContent,
            )
        }
    } else {
        PersonaSurface(
            modifier = surfaceModifier,
            shape = shape,
            backgroundColor = bgColor,
            contentColor = fgColor,
            borderStyle = PersonaBorderStyle.Uniform(width = borderWidth, color = borderColor),
            shadow = shadow,
            contentPadding = PaddingValues(0.dp),
            applySafeInsets = false,
            contentAlignment = Alignment.Center,
            content = nodeContent,
        )
    }
}

@Composable
private fun StepConnectorBeam(
    filled: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = PersonaTheme.colors
    val motion = PersonaTheme.motion
    val reducedMotion = PersonaTheme.reducedMotion

    val fillFraction: State<Float> = animateFloatAsState(
        targetValue = if (filled) 1f else 0f,
        animationSpec = if (reducedMotion) motion.fastTween(0) else motion.fastTween(motion.quickDurationMs),
        label = "PersonaStepConnectorFill",
    )

    val trackColor = colors.borderOnDark.copy(alpha = 0.28f)
    val fillColor = colors.accentPrimary

    Spacer(
        modifier = modifier
            .height(ConnectorHeight)
            .drawWithCache {
                val skew = ConnectorSkewX.toPx().coerceAtMost(size.width * 0.25f)
                val trackPath = Path().apply {
                    moveTo(skew, 0f)
                    lineTo(size.width, 0f)
                    lineTo(size.width - skew, size.height)
                    lineTo(0f, size.height)
                    close()
                }
                val fillPath = Path()

                onDrawBehind {
                    drawPath(path = trackPath, color = trackColor)
                    val fraction = fillFraction.value.coerceIn(0f, 1f)
                    if (fraction > 0f) {
                        val right = size.width * fraction
                        fillPath.rewind()
                        fillPath.moveTo(skew.coerceAtMost(right), 0f)
                        fillPath.lineTo(right, 0f)
                        fillPath.lineTo((right - skew).coerceAtLeast(0f), size.height)
                        fillPath.lineTo(0f, size.height)
                        fillPath.close()
                        drawPath(path = fillPath, color = fillColor)
                    }
                }
            },
    )
}

@Composable
private fun StepLabelColumn(
    item: PersonaStepItem,
    stepState: PersonaStepState,
    alignment: Alignment.Horizontal,
    textAlign: TextAlign,
    modifier: Modifier = Modifier,
) {
    val colors = PersonaTheme.colors
    val labelColor = when (stepState) {
        PersonaStepState.Active -> colors.onDark
        PersonaStepState.Completed -> colors.onDark.copy(alpha = 0.9f)
        PersonaStepState.Upcoming -> colors.onDarkMuted
    }

    Column(
        modifier = modifier,
        horizontalAlignment = alignment,
        verticalArrangement = Arrangement.spacedBy(1.dp),
    ) {
        PersonaText(
            text = item.label,
            style = if (stepState == PersonaStepState.Active) {
                PersonaTheme.typography.label
            } else {
                PersonaTheme.typography.caption
            },
            color = labelColor,
            textAlign = textAlign,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (!item.subtitle.isNullOrBlank()) {
            PersonaText(
                text = item.subtitle,
                style = PersonaTheme.typography.caption,
                color = colors.onDarkMuted,
                textAlign = textAlign,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun StepCheckmarkGlyph(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Spacer(
        modifier = modifier
            .size(16.dp)
            .drawWithCache {
                val stroke = Stroke(
                    width = 2.5.dp.toPx(),
                    cap = StrokeCap.Square,
                    join = StrokeJoin.Miter,
                )
                val path = Path().apply {
                    moveTo(size.width * 0.18f, size.height * 0.52f)
                    lineTo(size.width * 0.42f, size.height * 0.76f)
                    lineTo(size.width * 0.84f, size.height * 0.26f)
                }
                onDrawBehind {
                    drawPath(path = path, color = color, style = stroke)
                }
            },
    )
}

private data class StepNodeVisuals(
    val bgColor: Color,
    val fgColor: Color,
    val borderColor: Color,
    val borderWidth: Dp,
    val shadow: PersonaShadowSpec,
)
