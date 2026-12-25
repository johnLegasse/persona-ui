package be.kichi.personaui.core.texture

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.LongState
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastForEach
import be.kichi.personaui.core.graphics.parsePersonaSvgPath
import be.kichi.personaui.core.theme.PersonaTheme
import kotlin.math.sin
import kotlin.random.Random

/**
 * Built-in ambient vector particle styles for [PersonaParticleField].
 */
@Immutable
public enum class PersonaParticlePreset {
    /** Sharp diagonal comic shards floating across the backdrop. */
    GeometricShards,

    /** Four-point Persona comic stars drifting across the canvas. */
    ComicStars,

    /** Stylized sakura petals (inspired by `persona-im`'s Spring mode). */
    SakuraPetals,

    /** Crisp geometric snowflakes (inspired by `persona-im`'s Winter mode). */
    WinterFlakes,
}

/**
 * Optional zero-GC object-pooled ambient SVG particle overlay for [PersonaBackdrop]
 * (inspired by `persona-im`'s `BackgroundParticles.kt`, 100% pure Compose KMP).
 *
 * Automatically disables its frame loop and renders nothing when [PersonaTheme.reducedMotion]
 * is `true` or [enabled] is `false`.
 */
@Composable
public fun PersonaParticleField(
    modifier: Modifier = Modifier,
    preset: PersonaParticlePreset = PersonaParticlePreset.ComicStars,
    enabled: Boolean = true,
    maxParticles: Int = 20,
    seed: Int = 42,
) {
    if (!enabled || PersonaTheme.reducedMotion) return

    val colors = PersonaTheme.colors
    val primaryColor = colors.accentPrimary.copy(alpha = 0.55f)
    val secondaryColor = colors.accentSecondary.copy(alpha = 0.45f)
    val engine = remember(maxParticles, seed) {
        ParticleFieldEngine(maxParticles = maxParticles.coerceIn(4, 48), seed = seed)
    }
    SideEffect {
        engine.setPreset(preset)
    }

    val frameTimeMillis by rememberFrameTimeMillis()
    val particlePaths = rememberParticlePaths(preset)

    Canvas(modifier = modifier.fillMaxSize()) {
        engine.update(
            timeMillis = frameTimeMillis,
            worldSize = DpSize(width = size.width.toDp(), height = size.height.toDp()),
        )

        engine.activeParticles.fastForEach { particle ->
            val shape = particlePaths[particle.shapeIndex % particlePaths.size]
            val xPx = particle.xDp.dp.toPx()
            val yPx = particle.yDp.dp.toPx()
            val pivot = Offset(shape.size.width / 2f, shape.size.height / 2f)
            val tint = if (particle.useSecondaryColor) secondaryColor else primaryColor

            withTransform(
                transformBlock = {
                    translate(left = xPx, top = yPx)
                    rotate(degrees = particle.rotation, pivot = pivot)
                    scale(scale = particle.scale, pivot = pivot)
                },
            ) {
                drawPath(path = shape.path, color = tint)
            }
        }
    }
}

private class CachedParticlePath(
    val path: Path,
    val size: Size,
)

@Composable
private fun rememberParticlePaths(preset: PersonaParticlePreset): List<CachedParticlePath> {
    val density = LocalDensity.current
    return remember(density, preset) {
        val rawPaths = when (preset) {
            PersonaParticlePreset.GeometricShards -> listOf(ShardSvg1, ShardSvg2)
            PersonaParticlePreset.ComicStars -> listOf(StarSvg1, StarSvg2)
            PersonaParticlePreset.SakuraPetals -> listOf(PetalSvg1, PetalSvg2)
            PersonaParticlePreset.WinterFlakes -> listOf(FlakeSvg1, FlakeSvg2)
        }
        rawPaths.map { svg -> svg.toParticlePath(density) }
    }
}

private fun String.toParticlePath(density: Density): CachedParticlePath {
    val path = parsePersonaSvgPath(density = density, width = 20.dp, height = 20.dp)
    val bounds = path.getBounds()
    return CachedParticlePath(path = path, size = Size(bounds.width, bounds.height))
}

@Composable
private fun rememberFrameTimeMillis(): LongState {
    val millisState = remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) {
        val start = withFrameMillis { it }
        while (true) {
            withFrameMillis { now ->
                millisState.longValue = now - start
            }
        }
    }
    return millisState
}

internal class PooledParticle(
    var shapeIndex: Int = 0,
    var useSecondaryColor: Boolean = false,
    var xDp: Float = 0f,
    var yDp: Float = 0f,
    var scale: Float = 1f,
    var rotation: Float = 0f,
    var xSpeedDpPerSec: Float = 0f,
    var ySpeedDpPerSec: Float = 0f,
    var rotationSpeedDegPerSec: Float = 0f,
    var swayPeriod: Float = 0f,
    var swayAmplitude: Float = 0f,
)

/**
 * Pure-Kotlin fixed-capacity object-pooled particle simulator (zero per-frame allocations).
 */
internal class ParticleFieldEngine(
    val maxParticles: Int = 20,
    seed: Int = 42,
) {
    private val random = Random(seed)
    private val active = ArrayList<PooledParticle>(maxParticles)
    private val pool = ArrayDeque<PooledParticle>(maxParticles).apply {
        repeat(maxParticles) { addLast(PooledParticle()) }
    }

    val activeParticles: List<PooledParticle>
        get() = active

    val pooledCount: Int
        get() = pool.size

    private var currentPreset: PersonaParticlePreset? = null
    private var initialized = false
    private var nextSpawnTimeMs = 0L
    private var lastTimeMs = 0L

    fun setPreset(preset: PersonaParticlePreset) {
        if (currentPreset != preset) {
            currentPreset = preset
            reset()
        }
    }

    fun reset() {
        initialized = false
        while (active.isNotEmpty()) {
            pool.addLast(active.removeAt(active.lastIndex))
        }
        nextSpawnTimeMs = 0L
        lastTimeMs = 0L
    }

    fun update(timeMillis: Long, worldSize: DpSize) {
        val width = worldSize.width.value
        val height = worldSize.height.value
        if (width <= 0f || height <= 0f) return

        if (!initialized) {
            val initialCount = minOf(INITIAL_PARTICLES, maxParticles)
            repeat(initialCount) { spawn(width, height, inBounds = true) }
            initialized = true
            lastTimeMs = timeMillis
            return
        }

        if (timeMillis >= nextSpawnTimeMs && pool.isNotEmpty()) {
            nextSpawnTimeMs = timeMillis + MIN_SPAWN_INTERVAL_MS + random.nextLong(SPAWN_VARIANCE_MS)
            spawn(width, height, inBounds = false)
        }

        val deltaSec = ((timeMillis - lastTimeMs).coerceIn(0L, 100L)) / 1000f
        for (i in active.indices.reversed()) {
            val p = active[i]
            if (p.xDp < -DESPAWN_MARGIN_DP || p.yDp > height + DESPAWN_MARGIN_DP) {
                active.removeAt(i)
                pool.addLast(p)
            } else {
                p.rotation += p.rotationSpeedDegPerSec * deltaSec
                p.xDp += p.xSpeedDpPerSec * deltaSec
                p.yDp += (p.swayPeriod * sin(p.swayAmplitude * p.xDp)) + (p.ySpeedDpPerSec * deltaSec)
            }
        }
        lastTimeMs = timeMillis
    }

    private fun spawn(worldWidth: Float, worldHeight: Float, inBounds: Boolean) {
        val p = pool.removeFirstOrNull() ?: return
        p.shapeIndex = random.nextInt(2)
        p.useSecondaryColor = random.nextBoolean()
        p.xDp = if (inBounds) randomRange(0f, worldWidth) else randomRange(0f, worldWidth + 140f)
        p.yDp = if (inBounds) randomRange(0f, worldHeight) else -48f
        p.scale = randomRange(0.55f, 1.15f)
        p.rotation = randomRange(0f, 360f)
        p.xSpeedDpPerSec = randomRange(-55f, 8f)
        p.ySpeedDpPerSec = randomRange(42f, 76f)
        p.rotationSpeedDegPerSec = randomRange(18f, 34f) * if (random.nextBoolean()) 1f else -1f
        p.swayPeriod = randomRange(0.25f, 0.6f)
        p.swayAmplitude = randomRange(0.01f, 0.04f)
        active.add(p)
    }

    private fun randomRange(start: Float, end: Float): Float =
        start + random.nextFloat() * (end - start)

    private companion object {
        const val INITIAL_PARTICLES = 7
        const val MIN_SPAWN_INTERVAL_MS = 380L
        const val SPAWN_VARIANCE_MS = 520L
        const val DESPAWN_MARGIN_DP = 64f
    }
}

private const val ShardSvg1 = "M2,14 L18,2 L22,12 L6,22 Z"
private const val ShardSvg2 = "M0,6 L20,0 L16,18 L4,14 Z"
private const val StarSvg1 = "M12,0 L15,9 L24,12 L15,15 L12,24 L9,15 L0,12 L9,9 Z"
private const val StarSvg2 = "M12,2 L14,10 L22,12 L14,14 L12,22 L10,14 L2,12 L10,10 Z"
private const val PetalSvg1 = "M12,1 C18,4 22,12 14,22 C6,18 2,10 12,1 Z"
private const val PetalSvg2 = "M4,12 C8,4 16,2 22,8 C18,16 10,20 4,12 Z"
private const val FlakeSvg1 = "M11,1 H13 V23 H11 Z M1,11 H23 V13 H1 Z M4,5 L6,4 L20,18 L18,20 Z M18,4 L20,5 L6,20 L4,18 Z"
private const val FlakeSvg2 = "M12,1 L15,9 L23,12 L15,15 L12,23 L9,15 L1,12 L9,9 Z"
