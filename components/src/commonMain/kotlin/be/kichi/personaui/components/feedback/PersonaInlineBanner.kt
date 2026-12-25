package be.kichi.personaui.components.feedback

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import be.kichi.personaui.components.badge.PersonaWarningTriangle
import be.kichi.personaui.core.feedback.PersonaFeedbackEvent
import be.kichi.personaui.core.primitive.PersonaText
import be.kichi.personaui.core.shape.PersonaCutouts
import be.kichi.personaui.core.shape.SlantedCutoutShape
import be.kichi.personaui.core.surface.PersonaSurface
import be.kichi.personaui.core.theme.PersonaBorderStyle
import be.kichi.personaui.core.theme.PersonaShadowSpec
import be.kichi.personaui.core.theme.PersonaTheme

/** Semantic mood for [PersonaInlineBanner]. */
@Immutable
public enum class PersonaInlineBannerTone {
    /** High-visibility secondary accent ribbon with warning triangle (e.g., stale or offline data). */
    Warning,

    /** Low-profile dark void ribbon with accent info emblem (e.g., status or market hours notice). */
    Info,

    /** High-contrast danger ribbon with warning triangle (e.g., sync failure). */
    Danger,
}

/**
 * Compact slanted inline notification strip pairing a leading icon/emblem, single-row message, and
 * an optional dark slanted action plate (e.g., `"Retry"`).
 *
 * Bridges full-screen [PersonaStateBanner] and transient floating
 * [be.kichi.personaui.components.overlay.PersonaSnackbar].
 */
@Composable
public fun PersonaInlineBanner(
    message: String,
    modifier: Modifier = Modifier,
    tone: PersonaInlineBannerTone = PersonaInlineBannerTone.Warning,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
) {
    val colors = PersonaTheme.colors
    val feedback = PersonaTheme.feedback
    val (backgroundColor, borderColor, messageColor) = when (tone) {
        PersonaInlineBannerTone.Warning -> Triple(
            colors.accentSecondary,
            colors.borderOnLight,
            colors.onAccentSecondary,
        )

        PersonaInlineBannerTone.Info -> Triple(
            colors.surfaceDark,
            colors.borderOnDark,
            colors.onDarkMuted,
        )

        PersonaInlineBannerTone.Danger -> Triple(
            colors.danger,
            colors.borderOnDark,
            colors.onDanger,
        )
    }

    PersonaSurface(
        modifier = modifier.fillMaxWidth(),
        shape = SlantedCutoutShape(PersonaCutouts.SectionRibbon),
        backgroundColor = backgroundColor,
        contentColor = messageColor,
        borderStyle = PersonaBorderStyle.Uniform(
            width = PersonaTheme.borders.standard,
            color = borderColor,
        ),
        shadow = PersonaShadowSpec.Subtle,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        applySafeInsets = false,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(PersonaTheme.spacing.sm),
        ) {
            if (leadingIcon != null) {
                leadingIcon()
            } else {
                when (tone) {
                    PersonaInlineBannerTone.Warning -> PersonaWarningTriangle(
                        contentDescription = null,
                        size = 20.dp,
                        containerColor = colors.ink,
                        contentColor = colors.accentSecondary,
                    )

                    PersonaInlineBannerTone.Danger -> PersonaWarningTriangle(
                        contentDescription = null,
                        size = 20.dp,
                        containerColor = colors.ink,
                        contentColor = colors.danger,
                    )

                    PersonaInlineBannerTone.Info -> PersonaInfoDiamondEmblem(
                        tint = colors.accentSecondary,
                        inkColor = colors.ink,
                    )
                }
            }

            PersonaText(
                text = message,
                style = PersonaTheme.typography.caption,
                color = messageColor,
                modifier = Modifier.weight(1f),
            )

            if (actionLabel != null && onActionClick != null) {
                PersonaSurface(
                    onClick = {
                        feedback.trigger(PersonaFeedbackEvent.Select)
                        onActionClick()
                    },
                    shape = SlantedCutoutShape(PersonaCutouts.SectionRibbon),
                    backgroundColor = colors.surfaceDark,
                    contentColor = colors.onDark,
                    borderStyle = PersonaBorderStyle.Uniform(
                        width = PersonaTheme.borders.thin,
                        color = colors.borderOnLight,
                    ),
                    shadow = PersonaShadowSpec.None,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    applySafeInsets = false,
                    role = Role.Button,
                ) {
                    PersonaText(
                        text = actionLabel,
                        style = PersonaTheme.typography.label,
                        color = colors.onDark,
                    )
                }
            }
        }
    }
}

@Composable
private fun PersonaInfoDiamondEmblem(
    tint: Color,
    inkColor: Color,
    modifier: Modifier = Modifier,
) {
    Spacer(
        modifier = modifier
            .size(18.dp)
            .drawWithCache {
                val w = size.width
                val h = size.height
                val cx = w / 2f
                val cy = h / 2f
                val diamond = Path().apply {
                    moveTo(cx, 0f)
                    lineTo(w, cy)
                    lineTo(cx, h)
                    lineTo(0f, cy)
                    close()
                }
                val stemStroke = (w * 0.14f).coerceAtLeast(1.8f)
                val dotR = (w * 0.085f).coerceAtLeast(1.3f)
                onDrawBehind {
                    drawPath(path = diamond, color = tint)
                    drawCircle(color = inkColor, radius = dotR, center = Offset(cx, h * 0.30f))
                    drawLine(
                        color = inkColor,
                        start = Offset(cx, h * 0.46f),
                        end = Offset(cx, h * 0.72f),
                        strokeWidth = stemStroke,
                        cap = StrokeCap.Square,
                    )
                }
            },
    )
}
