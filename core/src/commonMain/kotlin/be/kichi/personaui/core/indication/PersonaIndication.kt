package be.kichi.personaui.core.indication

import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.interaction.FocusInteraction
import androidx.compose.foundation.interaction.HoverInteraction
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

/**
 * Custom Persona [IndicationNodeFactory] replacing Material's circular ripple with a punchy
 * diagonal comic flash, press-recoil shift, and crisp keyboard/desktop hover-focus border.
 */
@Immutable
public data class PersonaIndication(
    public val flashColor: Color,
    public val focusBorderColor: Color,
    public val recoilX: Dp = 1.5.dp,
    public val recoilY: Dp = 2.dp,
    public val reducedMotion: Boolean = false,
) : IndicationNodeFactory {

    override fun create(interactionSource: InteractionSource): DelegatableNode =
        PersonaIndicationNode(
            interactionSource = interactionSource,
            flashColor = flashColor,
            focusBorderColor = focusBorderColor,
            recoilX = recoilX,
            recoilY = recoilY,
            reducedMotion = reducedMotion,
        )
}

/**
 * Remembers a [PersonaIndication] tuned to the given accent and focus colors.
 */
@Composable
public fun rememberPersonaIndication(
    flashColor: Color,
    focusBorderColor: Color,
    reducedMotion: Boolean = false,
): PersonaIndication = remember(flashColor, focusBorderColor, reducedMotion) {
    PersonaIndication(
        flashColor = flashColor,
        focusBorderColor = focusBorderColor,
        reducedMotion = reducedMotion,
    )
}

private class PersonaIndicationNode(
    private val interactionSource: InteractionSource,
    private val flashColor: Color,
    private val focusBorderColor: Color,
    private val recoilX: Dp,
    private val recoilY: Dp,
    private val reducedMotion: Boolean,
) : Modifier.Node(), DrawModifierNode {

    private var isPressed = false
    private var isHovered = false
    private var isFocused = false
    private val slashPath = Path()

    override fun onAttach() {
        coroutineScope.launch {
            var pressCount = 0
            var hoverCount = 0
            var focusCount = 0
            interactionSource.interactions.collect { interaction ->
                when (interaction) {
                    is PressInteraction.Press -> pressCount++
                    is PressInteraction.Release, is PressInteraction.Cancel -> pressCount = (pressCount - 1).coerceAtLeast(0)
                    is HoverInteraction.Enter -> hoverCount++
                    is HoverInteraction.Exit -> hoverCount = (hoverCount - 1).coerceAtLeast(0)
                    is FocusInteraction.Focus -> focusCount++
                    is FocusInteraction.Unfocus -> focusCount = (focusCount - 1).coerceAtLeast(0)
                }
                val newPressed = pressCount > 0
                val newHovered = hoverCount > 0
                val newFocused = focusCount > 0
                if (newPressed != isPressed || newHovered != isHovered || newFocused != isFocused) {
                    isPressed = newPressed
                    isHovered = newHovered
                    isFocused = newFocused
                    invalidateDraw()
                }
            }
        }
    }

    override fun ContentDrawScope.draw() {
        val shiftX = if (isPressed && !reducedMotion) recoilX.toPx() else 0f
        val shiftY = if (isPressed && !reducedMotion) recoilY.toPx() else 0f

        translate(left = shiftX, top = shiftY) {
            this@draw.drawContent()

            if (isPressed) {
                drawRect(color = flashColor.copy(alpha = 0.22f))
                slashPath.rewind()
                slashPath.moveTo(size.width * 0.62f, 0f)
                slashPath.lineTo(size.width * 0.78f, 0f)
                slashPath.lineTo(size.width * 0.44f, size.height)
                slashPath.lineTo(size.width * 0.28f, size.height)
                slashPath.close()
                drawPath(path = slashPath, color = flashColor.copy(alpha = 0.20f))
            } else if (isHovered) {
                drawRect(color = flashColor.copy(alpha = 0.08f))
            }

            if (isFocused) {
                val strokePx = 2.dp.toPx()
                drawRect(
                    color = focusBorderColor,
                    topLeft = Offset(strokePx / 2f, strokePx / 2f),
                    size = size.copy(
                        width = (size.width - strokePx).coerceAtLeast(0f),
                        height = (size.height - strokePx).coerceAtLeast(0f),
                    ),
                    style = Stroke(width = strokePx, join = StrokeJoin.Miter),
                )
            }
        }
    }
}
