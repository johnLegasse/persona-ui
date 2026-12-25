package be.kichi.personaui.gallery

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import io.kotest.assertions.withClue
import io.kotest.matchers.doubles.shouldBeLessThanOrEqual
import io.kotest.matchers.shouldBe
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image
import java.awt.image.BufferedImage
import java.io.ByteArrayInputStream
import java.io.File
import javax.imageio.ImageIO
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Headless Skia Compose Multiplatform golden screenshot capture & pixel-diff verifier.
 *
 * Run with `-Dpersona.recordGoldens=true` to generate or update golden baselines under
 * `persona-ui/gallery/src/desktopTest/resources/goldens/`.
 */
internal object PersonaGoldenHarness {

    private const val CHANNEL_TOLERANCE = 3
    private const val MAX_MISMATCH_RATIO = 0.002 // 0.2% pixels max across host Skia builds

    fun verifyGolden(
        name: String,
        widthDp: Int,
        heightDp: Int,
        densityScale: Float = 2f,
        fontScale: Float = 1f,
        content: @Composable () -> Unit,
    ) {
        val widthPx = (widthDp * densityScale).roundToInt()
        val heightPx = (heightDp * densityScale).roundToInt()
        val renderedBytes = renderComposableToPng(
            widthPx = widthPx,
            heightPx = heightPx,
            density = Density(density = densityScale, fontScale = fontScale),
            content = content,
        )

        val recordMode = System.getProperty("persona.recordGoldens")?.toBoolean() == true
        val goldenDir = File(System.getProperty("persona.goldenDir"))
        val goldenFile = File(goldenDir, "$name.png")

        if (recordMode) {
            goldenDir.mkdirs()
            goldenFile.writeBytes(renderedBytes)
            // Sanity check: rendered output must not be blank or monochrome
            val renderedImg = ImageIO.read(ByteArrayInputStream(renderedBytes))
            renderedImg.width shouldBe widthPx
            renderedImg.height shouldBe heightPx
            assertHasVisualContent(name, renderedImg)
            return
        }

        withClue(
            "Golden file missing for '$name' at ${goldenFile.absolutePath}. " +
                "Run with -Dpersona.recordGoldens=true to record baselines.",
        ) {
            goldenFile.exists() shouldBe true
        }

        val expectedImg = ImageIO.read(goldenFile)
        val actualImg = ImageIO.read(ByteArrayInputStream(renderedBytes))
        actualImg.width shouldBe expectedImg.width
        actualImg.height shouldBe expectedImg.height

        val diffResult = compareImages(expectedImg, actualImg)
        if (diffResult.mismatchRatio > MAX_MISMATCH_RATIO) {
            val diffDir = File(System.getProperty("persona.diffDir"))
            diffDir.mkdirs()
            File(diffDir, "${name}_actual.png").writeBytes(renderedBytes)
            ImageIO.write(diffResult.diffImage, "png", File(diffDir, "${name}_diff.png"))
        }

        withClue(
            "Visual regression detected for '$name': " +
                "${diffResult.mismatchedPixels}/${diffResult.totalPixels} pixels differed " +
                "(${diffResult.mismatchRatio * 100.0}% > ${MAX_MISMATCH_RATIO * 100.0}%). " +
                "Inspect build/reports/persona-visual-diffs/${name}_diff.png",
        ) {
            diffResult.mismatchRatio shouldBeLessThanOrEqual MAX_MISMATCH_RATIO
        }
    }

    @OptIn(androidx.compose.ui.InternalComposeUiApi::class)
    private fun renderComposableToPng(
        widthPx: Int,
        heightPx: Int,
        density: Density,
        content: @Composable () -> Unit,
    ): ByteArray {
        val scene = ImageComposeScene(
            width = widthPx,
            height = heightPx,
            density = density,
        ) {
            CompositionLocalProvider(LocalDensity provides density) {
                content()
            }
        }
        return try {
            // Pump frames so async Compose Resource fonts load and entrance/chart animations settle
            var image: Image = scene.render(nanoTime = 0L)
            for (step in 1..12) {
                Thread.sleep(25)
                image = scene.render(nanoTime = step * 80_000_000L)
            }
            val encoded = image.encodeToData(EncodedImageFormat.PNG)
                ?: error("Failed to encode rendered Skia image to PNG")
            encoded.bytes
        } finally {
            scene.close()
        }
    }

    private fun assertHasVisualContent(name: String, image: BufferedImage) {
        val firstRgb = image.getRGB(0, 0)
        var distinctPixels = 0
        val step = 8
        for (y in 0 until image.height step step) {
            for (x in 0 until image.width step step) {
                if (image.getRGB(x, y) != firstRgb) {
                    distinctPixels++
                }
            }
        }
        withClue("Rendered image '$name' appears blank or single-colored") {
            (distinctPixels > 50) shouldBe true
        }
    }

    private data class ImageDiffResult(
        val totalPixels: Int,
        val mismatchedPixels: Int,
        val mismatchRatio: Double,
        val diffImage: BufferedImage,
    )

    private fun compareImages(expected: BufferedImage, actual: BufferedImage): ImageDiffResult {
        val width = expected.width
        val height = expected.height
        val diff = BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB)
        var mismatched = 0

        for (y in 0 until height) {
            for (x in 0 until width) {
                val e = expected.getRGB(x, y)
                val a = actual.getRGB(x, y)
                val dr = abs(((e shr 16) and 0xFF) - ((a shr 16) and 0xFF))
                val dg = abs(((e shr 8) and 0xFF) - ((a shr 8) and 0xFF))
                val db = abs((e and 0xFF) - (a and 0xFF))
                val da = abs(((e ushr 24) and 0xFF) - ((a ushr 24) and 0xFF))

                if (dr > CHANNEL_TOLERANCE || dg > CHANNEL_TOLERANCE || db > CHANNEL_TOLERANCE || da > CHANNEL_TOLERANCE) {
                    mismatched++
                    diff.setRGB(x, y, 0xFFFF00FF.toInt())
                } else {
                    val muted = (0x55 shl 24) or (a and 0x00FFFFFF)
                    diff.setRGB(x, y, muted)
                }
            }
        }

        val total = width * height
        return ImageDiffResult(
            totalPixels = total,
            mismatchedPixels = mismatched,
            mismatchRatio = mismatched.toDouble() / total.toDouble(),
            diffImage = diff,
        )
    }
}
