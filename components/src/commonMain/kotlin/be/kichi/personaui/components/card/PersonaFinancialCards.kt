package be.kichi.personaui.components.card

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import be.kichi.personaui.core.primitive.PersonaText
import be.kichi.personaui.core.shape.CutoutSpec
import be.kichi.personaui.core.shape.PersonaCutouts
import be.kichi.personaui.core.shape.SlantedCutoutShape
import be.kichi.personaui.core.surface.PersonaSurface
import be.kichi.personaui.core.texture.HalftoneSpec
import be.kichi.personaui.core.theme.PersonaBorderStyle
import be.kichi.personaui.core.theme.PersonaShadowSpec
import be.kichi.personaui.core.theme.PersonaTheme

/**
 * High-impact `accentSecondary` slanted highlight banner card (Ref Screen 3:
 * *"Monthly Budget — $3,000"* with inline trailing action icon).
 */
@Composable
public fun PersonaAccentHeroCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    cutoutSpec: CutoutSpec = PersonaCutouts.RisingBold,
    halftone: HalftoneSpec? = null,
    trailingAction: (@Composable () -> Unit)? = null,
) {
    val colors = PersonaTheme.colors
    val typography = PersonaTheme.typography
    val heroAutoSize = remember(typography.metricHero.fontSize) {
        TextAutoSize.StepBased(
            minFontSize = 18.sp,
            maxFontSize = typography.metricHero.fontSize,
            stepSize = 1.sp,
        )
    }

    PersonaSurface(
        modifier = modifier.fillMaxWidth(),
        shape = SlantedCutoutShape(cutoutSpec),
        backgroundColor = colors.accentSecondary,
        contentColor = colors.onAccentSecondary,
        borderStyle = PersonaBorderStyle.Uniform(
            width = PersonaTheme.borders.bold,
            color = colors.borderOnLight,
        ),
        shadow = PersonaShadowSpec.Bold,
        halftone = halftone?.copy(color = colors.onAccentSecondary),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                PersonaText(
                    text = label,
                    style = typography.title,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                PersonaText(
                    text = value,
                    style = typography.metricHero,
                    tabularNumbers = true,
                    maxLines = 1,
                    softWrap = false,
                    autoSize = heroAutoSize,
                )
            }

            if (trailingAction != null) {
                Spacer(modifier = Modifier.width(PersonaTheme.spacing.sm))
                Box(contentAlignment = Alignment.BottomEnd) {
                    trailingAction()
                }
            }
        }
    }
}

/**
 * Balanced two-up horizontal row equalizing the height of opposing-tilt [PersonaStatTile] cards
 * (Ref Screen 1 *This Month*: *Income* & *Expenses*).
 */
@Composable
public fun PersonaSplitStatRow(
    modifier: Modifier = Modifier,
    spacing: Dp = PersonaTheme.spacing.md,
    content: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Max),
        horizontalArrangement = Arrangement.spacedBy(spacing),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

/**
 * Compact skewed financial stat card intended for [PersonaSplitStatRow] (Ref Screen 1 *Income* /
 * *Expenses*).
 */
@Composable
public fun PersonaStatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    cutoutSpec: CutoutSpec = PersonaCutouts.RisingSubtle,
    delta: (@Composable () -> Unit)? = null,
) {
    val colors = PersonaTheme.colors
    val typography = PersonaTheme.typography
    val cardAutoSize = remember(typography.metricCard.fontSize) {
        TextAutoSize.StepBased(
            minFontSize = 14.sp,
            maxFontSize = typography.metricCard.fontSize,
            stepSize = 1.sp,
        )
    }

    PersonaSurface(
        modifier = modifier.fillMaxHeight(),
        shape = SlantedCutoutShape(cutoutSpec),
        backgroundColor = colors.surfacePaper,
        contentColor = colors.ink,
        borderStyle = PersonaBorderStyle.Uniform(
            width = PersonaTheme.borders.standard,
            color = colors.borderOnLight,
        ),
        shadow = PersonaShadowSpec.Standard,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            PersonaText(
                text = label,
                style = typography.label,
                color = colors.onPaperMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            PersonaText(
                text = value,
                style = typography.metricCard,
                color = colors.ink,
                tabularNumbers = true,
                maxLines = 1,
                softWrap = false,
                autoSize = cardAutoSize,
            )
            if (delta != null) {
                delta()
            }
        }
    }
}
