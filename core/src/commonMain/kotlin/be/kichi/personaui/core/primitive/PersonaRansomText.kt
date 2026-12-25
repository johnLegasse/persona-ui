package be.kichi.personaui.core.primitive

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastForEach
import be.kichi.personaui.core.theme.LocalPersonaContentColor
import be.kichi.personaui.core.theme.PersonaTheme
import kotlin.random.Random

/**
 * Visual treatment presets for [PersonaRansomText], matching Persona 5's punk-zine typography.
 */
@Immutable
public enum class PersonaRansomStyle {
    /** Mixed cutout paper/ink tiles with per-character tilt & bounce (e.g. `ComMAnD`, `TOTAL EXP`). */
    Headline,

    /** Crisp label with a single inverted stark-paper square cutout glyph (e.g. `Pixie`, `Bird God`). */
    InvertedAccent,

    /** Heavy command label with an enlarged initial and a single rotated inverted letter (e.g. `PERSONA`, `ATTACK`). */
    CommandHighlight,

    /** Oversized theatrical staggered cutout letters with bold drop shadows (e.g. `1 MORE`). */
    Impact,
}

/** Deterministic rendering blueprint for a single glyph in [PersonaRansomText]. */
@Immutable
internal data class RansomGlyphSpec(
    val char: Char,
    val rotationDegrees: Float,
    val offsetYDp: Float,
    val scale: Float,
    val tileVariant: RansomTileVariant,
)

@Immutable
internal enum class RansomTileVariant {
    None,
    PaperOnInk,
    InkOnPaper,
    AccentCutout,
}

/**
 * Computes deterministic, preview- and golden-safe per-character geometry for [PersonaRansomText].
 */
internal fun computeRansomGlyphSpecs(
    text: String,
    style: PersonaRansomStyle,
    seed: Int = text.hashCode(),
    highlightIndex: Int? = null,
): List<RansomGlyphSpec> {
    if (text.isEmpty()) return emptyList()
    val rng = Random(seed xor (style.ordinal * 31_337))
    val resolvedHighlight = resolveHighlightIndex(text, style, highlightIndex, rng)

    return text.mapIndexed { index, ch ->
        if (ch.isWhitespace()) {
            RansomGlyphSpec(
                char = ch,
                rotationDegrees = 0f,
                offsetYDp = 0f,
                scale = 1f,
                tileVariant = RansomTileVariant.None,
            )
        } else {
            when (style) {
                PersonaRansomStyle.Headline -> {
                    val isAccent = index == resolvedHighlight
                    val isPaper = !isAccent && (index % 2 == 0)
                    val isFirst = index == 0
                    RansomGlyphSpec(
                        char = ch,
                        rotationDegrees = (rng.nextFloat() * 14f) - 7f,
                        offsetYDp = (rng.nextFloat() * 5f) - 2.5f,
                        scale = when {
                            isFirst -> 1.18f
                            isAccent -> 1.12f
                            else -> 0.94f + rng.nextFloat() * 0.14f
                        },
                        tileVariant = when {
                            isAccent -> RansomTileVariant.AccentCutout
                            isPaper -> RansomTileVariant.InkOnPaper
                            else -> RansomTileVariant.PaperOnInk
                        },
                    )
                }

                PersonaRansomStyle.InvertedAccent -> {
                    val isHighlighted = index == resolvedHighlight
                    RansomGlyphSpec(
                        char = ch,
                        rotationDegrees = if (isHighlighted) {
                            if (index % 2 == 0) -6f else 6f
                        } else {
                            (rng.nextFloat() * 3f) - 1.5f
                        },
                        offsetYDp = if (isHighlighted) -1.5f else 0f,
                        scale = if (isHighlighted) 1.10f else 1f,
                        tileVariant = if (isHighlighted) RansomTileVariant.InkOnPaper else RansomTileVariant.None,
                    )
                }

                PersonaRansomStyle.CommandHighlight -> {
                    val isHighlighted = index == resolvedHighlight
                    val isFirst = index == 0
                    RansomGlyphSpec(
                        char = ch,
                        rotationDegrees = when {
                            isHighlighted -> -8f
                            isFirst -> -4f
                            else -> (rng.nextFloat() * 5f) - 2.5f
                        },
                        offsetYDp = when {
                            isHighlighted -> -2f
                            isFirst -> -1f
                            else -> (rng.nextFloat() * 2f) - 1f
                        },
                        scale = when {
                            isFirst -> 1.14f
                            isHighlighted -> 1.08f
                            else -> 1f
                        },
                        tileVariant = if (isHighlighted) RansomTileVariant.InkOnPaper else RansomTileVariant.None,
                    )
                }

                PersonaRansomStyle.Impact -> {
                    val isFirst = index == 0
                    val isAccent = index == resolvedHighlight
                    val tilt = if (index % 2 == 0) -(4f + rng.nextFloat() * 5f) else (4f + rng.nextFloat() * 5f)
                    RansomGlyphSpec(
                        char = ch,
                        rotationDegrees = tilt,
                        offsetYDp = if (index % 2 == 0) -3f else 2.5f,
                        scale = when {
                            isFirst -> 1.32f
                            isAccent -> 1.16f
                            else -> 1.02f + rng.nextFloat() * 0.10f
                        },
                        tileVariant = when {
                            isAccent -> RansomTileVariant.AccentCutout
                            index % 2 == 0 -> RansomTileVariant.InkOnPaper
                            else -> RansomTileVariant.PaperOnInk
                        },
                    )
                }
            }
        }
    }
}

private fun resolveHighlightIndex(
    text: String,
    style: PersonaRansomStyle,
    explicitIndex: Int?,
    rng: Random,
): Int {
    if (explicitIndex != null && explicitIndex in text.indices && !text[explicitIndex].isWhitespace()) {
        return explicitIndex
    }
    val nonSpaceIndices = text.indices.filter { !text[it].isWhitespace() }
    if (nonSpaceIndices.isEmpty()) return -1
    return when (style) {
        PersonaRansomStyle.InvertedAccent -> nonSpaceIndices.first()

        PersonaRansomStyle.CommandHighlight -> {
            if (nonSpaceIndices.size >= 4) {
                nonSpaceIndices[nonSpaceIndices.size / 2]
            } else {
                nonSpaceIndices.last()
            }
        }

        PersonaRansomStyle.Headline, PersonaRansomStyle.Impact -> {
            if (nonSpaceIndices.size >= 3) {
                nonSpaceIndices[1 + rng.nextInt(nonSpaceIndices.size - 1)]
            } else {
                nonSpaceIndices.last()
            }
        }
    }
}

/**
 * Persona 5 punk-zine ransom-note cutout typography composable.
 *
 * Renders deterministic per-character tilted, staggered, and optionally inverted letter tiles
 * while collapsing semantics into a single [contentDescription] for clean TalkBack announcements.
 */
@Composable
public fun PersonaRansomText(
    text: String,
    modifier: Modifier = Modifier,
    style: PersonaRansomStyle = PersonaRansomStyle.Headline,
    textStyle: TextStyle = PersonaTheme.typography.displayRibbon,
    color: Color = LocalPersonaContentColor.current,
    paperColor: Color = PersonaTheme.colors.surfacePaper,
    inkColor: Color = PersonaTheme.colors.ink,
    accentColor: Color = PersonaTheme.colors.accentPrimary,
    onAccentColor: Color = PersonaTheme.colors.onAccentPrimary,
    highlightIndex: Int? = null,
    seed: Int = text.hashCode(),
    letterSpacing: Dp = 1.dp,
    spaceWidth: Dp = 8.dp,
) {
    val specs = remember(text, style, seed, highlightIndex) {
        computeRansomGlyphSpecs(
            text = text,
            style = style,
            seed = seed,
            highlightIndex = highlightIndex,
        )
    }

    val isImpact = style == PersonaRansomStyle.Impact

    Row(
        modifier = modifier.clearAndSetSemantics {
            contentDescription = text
        },
        horizontalArrangement = Arrangement.spacedBy(letterSpacing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        specs.fastForEach { glyph ->
            if (glyph.char.isWhitespace()) {
                Spacer(modifier = Modifier.width(spaceWidth))
            } else {
                RansomGlyphCell(
                    glyph = glyph,
                    textStyle = textStyle,
                    defaultColor = color,
                    paperColor = paperColor,
                    inkColor = inkColor,
                    accentColor = accentColor,
                    onAccentColor = onAccentColor,
                    boldShadow = isImpact,
                )
            }
        }
    }
}

@Composable
private fun RansomGlyphCell(
    glyph: RansomGlyphSpec,
    textStyle: TextStyle,
    defaultColor: Color,
    paperColor: Color,
    inkColor: Color,
    accentColor: Color,
    onAccentColor: Color,
    boldShadow: Boolean,
    modifier: Modifier = Modifier,
) {
    val glyphColor = when (glyph.tileVariant) {
        RansomTileVariant.None -> defaultColor
        RansomTileVariant.InkOnPaper -> inkColor
        RansomTileVariant.PaperOnInk -> paperColor
        RansomTileVariant.AccentCutout -> onAccentColor
    }

    val tileModifier = when (glyph.tileVariant) {
        RansomTileVariant.None -> Modifier

        RansomTileVariant.InkOnPaper -> Modifier.ransomCutoutTile(
            fill = paperColor,
            border = inkColor,
            shadow = if (boldShadow) inkColor else Color.Transparent,
        )

        RansomTileVariant.PaperOnInk -> Modifier.ransomCutoutTile(
            fill = inkColor,
            border = paperColor,
            shadow = if (boldShadow) accentColor else Color.Transparent,
        )

        RansomTileVariant.AccentCutout -> Modifier.ransomCutoutTile(
            fill = accentColor,
            border = inkColor,
            shadow = if (boldShadow) inkColor else Color.Transparent,
        )
    }

    val cellPaddingH = if (glyph.tileVariant == RansomTileVariant.None) 0.dp else 4.dp
    val cellPaddingV = if (glyph.tileVariant == RansomTileVariant.None) 0.dp else 2.dp

    Box(
        modifier = modifier
            .graphicsLayer {
                translationY = glyph.offsetYDp.dp.roundToPx().toFloat()
                rotationZ = glyph.rotationDegrees
                scaleX = glyph.scale
                scaleY = glyph.scale
            }
            .then(tileModifier)
            .padding(horizontal = cellPaddingH, vertical = cellPaddingV),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(
            text = glyph.char.toString(),
            style = textStyle.merge(color = glyphColor),
            maxLines = 1,
            softWrap = false,
        )
    }
}

private fun Modifier.ransomCutoutTile(
    fill: Color,
    border: Color,
    shadow: Color,
): Modifier = drawWithCache {
    val skewX = 2.dp.toPx().coerceAtMost(size.width * 0.16f)
    val slantY = 1.5.dp.toPx().coerceAtMost(size.height * 0.12f)
    val shadowDx = 2.5.dp.toPx()
    val shadowDy = 3.dp.toPx()

    val polygon = Path().apply {
        moveTo(skewX, slantY)
        lineTo(size.width, 0f)
        lineTo(size.width - skewX, size.height - slantY)
        lineTo(0f, size.height)
        close()
    }
    val shadowPoly = if (shadow.alpha > 0f) {
        Path().apply {
            moveTo(skewX + shadowDx, slantY + shadowDy)
            lineTo(size.width + shadowDx, shadowDy)
            lineTo(size.width - skewX + shadowDx, size.height - slantY + shadowDy)
            lineTo(shadowDx, size.height + shadowDy)
            close()
        }
    } else {
        null
    }
    val stroke = Stroke(width = 1.5.dp.toPx(), join = StrokeJoin.Miter)

    onDrawBehind {
        shadowPoly?.let { drawPath(path = it, color = shadow) }
        drawPath(path = polygon, color = fill)
        drawPath(path = polygon, color = border, style = stroke)
    }
}
