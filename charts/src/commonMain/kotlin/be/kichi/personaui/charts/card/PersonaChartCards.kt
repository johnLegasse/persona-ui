package be.kichi.personaui.charts.card

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import be.kichi.personaui.charts.gauge.PersonaProgressBar
import be.kichi.personaui.charts.sparkline.PersonaSparkline
import be.kichi.personaui.core.primitive.PersonaText
import be.kichi.personaui.core.shape.CutoutSpec
import be.kichi.personaui.core.shape.PersonaCutouts
import be.kichi.personaui.core.shape.SlantedCutoutShape
import be.kichi.personaui.core.surface.PersonaSurface
import be.kichi.personaui.core.theme.PersonaBorderStyle
import be.kichi.personaui.core.theme.PersonaShadowSpec
import be.kichi.personaui.core.theme.PersonaTheme
import kotlinx.collections.immutable.ImmutableList

/**
 * Asymmetric hero balance card pairing a label, large tabular hero metric, optional delta slot,
 * and a trailing sharp [PersonaSparkline] (Ref Screen 1 *Total Balance*).
 */
@Composable
public fun PersonaHeroMetricCard(
    label: String,
    value: String,
    sparklineValues: ImmutableList<Float>,
    modifier: Modifier = Modifier,
    sparklineColor: Color = PersonaTheme.colors.positive,
    cutoutSpec: CutoutSpec = PersonaCutouts.RisingBold,
    delta: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    val colors = PersonaTheme.colors
    val typography = PersonaTheme.typography
    val spacing = PersonaTheme.spacing
    val shape = SlantedCutoutShape(cutoutSpec)
    val borderStyle = PersonaBorderStyle.Uniform(
        width = PersonaTheme.borders.bold,
        color = colors.borderOnLight,
    )
    val contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)

    val heroAutoSize = remember(typography.metricHero.fontSize) {
        TextAutoSize.StepBased(
            minFontSize = 16.sp,
            maxFontSize = typography.metricHero.fontSize,
            stepSize = 1.sp,
        )
    }

    val body: @Composable androidx.compose.foundation.layout.BoxScope.() -> Unit = {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                PersonaText(
                    text = label,
                    style = typography.label,
                    color = colors.onPaperMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                PersonaText(
                    text = value,
                    style = typography.metricHero,
                    color = colors.ink,
                    tabularNumbers = true,
                    maxLines = 1,
                    softWrap = false,
                    autoSize = heroAutoSize,
                )
                if (delta != null) {
                    Spacer(modifier = Modifier.height(2.dp))
                    delta()
                }
            }

            Spacer(modifier = Modifier.width(spacing.sm))

            PersonaSparkline(
                values = sparklineValues,
                lineColor = sparklineColor,
                modifier = Modifier.size(width = 104.dp, height = 56.dp),
            )
        }
    }

    if (onClick != null) {
        PersonaSurface(
            onClick = onClick,
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            backgroundColor = colors.surfacePaper,
            contentColor = colors.ink,
            borderStyle = borderStyle,
            shadow = PersonaShadowSpec.Bold,
            contentPadding = contentPadding,
            role = Role.Button,
            content = body,
        )
    } else {
        PersonaSurface(
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            backgroundColor = colors.surfacePaper,
            contentColor = colors.ink,
            borderStyle = borderStyle,
            shadow = PersonaShadowSpec.Bold,
            contentPadding = contentPadding,
            content = body,
        )
    }
}

/**
 * Slanted category budget card combining a leading icon badge slot, title, tabular ratio readout
 * (`"$1,050 / $1,000"`), inline skewed [PersonaProgressBar], and conditional trailing alert slot
 * (Ref Screen 3 *Categories*).
 */
@Composable
public fun PersonaBudgetRow(
    title: String,
    ratioText: String,
    progress: Float,
    modifier: Modifier = Modifier,
    barColor: Color = PersonaTheme.colors.accentPrimary,
    cutoutSpec: CutoutSpec = PersonaCutouts.MenuTileRising,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    val colors = PersonaTheme.colors
    val typography = PersonaTheme.typography
    val spacing = PersonaTheme.spacing
    val shape = SlantedCutoutShape(cutoutSpec)
    val borderStyle = PersonaBorderStyle.Uniform(
        width = PersonaTheme.borders.standard,
        color = colors.borderOnLight,
    )
    val contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)

    val body: @Composable androidx.compose.foundation.layout.BoxScope.() -> Unit = {
        Row(
            modifier = Modifier.fillMaxWidth(),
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
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                PersonaText(
                    text = title,
                    style = typography.title,
                    color = colors.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                PersonaText(
                    text = ratioText,
                    style = typography.label,
                    color = colors.onPaperMuted,
                    tabularNumbers = true,
                    maxLines = 1,
                )
                PersonaProgressBar(
                    progress = progress,
                    height = 9.dp,
                    skewX = 4.dp,
                    fillColor = barColor,
                    overflowColor = colors.danger,
                )
            }

            if (trailing != null) {
                Spacer(modifier = Modifier.width(spacing.sm))
                Box(contentAlignment = Alignment.Center) {
                    trailing()
                }
            }
        }
    }

    if (onClick != null) {
        PersonaSurface(
            onClick = onClick,
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            backgroundColor = colors.surfacePaper,
            contentColor = colors.ink,
            borderStyle = borderStyle,
            shadow = PersonaShadowSpec.Subtle,
            contentPadding = contentPadding,
            role = Role.Button,
            content = body,
        )
    } else {
        PersonaSurface(
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            backgroundColor = colors.surfacePaper,
            contentColor = colors.ink,
            borderStyle = borderStyle,
            shadow = PersonaShadowSpec.Subtle,
            contentPadding = contentPadding,
            content = body,
        )
    }
}
