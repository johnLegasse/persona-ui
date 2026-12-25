package be.kichi.personaui.components.overlay

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import be.kichi.personaui.core.motion.personaDualAxisPop
import be.kichi.personaui.core.primitive.PersonaText
import be.kichi.personaui.core.shape.NotchEdge
import be.kichi.personaui.core.shape.NotchedRibbonShape
import be.kichi.personaui.core.shape.PersonaCutouts
import be.kichi.personaui.core.surface.PersonaSurface
import be.kichi.personaui.core.theme.PersonaBorderStyle
import be.kichi.personaui.core.theme.PersonaShadowSpec
import be.kichi.personaui.core.theme.PersonaTheme
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

private val TooltipSpacing: Dp = 6.dp
private val TooltipEdgeMargin: Dp = 10.dp
private val TooltipMaxWidth: Dp = 240.dp
private const val NOTCH_FRACTION_MIN: Float = 0.15f
private const val NOTCH_FRACTION_MAX: Float = 0.85f

/**
 * Preferred vertical anchor placement for [PersonaTooltipBox].
 */
@Immutable
public enum class PersonaTooltipPlacement {
    /** Place above the anchor, automatically flipping below if top viewport space is insufficient. */
    Above,

    /** Place below the anchor, automatically flipping above if bottom viewport space is insufficient. */
    Below,
}

/**
 * Visual contrast presets for [PersonaTooltipBubble] and [PersonaTooltipBox].
 */
@Immutable
public enum class PersonaTooltipStyle {
    /** High-contrast paper callout with ink outline. */
    Paper,

    /** Obsidian callout with crisp light outline. */
    Dark,

    /** Vivid `accentSecondary` discovery callout with ink outline. */
    Accent,
}

/**
 * Resolved popup offset, flipped placement, and horizontal pointer [notchFraction] computed by
 * [computeTooltipPlacement].
 */
@Immutable
public data class PersonaTooltipLayout(
    public val offset: IntOffset,
    public val resolvedPlacement: PersonaTooltipPlacement,
    public val notchFraction: Float,
)

/**
 * Computes screen-clamped coordinates, automatic [PersonaTooltipPlacement] flipping, and dynamic
 * triangular notch alignment so a tooltip bubble always stays on-screen and points directly at its
 * anchor.
 */
public fun computeTooltipPlacement(
    anchorBounds: IntRect,
    windowSize: IntSize,
    popupSize: IntSize,
    preferred: PersonaTooltipPlacement = PersonaTooltipPlacement.Above,
    spacingPx: Int = 0,
    edgeMarginPx: Int = 0,
): PersonaTooltipLayout {
    val spaceAbove = anchorBounds.top - edgeMarginPx
    val spaceBelow = windowSize.height - anchorBounds.bottom - edgeMarginPx
    val neededHeight = popupSize.height + spacingPx

    val resolvedPlacement = when (preferred) {
        PersonaTooltipPlacement.Above -> if ((spaceAbove >= neededHeight) || (spaceAbove >= spaceBelow)) {
            PersonaTooltipPlacement.Above
        } else {
            PersonaTooltipPlacement.Below
        }

        PersonaTooltipPlacement.Below -> if ((spaceBelow >= neededHeight) || (spaceBelow >= spaceAbove)) {
            PersonaTooltipPlacement.Below
        } else {
            PersonaTooltipPlacement.Above
        }
    }

    val rawY = when (resolvedPlacement) {
        PersonaTooltipPlacement.Above -> anchorBounds.top - popupSize.height - spacingPx
        PersonaTooltipPlacement.Below -> anchorBounds.bottom + spacingPx
    }
    val maxY = (windowSize.height - popupSize.height - edgeMarginPx).coerceAtLeast(edgeMarginPx)
    val clampedY = rawY.coerceIn(edgeMarginPx, maxY)

    val anchorCenterX = anchorBounds.left + (anchorBounds.width / 2)
    val rawX = anchorCenterX - (popupSize.width / 2)
    val maxX = (windowSize.width - popupSize.width - edgeMarginPx).coerceAtLeast(edgeMarginPx)
    val clampedX = rawX.coerceIn(edgeMarginPx, maxX)

    val notchFraction = if (popupSize.width > 0) {
        ((anchorCenterX - clampedX).toFloat() / popupSize.width.toFloat())
            .coerceIn(NOTCH_FRACTION_MIN, NOTCH_FRACTION_MAX)
    } else {
        0.5f
    }

    return PersonaTooltipLayout(
        offset = IntOffset(x = clampedX, y = clampedY),
        resolvedPlacement = resolvedPlacement,
        notchFraction = notchFraction,
    )
}

/**
 * Standalone notched comic tooltip bubble styled with [NotchedRibbonShape] and hard offset shadow.
 */
@Composable
public fun PersonaTooltipBubble(
    text: String,
    modifier: Modifier = Modifier,
    title: String? = null,
    notchEdge: NotchEdge = NotchEdge.Bottom,
    notchFraction: Float = 0.5f,
    style: PersonaTooltipStyle = PersonaTooltipStyle.Paper,
    maxWidth: Dp = TooltipMaxWidth,
) {
    val palette = resolveTooltipPalette(style)
    val shape = remember(notchEdge, notchFraction) {
        NotchedRibbonShape(
            cutoutSpec = PersonaCutouts.Rectangle,
            notchWidth = 10.dp,
            notchHeight = 6.dp,
            notchEdge = notchEdge,
            notchFraction = notchFraction.coerceIn(NOTCH_FRACTION_MIN, NOTCH_FRACTION_MAX),
        )
    }

    PersonaSurface(
        modifier = modifier.widthIn(max = maxWidth),
        shape = shape,
        backgroundColor = palette.backgroundColor,
        contentColor = palette.textColor,
        borderStyle = PersonaBorderStyle.Uniform(
            width = PersonaTheme.borders.standard,
            color = palette.borderColor,
        ),
        shadow = PersonaShadowSpec.Subtle,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            if (!title.isNullOrBlank()) {
                PersonaText(
                    text = title,
                    style = PersonaTheme.typography.label,
                    color = palette.titleColor,
                )
            }
            PersonaText(
                text = text,
                style = PersonaTheme.typography.caption,
                color = palette.textColor,
            )
        }
    }
}

/**
 * Anchored Persona comic tooltip wrapper supporting:
 * - **Desktop / Mouse hover** (`PointerEventType.Enter` / `Exit`) when [enableHover] is `true`
 * - **Touch long-press** (without intercepting normal tap clicks on [content]) when
 *   [enableLongPress] is `true`
 * - **Controlled visibility** via optional [visible] + [onDismissRequest]
 *
 * Automatically flips between [PersonaTooltipPlacement.Above] and [PersonaTooltipPlacement.Below]
 * near viewport edges and aims its triangular comic pointer directly at the anchor.
 */
@Composable
public fun PersonaTooltipBox(
    text: String,
    modifier: Modifier = Modifier,
    title: String? = null,
    placement: PersonaTooltipPlacement = PersonaTooltipPlacement.Above,
    style: PersonaTooltipStyle = PersonaTooltipStyle.Paper,
    visible: Boolean? = null,
    onDismissRequest: (() -> Unit)? = null,
    enableHover: Boolean = true,
    enableLongPress: Boolean = true,
    autoDismissMillis: Long = 2_400L,
    content: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    var isHovered by remember { mutableStateOf(false) }
    var isLongPressShown by remember { mutableStateOf(false) }
    var resolvedPlacement by remember(placement) { mutableStateOf(placement) }
    var resolvedNotchFraction by remember { mutableFloatStateOf(0.5f) }

    val isShown = visible ?: (isHovered || isLongPressShown)

    if (visible == null && isLongPressShown && autoDismissMillis > 0L) {
        LaunchedEffect(isLongPressShown) {
            delay(autoDismissMillis.milliseconds)
            isLongPressShown = false
        }
    }

    val spacingPx = with(density) { TooltipSpacing.roundToPx() }
    val edgeMarginPx = with(density) { TooltipEdgeMargin.roundToPx() }
    val positionProvider = remember(placement, spacingPx, edgeMarginPx) {
        object : PopupPositionProvider {
            override fun calculatePosition(
                anchorBounds: IntRect,
                windowSize: IntSize,
                layoutDirection: LayoutDirection,
                popupContentSize: IntSize,
            ): IntOffset {
                val layout = computeTooltipPlacement(
                    anchorBounds = anchorBounds,
                    windowSize = windowSize,
                    popupSize = popupContentSize,
                    preferred = placement,
                    spacingPx = spacingPx,
                    edgeMarginPx = edgeMarginPx,
                )
                resolvedPlacement = layout.resolvedPlacement
                resolvedNotchFraction = layout.notchFraction
                return layout.offset
            }
        }
    }

    val hoverModifier = if (visible == null && enableHover) {
        Modifier.pointerInput(Unit) {
            awaitPointerEventScope {
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    when (event.type) {
                        PointerEventType.Enter -> isHovered = true
                        PointerEventType.Exit -> isHovered = false
                        else -> Unit
                    }
                }
            }
        }
    } else {
        Modifier
    }

    val longPressModifier = if (visible == null && enableLongPress) {
        Modifier.pointerInput(Unit) {
            awaitEachGesture {
                awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                val upBeforeTimeout = withTimeoutOrNull(viewConfiguration.longPressTimeoutMillis) {
                    waitForUpOrCancellation(pass = PointerEventPass.Initial)
                }
                if (upBeforeTimeout == null) {
                    isLongPressShown = true
                }
            }
        }
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .then(hoverModifier)
            .then(longPressModifier),
    ) {
        content()

        if (isShown) {
            val notchEdge = when (resolvedPlacement) {
                PersonaTooltipPlacement.Above -> NotchEdge.Bottom
                PersonaTooltipPlacement.Below -> NotchEdge.Top
            }
            Popup(
                popupPositionProvider = positionProvider,
                onDismissRequest = {
                    isLongPressShown = false
                    isHovered = false
                    onDismissRequest?.invoke()
                },
                properties = PopupProperties(
                    focusable = false,
                    dismissOnBackPress = true,
                    dismissOnClickOutside = true,
                ),
            ) {
                PersonaTooltipBubble(
                    title = title,
                    text = text,
                    notchEdge = notchEdge,
                    notchFraction = resolvedNotchFraction,
                    style = style,
                    modifier = Modifier.personaDualAxisPop(visible = true),
                )
            }
        }
    }
}

private data class TooltipPalette(
    val backgroundColor: Color,
    val titleColor: Color,
    val textColor: Color,
    val borderColor: Color,
)

@Composable
private fun resolveTooltipPalette(style: PersonaTooltipStyle): TooltipPalette {
    val colors = PersonaTheme.colors
    return when (style) {
        PersonaTooltipStyle.Paper -> TooltipPalette(
            backgroundColor = colors.surfacePaper,
            titleColor = colors.accentPrimary,
            textColor = colors.ink,
            borderColor = colors.borderOnLight,
        )

        PersonaTooltipStyle.Dark -> TooltipPalette(
            backgroundColor = colors.surfaceDark,
            titleColor = colors.accentSecondary,
            textColor = colors.onDark,
            borderColor = colors.borderOnDark,
        )

        PersonaTooltipStyle.Accent -> TooltipPalette(
            backgroundColor = colors.accentSecondary,
            titleColor = colors.onAccentSecondary,
            textColor = colors.onAccentSecondary,
            borderColor = colors.borderOnLight,
        )
    }
}
