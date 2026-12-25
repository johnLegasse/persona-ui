package be.kichi.personaui.components.input

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import be.kichi.personaui.core.theme.PersonaTheme

/**
 * Skewed parallelogram toggle switch with a snapping angled thumb and guaranteed `>= 48.dp`
 * accessible touch target.
 */
@Composable
public fun PersonaSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    borderColor: Color = PersonaTheme.colors.borderOnDark,
    interactionSource: MutableInteractionSource? = null,
) {
    val colors = PersonaTheme.colors
    val motion = PersonaTheme.motion
    val reducedMotion = PersonaTheme.reducedMotion
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }

    val thumbProgress: State<Float> = animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = if (reducedMotion) motion.fastTween(60) else motion.snapSpring(),
        label = "PersonaSwitchProgress",
    )

    val trackFill = when {
        !enabled -> colors.canvasElevated
        checked -> colors.accentPrimary
        else -> colors.surfaceDark
    }
    val thumbFill = if (checked && enabled) colors.onAccentPrimary else colors.surfacePaper
    val resolvedBorderColor = if (enabled) borderColor else colors.onDarkMuted.copy(alpha = 0.5f)
    val toggleModifier = if (onCheckedChange != null) {
        Modifier.toggleable(
            value = checked,
            enabled = enabled,
            role = Role.Switch,
            interactionSource = resolvedInteraction,
            indication = LocalIndication.current,
            onValueChange = onCheckedChange,
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 56.dp, minHeight = 48.dp)
            .then(toggleModifier),
        contentAlignment = Alignment.Center,
    ) {
        Spacer(
            modifier = Modifier
                .size(width = 56.dp, height = 28.dp)
                .drawWithCache {
                    val w = size.width
                    val h = size.height
                    val skew = 7.dp.toPx()
                    val shadowShift = 2.dp.toPx()
                    val trackStroke = Stroke(width = 2.dp.toPx(), join = StrokeJoin.Miter)
                    val thumbStroke = Stroke(width = 1.5.dp.toPx(), join = StrokeJoin.Miter)
                    val pad = 4.dp.toPx()
                    val thumbW = (w - skew) * 0.44f
                    val travel = (w - skew - pad * 2f - thumbW).coerceAtLeast(0f)
                    val thumbSkew = skew * 0.72f

                    val trackPath = Path().apply {
                        moveTo(skew, 0f)
                        lineTo(w, 0f)
                        lineTo(w - skew, h)
                        lineTo(0f, h)
                        close()
                    }
                    val thumbPath = Path()

                    onDrawBehind {
                        translate(left = shadowShift, top = shadowShift) {
                            drawPath(path = trackPath, color = colors.shadowColor)
                        }
                        drawPath(path = trackPath, color = trackFill)
                        drawPath(path = trackPath, color = resolvedBorderColor, style = trackStroke)

                        val thumbLeft = pad + (travel * thumbProgress.value.coerceIn(0f, 1f))
                        thumbPath.rewind()
                        thumbPath.moveTo(thumbLeft + thumbSkew, pad)
                        thumbPath.lineTo(thumbLeft + thumbSkew + thumbW, pad)
                        thumbPath.lineTo(thumbLeft + thumbW, h - pad)
                        thumbPath.lineTo(thumbLeft, h - pad)
                        thumbPath.close()
                        drawPath(path = thumbPath, color = thumbFill)
                        drawPath(path = thumbPath, color = colors.ink, style = thumbStroke)
                    }
                },
        )
    }
}

/**
 * Skewed ink-bordered checkbox with animated comic checkmark path and `48.dp` minimum touch target.
 */
@Composable
public fun PersonaCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
) {
    val colors = PersonaTheme.colors
    val motion = PersonaTheme.motion
    val reducedMotion = PersonaTheme.reducedMotion
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }

    val checkProgress: State<Float> = animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = if (reducedMotion) motion.fastTween(50) else motion.fastTween(140),
        label = "PersonaCheckboxProgress",
    )

    val boxFill = when {
        !enabled -> colors.canvasElevated
        checked -> colors.accentPrimary
        else -> colors.surfacePaper
    }
    val checkColor = if (enabled) colors.onAccentPrimary else colors.onDarkMuted
    val borderColor = if (checked && enabled) colors.borderOnDark else colors.borderOnLight

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Checkbox,
                interactionSource = resolvedInteraction,
                indication = LocalIndication.current,
                onValueChange = onCheckedChange,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Spacer(
            modifier = Modifier
                .size(24.dp)
                .drawWithCache {
                    val w = size.width
                    val h = size.height
                    val skew = 3.dp.toPx()
                    val shadowShift = 2.dp.toPx()
                    val boxStroke = Stroke(width = 2.dp.toPx(), join = StrokeJoin.Miter)
                    val checkStroke = Stroke(
                        width = 3.dp.toPx(),
                        cap = StrokeCap.Square,
                        join = StrokeJoin.Miter,
                    )
                    val p0 = Offset(w * 0.22f, h * 0.52f)
                    val p1 = Offset(w * 0.44f, h * 0.74f)
                    val p2 = Offset(w * 0.80f, h * 0.26f)

                    val boxPath = Path().apply {
                        moveTo(skew, 1.dp.toPx())
                        lineTo(w, 0f)
                        lineTo(w - skew, h)
                        lineTo(0f, h - 1.dp.toPx())
                        close()
                    }
                    val checkPath = Path()

                    onDrawBehind {
                        translate(left = shadowShift, top = shadowShift) {
                            drawPath(path = boxPath, color = colors.shadowColor)
                        }
                        drawPath(path = boxPath, color = boxFill)
                        drawPath(path = boxPath, color = borderColor, style = boxStroke)

                        val p = checkProgress.value.coerceIn(0f, 1f)
                        if (p > 0f) {
                            checkPath.rewind()
                            checkPath.moveTo(p0.x, p0.y)
                            if (p <= 0.45f) {
                                val f = p / 0.45f
                                checkPath.lineTo(p0.x + (p1.x - p0.x) * f, p0.y + (p1.y - p0.y) * f)
                            } else {
                                val f = (p - 0.45f) / 0.55f
                                checkPath.lineTo(p1.x, p1.y)
                                checkPath.lineTo(p1.x + (p2.x - p1.x) * f, p1.y + (p2.y - p1.y) * f)
                            }
                            drawPath(path = checkPath, color = checkColor, style = checkStroke)
                        }
                    }
                },
        )
    }
}

/**
 * Angular diamond radio button with popping `accentPrimary` core and `48.dp` minimum touch target.
 */
@Composable
public fun PersonaRadioButton(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
) {
    val colors = PersonaTheme.colors
    val motion = PersonaTheme.motion
    val reducedMotion = PersonaTheme.reducedMotion
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }

    val coreScale: State<Float> = animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = if (reducedMotion) motion.fastTween(50) else motion.snapSpring(),
        label = "PersonaRadioCore",
    )

    val outerFill = if (enabled) colors.surfacePaper else colors.canvasElevated
    val borderColor = if (selected && enabled) colors.accentPrimary else colors.borderOnLight

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .selectable(
                selected = selected,
                enabled = enabled,
                role = Role.RadioButton,
                interactionSource = resolvedInteraction,
                indication = LocalIndication.current,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        val innerFillColor = if (enabled) colors.accentPrimary else colors.onDarkMuted
        Spacer(
            modifier = Modifier
                .size(24.dp)
                .drawWithCache {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val r = (size.minDimension / 2f) - 1.dp.toPx()
                    val shadowShift = 2.dp.toPx()
                    val outerStroke = Stroke(width = 2.2.dp.toPx(), join = StrokeJoin.Miter)

                    val outerDiamond = Path().apply {
                        moveTo(cx, cy - r)
                        lineTo(cx + r, cy)
                        lineTo(cx, cy + r)
                        lineTo(cx - r, cy)
                        close()
                    }
                    val innerDiamond = Path()

                    onDrawBehind {
                        translate(left = shadowShift, top = shadowShift) {
                            drawPath(path = outerDiamond, color = colors.shadowColor)
                        }
                        drawPath(path = outerDiamond, color = outerFill)
                        drawPath(path = outerDiamond, color = borderColor, style = outerStroke)

                        val innerR = r * 0.52f * coreScale.value.coerceIn(0f, 1.15f)
                        if (innerR > 0.5f) {
                            innerDiamond.rewind()
                            innerDiamond.moveTo(cx, cy - innerR)
                            innerDiamond.lineTo(cx + innerR, cy)
                            innerDiamond.lineTo(cx, cy + innerR)
                            innerDiamond.lineTo(cx - innerR, cy)
                            innerDiamond.close()
                            drawPath(path = innerDiamond, color = innerFillColor)
                        }
                    }
                },
        )
    }
}
