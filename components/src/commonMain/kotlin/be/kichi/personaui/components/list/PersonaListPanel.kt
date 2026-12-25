package be.kichi.personaui.components.list

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import be.kichi.personaui.components.card.PersonaCard
import be.kichi.personaui.components.card.PersonaCardTone
import be.kichi.personaui.core.primitive.PersonaText
import be.kichi.personaui.core.shape.CutoutSpec
import be.kichi.personaui.core.shape.PersonaCutouts
import be.kichi.personaui.core.shape.SlantedCutoutShape
import be.kichi.personaui.core.surface.PersonaSurface
import be.kichi.personaui.core.theme.PersonaBorderStyle
import be.kichi.personaui.core.theme.PersonaShadowSpec
import be.kichi.personaui.core.theme.PersonaTheme

/**
 * Continuous slanted `surfacePaper` list panel separating items with subtle tilted ink dividers
 * (Ref Screen 1 *Recent Activity*).
 */
@Composable
public fun PersonaListPanel(
    modifier: Modifier = Modifier,
    cutoutSpec: CutoutSpec = PersonaCutouts.RisingSubtle,
    shadow: PersonaShadowSpec = PersonaShadowSpec.Standard,
    contentPadding: PaddingValues = PaddingValues(vertical = 4.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = PersonaTheme.colors
    PersonaSurface(
        modifier = modifier.fillMaxWidth(),
        shape = SlantedCutoutShape(cutoutSpec),
        backgroundColor = colors.surfacePaper,
        contentColor = colors.ink,
        borderStyle = PersonaBorderStyle.Uniform(
            width = PersonaTheme.borders.standard,
            color = colors.borderOnLight,
        ),
        shadow = shadow,
        contentPadding = contentPadding,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            content = content,
        )
    }
}

/**
 * Angled hairline divider matching the slant of rows inside [PersonaListPanel].
 */
@Composable
public fun PersonaSlantedDivider(
    modifier: Modifier = Modifier,
    color: Color = PersonaTheme.colors.ink.copy(alpha = 0.20f),
    thickness: Dp = PersonaTheme.borders.hairline,
    slopeDrop: Dp = 3.dp,
) {
    val totalHeight = thickness + slopeDrop.coerceAtLeast(0.dp)
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(totalHeight),
    ) {
        val strokePx = thickness.toPx()
        val dropPx = slopeDrop.toPx().coerceAtLeast(0f)
        drawLine(
            color = color,
            start = Offset(0f, dropPx + strokePx / 2f),
            end = Offset(size.width, strokePx / 2f),
            strokeWidth = strokePx,
        )
    }
}

/**
 * Structured activity / transaction row inside [PersonaListPanel] supporting a leading badge slot,
 * bold title, optional subtitle, and trailing tabular value + metadata caption.
 */
@Composable
public fun PersonaListRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    trailingValue: String? = null,
    trailingCaption: String? = null,
    leading: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    val colors = PersonaTheme.colors
    val typography = PersonaTheme.typography
    val spacing = PersonaTheme.spacing

    val rowModifier = if (onClick != null) {
        val interactionSource = remember { MutableInteractionSource() }
        modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                role = Role.Button,
                onClick = onClick,
            )
    } else {
        modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 52.dp)
    }

    Row(
        modifier = rowModifier.padding(horizontal = spacing.md, vertical = spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leading != null) {
            Box(contentAlignment = Alignment.Center) {
                leading()
            }
            Spacer(modifier = Modifier.width(spacing.md))
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            PersonaText(
                text = title,
                style = typography.title,
                color = colors.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitle != null) {
                PersonaText(
                    text = subtitle,
                    style = typography.caption,
                    color = colors.onPaperMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        if (trailingValue != null || trailingCaption != null) {
            Spacer(modifier = Modifier.width(spacing.sm))
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                if (trailingValue != null) {
                    PersonaText(
                        text = trailingValue,
                        style = typography.title,
                        color = colors.ink,
                        tabularNumbers = true,
                        maxLines = 1,
                    )
                }
                if (trailingCaption != null) {
                    PersonaText(
                        text = trailingCaption,
                        style = typography.caption,
                        color = colors.onPaperMuted,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

/**
 * Expandable/collapsible dark slanted sticky section header pairing a leading `surfacePaper` badge
 * pill (e.g., year or group title), optional [subtitle] (e.g., item count), optional
 * [trailingContent] slot, and a spring-rotated chevron indicator.
 */
@Composable
public fun PersonaCollapsibleSectionHeader(
    badgeText: String,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    trailingContent: (@Composable () -> Unit)? = null,
) {
    val colors = PersonaTheme.colors
    val reducedMotion = PersonaTheme.reducedMotion
    val rotationState = animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        animationSpec = if (reducedMotion) {
            PersonaTheme.motion.fastTween(0)
        } else {
            PersonaTheme.motion.snapSpring()
        },
        label = "PersonaSectionExpandRotation",
    )

    PersonaCard(
        onClick = onToggle,
        modifier = modifier.fillMaxWidth(),
        tone = PersonaCardTone.Dark,
        cutoutSpec = PersonaCutouts.SectionRibbon,
        shadow = PersonaShadowSpec.Subtle,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        applySafeInsets = false,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(PersonaTheme.spacing.sm),
            ) {
                PersonaSurface(
                    shape = SlantedCutoutShape(PersonaCutouts.SectionRibbon),
                    backgroundColor = colors.surfacePaper,
                    contentColor = colors.ink,
                    borderStyle = PersonaBorderStyle.Uniform(
                        width = PersonaTheme.borders.thin,
                        color = colors.borderOnLight,
                    ),
                    shadow = PersonaShadowSpec.None,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                    applySafeInsets = false,
                ) {
                    PersonaText(
                        text = badgeText,
                        style = PersonaTheme.typography.sectionRibbon,
                        color = colors.ink,
                        tabularNumbers = true,
                    )
                }

                if (!subtitle.isNullOrBlank()) {
                    PersonaText(
                        text = subtitle,
                        style = PersonaTheme.typography.label,
                        color = colors.accentSecondary,
                        tabularNumbers = true,
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(PersonaTheme.spacing.sm),
            ) {
                trailingContent?.invoke()

                PersonaDownChevronGlyph(
                    color = colors.onDark,
                    modifier = Modifier
                        .size(20.dp)
                        .graphicsLayer { rotationZ = rotationState.value },
                )
            }
        }
    }
}

@Composable
private fun PersonaDownChevronGlyph(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Spacer(
        modifier = modifier.drawWithCache {
            val w = size.width
            val h = size.height
            val path = Path().apply {
                moveTo(w * 0.20f, h * 0.34f)
                lineTo(w * 0.50f, h * 0.68f)
                lineTo(w * 0.80f, h * 0.34f)
            }
            val stroke = Stroke(
                width = (size.minDimension * 0.14f).coerceAtLeast(2f),
                cap = StrokeCap.Square,
                join = StrokeJoin.Miter,
            )
            onDrawBehind {
                drawPath(path = path, color = color, style = stroke)
            }
        },
    )
}
