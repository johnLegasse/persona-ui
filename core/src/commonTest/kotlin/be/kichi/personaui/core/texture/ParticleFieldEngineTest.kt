package be.kichi.personaui.core.texture

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import io.kotest.matchers.ints.shouldBeGreaterThan
import io.kotest.matchers.shouldBe
import kotlin.test.Test

internal class ParticleFieldEngineTest {

    @Test
    fun `particle pool conserves exact capacity across prolonged simulation and recycles cleanly`() {
        val max = 16
        val engine = ParticleFieldEngine(maxParticles = max, seed = 7)
        engine.setPreset(PersonaParticlePreset.ComicStars)
        val world = DpSize(width = 360.dp, height = 780.dp)

        // Simulate 300 frames at ~33ms (~10 seconds) so particles spawn and despawn repeatedly
        for (frame in 0..300) {
            engine.update(timeMillis = frame * 33L, worldSize = world)
            (engine.activeParticles.size + engine.pooledCount) shouldBe max
        }
        engine.activeParticles.size shouldBeGreaterThan 0

        // Switching preset returns every particle to the pool without losing any instance
        engine.setPreset(PersonaParticlePreset.GeometricShards)
        engine.activeParticles.size shouldBe 0
        engine.pooledCount shouldBe max
    }
}
