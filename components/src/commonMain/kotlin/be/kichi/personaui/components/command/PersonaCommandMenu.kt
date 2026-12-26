package be.kichi.personaui.components.command

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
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
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastForEachIndexed
import be.kichi.personaui.core.motion.personaSelectionSlash
import be.kichi.personaui.core.primitive.PersonaRansomStyle
import be.kichi.personaui.core.primitive.PersonaRansomText
import be.kichi.personaui.core.primitive.PersonaText
import be.kichi.personaui.core.shape.ParallelogramShape
import be.kichi.personaui.core.surface.PersonaSurface
import be.kichi.personaui.core.theme.PersonaBorderStyle
import be.kichi.personaui.core.theme.PersonaShadowSpec
import be.kichi.personaui.core.theme.PersonaTheme
import kotlinx.collections.immutable.ImmutableList

/**
 * Arrangement styles for [PersonaCommandMenu].
 */
@Immutable
public enum class PersonaCommandLayout {
    /** Iconic Persona 5 curved fan-out stagger with progressive tilt and crimson laser connectors. */
    StaggeredFan,

    /** Tight tilted vertical command stack with a vertical laser spine for compact sheets/drawers. */
    VerticalDeck,
}

/**
 * Declarative action item rendered inside [PersonaCommandMenu].
 */
@Immutable
public data class PersonaCommandAction(
    public val id: String,
    public val label: String,
    public val subtitle: String? = null,
    public val keycap: String? = null,
    public val highlightIndex: Int? = null,
    public val accentOverride: Color = Color.Unspecified,
    public val icon: (@Composable () -> Unit)? = null,
)

@Immutable
internal data class CommandItemGeometry(
    val offsetXDp: Float,
    val rotationDegrees: Float,
)

/**
 * Pure Kotlin arc-stagger & progressive fan tilt math for [PersonaCommandMenu].
 */
internal fun computeCommandFanGeometry(
    count: Int,
    layout: PersonaCommandLayout,
    maxIndentDp: Float = 30f,
    maxTiltDegrees: Float = 7.5f,
): List<CommandItemGeometry> {
    if (count <= 0) return emptyList()
    if (count == 1) return listOf(CommandItemGeometry(offsetXDp = 0f, rotationDegrees = -2f))
    val mid = (count - 1) / 2f

    return List(count) { idx ->
        val normalized = (idx - mid) / mid.coerceAtLeast(1f) // -1f..+1f
        when (layout) {
            PersonaCommandLayout.StaggeredFan -> {
                val arcFactor = 1f - (normalized * normalized) // peaks in middle
                CommandItemGeometry(
                    offsetXDp = (arcFactor * maxIndentDp).coerceIn(0f, maxIndentDp),
                    rotationDegrees = normalized * maxTiltDegrees,
                )
            }

            PersonaCommandLayout.VerticalDeck -> CommandItemGeometry(
                offsetXDp = if (idx % 2 == 0) 0f else 8f,
                rotationDegrees = if (idx % 2 == 0) -1.8f else 1.4f,
            )
        }
    }
}

/**
 * Iconic Persona 5 radial/staggered command menu (`ORDER`, `GUN`, `BATON PASS`, `PERSONA`, `ITEM`,
 * `GUARD`, `ATTACK`) featuring crimson laser-beam connector lines, stepped-cadence
 * [personaSelectionSlash] active cursor, keycap badges, ransom-highlighted labels, and subtitles.
 */
@Composable
public fun PersonaCommandMenu(
    actions: ImmutableList<PersonaCommandAction>,
    selectedId: String?,
    onSelect: (PersonaCommandAction) -> Unit,
    modifier: Modifier = Modifier,
    layout: PersonaCommandLayout = PersonaCommandLayout.StaggeredFan,
    laserColor: Color = PersonaTheme.colors.accentPrimary,
    secondarySlashColor: Color = PersonaTheme.colors.accentSecondary,
    itemSpacing: Dp = 8.dp,
    maxItemWidth: Dp = 380.dp,
) {
    val geometry = remember(actions.size, layout) {
        computeCommandFanGeometry(count = actions.size, layout = layout)
    }

    Box(
        modifier = modifier,
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = maxItemWidth)
                .fillMaxWidth()
                .personaCommandLaserLines(
                    itemCount = actions.size,
                    layout = layout,
                    laserColor = laserColor,
                )
                .padding(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(itemSpacing),
        ) {
            actions.fastForEachIndexed { index, action ->
                val geom = geometry[index]
                val isSelected = action.id == selectedId
                CommandActionStrip(
                    action = action,
                    selected = isSelected,
                    offsetX = geom.offsetXDp.dp,
                    rotationDegrees = geom.rotationDegrees,
                    secondarySlashColor = secondarySlashColor,
                    onClick = { onSelect(action) },
                )
            }
        }
    }
}

@Composable
private fun CommandActionStrip(
    action: PersonaCommandAction,
    selected: Boolean,
    offsetX: Dp,
    rotationDegrees: Float,
    secondarySlashColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PersonaTheme.colors
    val typography = PersonaTheme.typography
    val interactionSource = remember { MutableInteractionSource() }
    val primarySlash = if (action.accentOverride != Color.Unspecified) {
        action.accentOverride
    } else {
        colors.accentPrimary
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(end = offsetX.coerceAtLeast(0.dp))
            .graphicsLayer {
                translationX = offsetX.roundToPx().toFloat()
                rotationZ = rotationDegrees
            }
            .personaSelectionSlash(
                active = selected,
                primaryColor = primarySlash,
                secondaryColor = secondarySlashColor,
                overhang = 9.dp,
            )
            .defaultMinSize(minHeight = 48.dp)
            .semantics { this.selected = selected }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.CenterStart,
    ) {
        PersonaSurface(
            modifier = Modifier.fillMaxWidth(),
            shape = ParallelogramShape(skewX = 11.dp),
            backgroundColor = if (selected) Color.Transparent else colors.surfaceDark,
            contentColor = if (selected) colors.onAccentPrimary else colors.onDark,
            borderStyle = if (selected) {
                PersonaBorderStyle.None
            } else {
                PersonaBorderStyle.Uniform(
                    width = PersonaTheme.borders.standard,
                    color = colors.borderOnDark,
                )
            },
            shadow = if (selected) PersonaShadowSpec.None else PersonaShadowSpec.Standard,
            applySafeInsets = false,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 7.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (action.icon != null) {
                    CommandKeycapPlate(
                        accented = selected,
                        content = action.icon,
                    )
                } else if (!action.keycap.isNullOrBlank()) {
                    CommandKeycapPlate(accented = selected) {
                        PersonaText(
                            text = action.keycap,
                            style = typography.caption,
                            color = if (selected) colors.ink else colors.onDark,
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(1.dp),
                ) {
                    PersonaRansomText(
                        text = action.label,
                        style = PersonaRansomStyle.CommandHighlight,
                        textStyle = typography.title,
                        color = if (selected) colors.onAccentPrimary else colors.onDark,
                        highlightIndex = action.highlightIndex,
                        seed = action.id.hashCode(),
                    )
                    if (!action.subtitle.isNullOrBlank()) {
                        PersonaText(
                            text = action.subtitle,
                            style = typography.caption,
                            color = if (selected) {
                                colors.onAccentPrimary.copy(alpha = 0.90f)
                            } else {
                                colors.onDarkMuted
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CommandKeycapPlate(
    accented: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val colors = PersonaTheme.colors
    Box(
        modifier = modifier
            .size(28.dp)
            .drawWithCache {
                val skew = 3.dp.toPx()
                val path = Path().apply {
                    moveTo(skew, 0f)
                    lineTo(size.width, 0f)
                    lineTo(size.width - skew, size.height)
                    lineTo(0f, size.height)
                    close()
                }
                val fill = if (accented) colors.surfacePaper else colors.canvas
                val stroke = Stroke(width = 1.8.dp.toPx(), join = StrokeJoin.Miter)
                val border = if (accented) colors.ink else colors.borderOnDark
                onDrawBehind {
                    drawPath(path = path, color = fill)
                    drawPath(path = path, color = border, style = stroke)
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

private fun Modifier.personaCommandLaserLines(
    itemCount: Int,
    layout: PersonaCommandLayout,
    laserColor: Color,
): Modifier = drawWithCache {
    if (itemCount <= 0) {
        return@drawWithCache onDrawBehind {}
    }

    val strokeWidth = 2.6.dp.toPx()
    val thinWidth = 1.4.dp.toPx()
    val hub = when (layout) {
        PersonaCommandLayout.StaggeredFan -> Offset(x = -12.dp.toPx(), y = size.height * 0.48f)
        PersonaCommandLayout.VerticalDeck -> Offset(x = 18.dp.toPx(), y = 0f)
    }

    val rays = List(itemCount) { idx ->
        val fraction = (idx + 0.5f) / itemCount.toFloat()
        val targetY = size.height * fraction
        val targetX = when (layout) {
            PersonaCommandLayout.StaggeredFan -> size.width * 0.24f
            PersonaCommandLayout.VerticalDeck -> 18.dp.toPx()
        }
        Offset(targetX, targetY)
    }

    onDrawBehind {
        if (layout == PersonaCommandLayout.StaggeredFan) {
            for (i in rays.indices) {
                val end = rays[i]
                drawLine(
                    color = laserColor,
                    start = hub,
                    end = end,
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Square,
                )
                // Secondary crisp crimson offset ray for authentic P5 battle crosshair energy
                drawLine(
                    color = laserColor.copy(alpha = 0.55f),
                    start = Offset(hub.x, hub.y + 5.dp.toPx()),
                    end = Offset(end.x + 14.dp.toPx(), end.y + 3.dp.toPx()),
                    strokeWidth = thinWidth,
                    cap = StrokeCap.Square,
                )
            }
        } else {
            val topY = rays.first().y
            val botY = rays.last().y
            drawLine(
                color = laserColor,
                start = Offset(hub.x, topY),
                end = Offset(hub.x, botY),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Square,
            )
        }
    }
}
