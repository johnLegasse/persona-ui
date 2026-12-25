package be.kichi.personaui.core.texture

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.sp
import be.kichi.personaui.core.color.PersonaColors
import be.kichi.personaui.core.theme.PersonaTheme
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

/**
 * Semantic color role mapped to [PersonaColors] for a diagonal backdrop shard.
 */
@Immutable
public enum class BackdropColorRole {
    CanvasElevated,
    AccentPrimary,
    AccentSecondary,
    PaperSubtle,
}

/**
 * A normalized (`0f..1f` coordinate space) polygon shard drawn in [PersonaBackdrop].
 */
@Immutable
public data class BackdropShard(
    public val vertices: ImmutableList<Offset>,
    public val colorRole: BackdropColorRole,
    public val halftone: Boolean = false,
)

/**
 * Built-in shattered diagonal shard compositions corresponding to the 4 reference screen moods.
 */
@Immutable
public enum class PersonaBackdropPreset {
    /** High-energy primary accent burst shards across top corners + mid halftone depth (Ref Screen 1). */
    CrimsonBurst,

    /** Stealth noir charcoal collage with upper halftone strip and subtle lower accent edge (Ref Screen 2). */
    NoirShards,

    /** Bold primary diagonal slash cutting across layered dark shards (Ref Screen 3). */
    SlashDiagonal,

    /** Split primary & secondary accent top halftone bursts + bottom-right accent glow (Ref Screen 4). */
    HighlightBurst,

    /** Hypnotic concentric nested monochrome 5-point star spiral + diagonal ink void (P5R Command Menu). */
    StarSpiral,
}

/**
 * Full-bleed shattered geometric collage backdrop with cached Ben-Day halftone dot screens,
 * optional [PersonaBackdropPreset.StarSpiral] nested stars, optional giant tilted background
 * [watermarkText] (inspired by Persona 5's `WANTED` status screen), and optional translucent
 * [statusBarScrim] over `WindowInsets.statusBars` so light status bar icons remain legible over
 * bright accent shards.
 */
@Composable
public fun PersonaBackdrop(
    modifier: Modifier = Modifier,
    preset: PersonaBackdropPreset = PersonaBackdropPreset.CrimsonBurst,
    customShards: ImmutableList<BackdropShard>? = null,
    halftoneSpec: HalftoneSpec = HalftoneSpec.Standard,
    watermarkText: String? = null,
    watermarkAlpha: Float = 0.14f,
    watermarkRotationDegrees: Float = -11f,
    watermarkColor: Color = Color.Unspecified,
    statusBarScrim: Boolean = false,
    content: @Composable BoxScope.() -> Unit = {},
) {
    val colors = PersonaTheme.colors
    val typography = PersonaTheme.typography
    val shards = customShards ?: presetShards(preset)
    val textMeasurer = if (watermarkText != null) rememberTextMeasurer() else null
    val watermarkStyle = if (watermarkText != null) {
        typography.displayRibbon.copy(
            fontSize = 84.sp,
            lineHeight = 84.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = (-2).sp,
        )
    } else {
        DefaultWatermarkStyle
    }

    Box(
        modifier = modifier.personaBackdrop(
            colors = colors,
            shards = shards,
            halftoneSpec = halftoneSpec,
            drawStarSpiral = customShards == null && preset == PersonaBackdropPreset.StarSpiral,
            watermarkText = watermarkText,
            watermarkAlpha = watermarkAlpha,
            watermarkRotationDegrees = watermarkRotationDegrees,
            watermarkColor = watermarkColor,
            watermarkStyle = watermarkStyle,
            textMeasurer = textMeasurer,
        ),
    ) {
        content()
        if (statusBarScrim) {
            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsTopHeight(WindowInsets.statusBars)
                    .background(StatusBarScrimBrush)
                    .align(Alignment.TopCenter),
            )
        }
    }
}

private val StatusBarScrimBrush: Brush = Brush.verticalGradient(
    colorStops = arrayOf(
        0.0f to Color.Black.copy(alpha = 0.48f),
        0.65f to Color.Black.copy(alpha = 0.20f),
        1.0f to Color.Transparent,
    ),
)

private val DefaultWatermarkStyle: TextStyle = TextStyle(
    fontSize = 84.sp,
    fontWeight = FontWeight.Black,
)

/**
 * Draws the shattered diagonal shard collage directly behind any composable using [drawWithCache].
 */
public fun Modifier.personaBackdrop(
    colors: PersonaColors,
    shards: ImmutableList<BackdropShard>,
    halftoneSpec: HalftoneSpec = HalftoneSpec.Standard,
    drawStarSpiral: Boolean = false,
    watermarkText: String? = null,
    watermarkAlpha: Float = 0.14f,
    watermarkRotationDegrees: Float = -11f,
    watermarkColor: Color = Color.Unspecified,
    watermarkStyle: TextStyle = DefaultWatermarkStyle,
    textMeasurer: TextMeasurer? = null,
): Modifier = drawWithCache {
    var accentHalftone: androidx.compose.ui.graphics.ShaderBrush? = null
    var canvasHalftone: androidx.compose.ui.graphics.ShaderBrush? = null

    val spiralLayers = if (drawStarSpiral) {
        buildConcentricStarSpiralLayers(
            width = size.width,
            height = size.height,
            paperColor = colors.surfacePaper.copy(alpha = 0.92f),
            voidColor = colors.canvas,
        )
    } else {
        emptyList()
    }

    val cachedShards = shards.mapNotNull { shard ->
        if (shard.vertices.size < 3) return@mapNotNull null
        val path = Path().apply {
            val first = shard.vertices[0]
            moveTo(first.x * size.width, first.y * size.height)
            for (i in 1 until shard.vertices.size) {
                val pt = shard.vertices[i]
                lineTo(pt.x * size.width, pt.y * size.height)
            }
            close()
        }
        val fill = shard.colorRole.resolveColor(colors)
        val brush = if (shard.halftone) {
            when (shard.colorRole) {
                BackdropColorRole.AccentPrimary, BackdropColorRole.AccentSecondary -> {
                    accentHalftone ?: createHalftoneShaderBrush(
                        color = colors.halftoneOnAccent,
                        dotRadius = halftoneSpec.dotRadius,
                        spacing = halftoneSpec.spacing,
                        alpha = halftoneSpec.alpha,
                    ).also { accentHalftone = it }
                }

                BackdropColorRole.CanvasElevated, BackdropColorRole.PaperSubtle -> {
                    canvasHalftone ?: createHalftoneShaderBrush(
                        color = colors.halftoneOnCanvas,
                        dotRadius = halftoneSpec.dotRadius,
                        spacing = halftoneSpec.spacing,
                        alpha = halftoneSpec.alpha,
                    ).also { canvasHalftone = it }
                }
            }
        } else {
            null
        }
        CachedShard(path = path, fill = fill, halftoneBrush = brush)
    }

    val resolvedWatermarkColor = if (watermarkColor == Color.Unspecified) {
        colors.onDark.copy(alpha = watermarkAlpha.coerceIn(0f, 1f))
    } else {
        watermarkColor.copy(alpha = watermarkAlpha.coerceIn(0f, 1f))
    }
    val measuredWatermark = if (!watermarkText.isNullOrBlank() && textMeasurer != null) {
        textMeasurer.measure(
            text = watermarkText.uppercase(),
            style = watermarkStyle.copy(color = resolvedWatermarkColor),
            maxLines = 1,
            softWrap = false,
            constraints = Constraints(),
        )
    } else {
        null
    }

    onDrawBehind {
        drawRect(color = colors.canvas)
        for (i in spiralLayers.indices) {
            val layer = spiralLayers[i]
            drawPath(path = layer.path, color = layer.color)
        }
        for (i in cachedShards.indices) {
            val item = cachedShards[i]
            drawPath(path = item.path, color = item.fill)
            item.halftoneBrush?.let { brush ->
                drawPath(path = item.path, brush = brush)
            }
        }
        if (measuredWatermark != null) {
            val pivot = Offset(size.width * 0.45f, size.height * 0.14f)
            rotate(degrees = watermarkRotationDegrees, pivot = pivot) {
                drawText(
                    textLayoutResult = measuredWatermark,
                    topLeft = Offset(
                        x = (size.width - measuredWatermark.size.width) * 0.48f,
                        y = size.height * 0.04f,
                    ),
                )
            }
        }
    }
}

private class StarSpiralLayer(
    val path: Path,
    val color: Color,
)

private fun buildConcentricStarSpiralLayers(
    width: Float,
    height: Float,
    paperColor: Color,
    voidColor: Color,
): List<StarSpiralLayer> {
    if (width <= 0f || height <= 0f) return emptyList()
    val center = Offset(width * 0.16f, height * 0.42f)
    val maxR = max(width, height) * 0.92f
    val ringCount = 12

    return List(ringCount) { idx ->
        val radius = maxR * (1f - idx / ringCount.toFloat())
        val innerR = radius * 0.48f
        val rotRad = (-18.0 + idx * 4.5) * (PI / 180.0)
        val path = buildFivePointStarPath(center, radius, innerR, rotRad)
        val color = if (idx % 2 == 0) paperColor else voidColor
        StarSpiralLayer(path = path, color = color)
    }
}

private fun buildFivePointStarPath(
    center: Offset,
    outerRadius: Float,
    innerRadius: Float,
    startAngleRad: Double,
): Path = Path().apply {
    val step = PI / 5.0
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) outerRadius else innerRadius
        val a = startAngleRad + i * step
        val x = center.x + (cos(a) * r).toFloat()
        val y = center.y + (sin(a) * r).toFloat()
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

private class CachedShard(
    val path: Path,
    val fill: Color,
    val halftoneBrush: androidx.compose.ui.graphics.ShaderBrush?,
)

private fun BackdropColorRole.resolveColor(colors: PersonaColors): Color = when (this) {
    BackdropColorRole.CanvasElevated -> colors.canvasElevated
    BackdropColorRole.AccentPrimary -> colors.accentPrimary
    BackdropColorRole.AccentSecondary -> colors.accentSecondary
    BackdropColorRole.PaperSubtle -> colors.surfacePaper.copy(alpha = 0.20f)
}

private fun presetShards(preset: PersonaBackdropPreset): ImmutableList<BackdropShard> = when (preset) {
    PersonaBackdropPreset.CrimsonBurst -> CrimsonBurstShards
    PersonaBackdropPreset.NoirShards -> NoirShardsList
    PersonaBackdropPreset.SlashDiagonal -> SlashDiagonalShards
    PersonaBackdropPreset.HighlightBurst -> HighlightBurstShards
    PersonaBackdropPreset.StarSpiral -> StarSpiralOverlayShards
}

private val StarSpiralOverlayShards: ImmutableList<BackdropShard> = persistentListOf(
    // Sweeping dark ink diagonal cutting across the right two-thirds so content stays razor legible
    BackdropShard(
        vertices = persistentListOf(
            Offset(0.56f, 0f),
            Offset(1f, 0f),
            Offset(1f, 1f),
            Offset(0.18f, 1f),
        ),
        colorRole = BackdropColorRole.CanvasElevated,
        halftone = false,
    ),
    // Bold crimson corner slash at bottom-right matching P5R Command Menu
    BackdropShard(
        vertices = persistentListOf(
            Offset(0.76f, 0.56f),
            Offset(1f, 0.42f),
            Offset(1f, 1f),
            Offset(0.56f, 1f),
        ),
        colorRole = BackdropColorRole.AccentPrimary,
        halftone = true,
    ),
)

private val CrimsonBurstShards: ImmutableList<BackdropShard> = persistentListOf(
    BackdropShard(
        vertices = persistentListOf(
            Offset(0f, 0f),
            Offset(0.76f, 0f),
            Offset(0.32f, 0.30f),
            Offset(0f, 0.34f),
        ),
        colorRole = BackdropColorRole.AccentPrimary,
        halftone = true,
    ),
    BackdropShard(
        vertices = persistentListOf(
            Offset(0.56f, 0f),
            Offset(1f, 0f),
            Offset(1f, 0.31f),
            Offset(0.42f, 0.25f),
        ),
        colorRole = BackdropColorRole.AccentPrimary,
        halftone = false,
    ),
    BackdropShard(
        vertices = persistentListOf(
            Offset(0.60f, 0.34f),
            Offset(1f, 0.28f),
            Offset(1f, 0.62f),
            Offset(0.48f, 0.56f),
        ),
        colorRole = BackdropColorRole.PaperSubtle,
        halftone = true,
    ),
    BackdropShard(
        vertices = persistentListOf(
            Offset(0f, 0.52f),
            Offset(0.54f, 0.48f),
            Offset(0.36f, 0.88f),
            Offset(0f, 0.84f),
        ),
        colorRole = BackdropColorRole.CanvasElevated,
        halftone = false,
    ),
)

private val NoirShardsList: ImmutableList<BackdropShard> = persistentListOf(
    BackdropShard(
        vertices = persistentListOf(
            Offset(0f, 0f),
            Offset(0.42f, 0f),
            Offset(0.24f, 0.22f),
            Offset(0f, 0.26f),
        ),
        colorRole = BackdropColorRole.PaperSubtle,
        halftone = true,
    ),
    BackdropShard(
        vertices = persistentListOf(
            Offset(0.52f, 0.08f),
            Offset(1f, 0.04f),
            Offset(1f, 0.28f),
            Offset(0.46f, 0.22f),
        ),
        colorRole = BackdropColorRole.PaperSubtle,
        halftone = true,
    ),
    BackdropShard(
        vertices = persistentListOf(
            Offset(0f, 0.54f),
            Offset(0.45f, 0.48f),
            Offset(0.25f, 0.80f),
            Offset(0f, 0.78f),
        ),
        colorRole = BackdropColorRole.CanvasElevated,
        halftone = true,
    ),
    BackdropShard(
        vertices = persistentListOf(
            Offset(0.58f, 0.88f),
            Offset(1f, 0.80f),
            Offset(1f, 1f),
            Offset(0.44f, 1f),
        ),
        colorRole = BackdropColorRole.AccentPrimary,
        halftone = false,
    ),
)

private val SlashDiagonalShards: ImmutableList<BackdropShard> = persistentListOf(
    BackdropShard(
        vertices = persistentListOf(
            Offset(0f, 0f),
            Offset(0.56f, 0f),
            Offset(0.18f, 0.24f),
            Offset(0f, 0.22f),
        ),
        colorRole = BackdropColorRole.AccentPrimary,
        halftone = true,
    ),
    BackdropShard(
        vertices = persistentListOf(
            Offset(0.48f, 0.04f),
            Offset(1f, 0f),
            Offset(1f, 0.28f),
            Offset(0.28f, 0.34f),
        ),
        colorRole = BackdropColorRole.CanvasElevated,
        halftone = true,
    ),
    BackdropShard(
        vertices = persistentListOf(
            Offset(0f, 0.68f),
            Offset(0.42f, 0.62f),
            Offset(0.30f, 1f),
            Offset(0f, 1f),
        ),
        colorRole = BackdropColorRole.PaperSubtle,
        halftone = true,
    ),
    BackdropShard(
        vertices = persistentListOf(
            Offset(0.68f, 0.74f),
            Offset(1f, 0.66f),
            Offset(1f, 1f),
            Offset(0.56f, 1f),
        ),
        colorRole = BackdropColorRole.PaperSubtle,
        halftone = true,
    ),
)

private val HighlightBurstShards: ImmutableList<BackdropShard> = persistentListOf(
    BackdropShard(
        vertices = persistentListOf(
            Offset(0f, 0f),
            Offset(0.38f, 0f),
            Offset(0.48f, 0.22f),
            Offset(0f, 0.28f),
        ),
        colorRole = BackdropColorRole.AccentPrimary,
        halftone = true,
    ),
    BackdropShard(
        vertices = persistentListOf(
            Offset(0.40f, 0.04f),
            Offset(1f, 0.02f),
            Offset(1f, 0.32f),
            Offset(0.20f, 0.34f),
        ),
        colorRole = BackdropColorRole.AccentSecondary,
        halftone = true,
    ),
    BackdropShard(
        vertices = persistentListOf(
            Offset(0.46f, 0.74f),
            Offset(1f, 0.66f),
            Offset(1f, 0.94f),
            Offset(0.38f, 0.94f),
        ),
        colorRole = BackdropColorRole.AccentPrimary,
        halftone = true,
    ),
)
