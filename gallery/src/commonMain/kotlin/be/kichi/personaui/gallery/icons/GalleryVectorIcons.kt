package be.kichi.personaui.gallery.icons

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import be.kichi.personaui.core.theme.PersonaTheme

/**
 * Pure Compose Foundation vector silhouettes and geometric illustrations used by `:persona-ui:gallery`
 * without requiring Material icon dependencies or third-party artwork.
 */
internal object GalleryIcons {

    val Home: ImageVector by lazy {
        icon("Home") {
            moveTo(12f, 3f)
            lineTo(2f, 12f)
            horizontalLineTo(5f)
            verticalLineTo(21f)
            horizontalLineTo(10f)
            verticalLineTo(15f)
            horizontalLineTo(14f)
            verticalLineTo(21f)
            horizontalLineTo(19f)
            verticalLineTo(12f)
            horizontalLineTo(22f)
            close()
        }
    }

    val Analytics: ImageVector by lazy {
        icon("Analytics") {
            bar(x = 4f, top = 13f, width = 4f, bottom = 20f)
            bar(x = 10f, top = 5f, width = 4f, bottom = 20f)
            bar(x = 16f, top = 10f, width = 4f, bottom = 20f)
        }
    }

    val Budget: ImageVector by lazy {
        icon("Budget") {
            moveTo(11f, 3f)
            arcTo(9f, 9f, 0f, isMoreThanHalf = true, isPositiveArc = false, 20f, 13f)
            horizontalLineTo(11f)
            close()
            moveTo(13f, 2f)
            verticalLineTo(11f)
            horizontalLineTo(22f)
            arcTo(9f, 9f, 0f, isMoreThanHalf = false, isPositiveArc = false, 13f, 2f)
            close()
        }
    }

    val More: ImageVector by lazy {
        icon("More") {
            dot(cx = 6f, cy = 12f, r = 2f)
            dot(cx = 12f, cy = 12f, r = 2f)
            dot(cx = 18f, cy = 12f, r = 2f)
        }
    }

    val CatalogGrid: ImageVector by lazy {
        icon("CatalogGrid") {
            bar(x = 3f, top = 3f, width = 7.5f, bottom = 10.5f)
            bar(x = 13.5f, top = 3f, width = 7.5f, bottom = 10.5f)
            bar(x = 3f, top = 13.5f, width = 7.5f, bottom = 21f)
            bar(x = 13.5f, top = 13.5f, width = 7.5f, bottom = 21f)
        }
    }

    val SparkStar: ImageVector by lazy {
        icon("SparkStar") {
            moveTo(12f, 2f)
            lineTo(14.8f, 9.2f)
            lineTo(22f, 12f)
            lineTo(14.8f, 14.8f)
            lineTo(12f, 22f)
            lineTo(9.2f, 14.8f)
            lineTo(2f, 12f)
            lineTo(9.2f, 9.2f)
            close()
        }
    }

    val Accounts: ImageVector by lazy {
        icon("Accounts") {
            moveTo(12f, 2f)
            lineTo(2f, 7f)
            verticalLineTo(9f)
            horizontalLineTo(22f)
            verticalLineTo(7f)
            close()
            bar(x = 4f, top = 11f, width = 3f, bottom = 18f)
            bar(x = 10.5f, top = 11f, width = 3f, bottom = 18f)
            bar(x = 17f, top = 11f, width = 3f, bottom = 18f)
            bar(x = 2f, top = 19f, width = 20f, bottom = 22f)
        }
    }

    val Goals: ImageVector by lazy {
        ImageVector.Builder(
            name = "Goals",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.6f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
            ) {
                moveTo(12f, 3f)
                arcTo(9f, 9f, 0f, isMoreThanHalf = true, isPositiveArc = true, 11.99f, 3f)
                moveTo(12f, 7.5f)
                arcTo(4.5f, 4.5f, 0f, isMoreThanHalf = true, isPositiveArc = true, 11.99f, 7.5f)
            }
            path(fill = SolidColor(Color.Black)) {
                dot(cx = 12f, cy = 12f, r = 2f)
            }
        }.build()
    }

    val Reports: ImageVector by lazy {
        icon("Reports") {
            bar(x = 3f, top = 12f, width = 4.5f, bottom = 21f)
            bar(x = 9.75f, top = 4f, width = 4.5f, bottom = 21f)
            bar(x = 16.5f, top = 8f, width = 4.5f, bottom = 21f)
        }
    }

    val Notifications: ImageVector by lazy {
        icon("Notifications") {
            moveTo(12f, 2f)
            curveTo(8.7f, 2f, 6f, 4.7f, 6f, 8f)
            verticalLineTo(14f)
            lineTo(3.5f, 17f)
            verticalLineTo(18.5f)
            horizontalLineTo(20.5f)
            verticalLineTo(17f)
            lineTo(18f, 14f)
            verticalLineTo(8f)
            curveTo(18f, 4.7f, 15.3f, 2f, 12f, 2f)
            close()
            moveTo(9.5f, 19.5f)
            horizontalLineTo(14.5f)
            curveTo(14.5f, 21f, 13.4f, 22f, 12f, 22f)
            curveTo(10.6f, 22f, 9.5f, 21f, 9.5f, 19.5f)
            close()
        }
    }

    val Settings: ImageVector by lazy {
        ImageVector.Builder(
            name = "Settings",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(10f, 2f)
                horizontalLineTo(14f)
                verticalLineTo(5f)
                lineTo(16.2f, 5.9f)
                lineTo(18.4f, 3.8f)
                lineTo(21.2f, 6.6f)
                lineTo(19.1f, 8.8f)
                lineTo(20f, 11f)
                horizontalLineTo(23f)
                verticalLineTo(15f)
                horizontalLineTo(20f)
                lineTo(19.1f, 17.2f)
                lineTo(21.2f, 19.4f)
                lineTo(18.4f, 22.2f)
                lineTo(16.2f, 20.1f)
                lineTo(14f, 21f)
                verticalLineTo(23f)
                horizontalLineTo(10f)
                verticalLineTo(21f)
                lineTo(7.8f, 20.1f)
                lineTo(5.6f, 22.2f)
                lineTo(2.8f, 19.4f)
                lineTo(4.9f, 17.2f)
                lineTo(4f, 15f)
                horizontalLineTo(1f)
                verticalLineTo(11f)
                horizontalLineTo(4f)
                lineTo(4.9f, 8.8f)
                lineTo(2.8f, 6.6f)
                lineTo(5.6f, 3.8f)
                lineTo(7.8f, 5.9f)
                lineTo(10f, 5f)
                close()
            }
            path(fill = SolidColor(Color.White)) {
                dot(cx = 12f, cy = 13f, r = 3.5f)
            }
        }.build()
    }

    val ArrowBack: ImageVector by lazy {
        icon("ArrowBack") {
            moveTo(20f, 10.5f)
            horizontalLineTo(8.5f)
            lineTo(13.5f, 5.5f)
            lineTo(11.4f, 3.4f)
            lineTo(2.8f, 12f)
            lineTo(11.4f, 20.6f)
            lineTo(13.5f, 18.5f)
            lineTo(8.5f, 13.5f)
            horizontalLineTo(20f)
            close()
        }
    }

    val FilterSliders: ImageVector by lazy {
        icon("FilterSliders") {
            bar(x = 3f, top = 5f, width = 18f, bottom = 7.2f)
            bar(x = 13f, top = 3.5f, width = 3f, bottom = 8.7f)
            bar(x = 3f, top = 11f, width = 18f, bottom = 13.2f)
            bar(x = 7f, top = 9.5f, width = 3f, bottom = 14.7f)
            bar(x = 3f, top = 17f, width = 18f, bottom = 19.2f)
            bar(x = 15f, top = 15.5f, width = 3f, bottom = 20.7f)
        }
    }

    val EditPencil: ImageVector by lazy {
        icon("EditPencil") {
            moveTo(3f, 17.25f)
            verticalLineTo(21f)
            horizontalLineTo(6.75f)
            lineTo(17.81f, 9.94f)
            lineTo(14.06f, 6.19f)
            close()
            moveTo(20.71f, 7.04f)
            lineTo(16.96f, 3.29f)
            lineTo(15.13f, 5.12f)
            lineTo(18.88f, 8.87f)
            close()
        }
    }

    val ShoppingCart: ImageVector by lazy {
        icon("ShoppingCart") {
            moveTo(2f, 4f)
            horizontalLineTo(5.2f)
            lineTo(7.4f, 14.5f)
            horizontalLineTo(18.6f)
            lineTo(21f, 7f)
            horizontalLineTo(6.8f)
            lineTo(6.2f, 5f)
            horizontalLineTo(2f)
            close()
            dot(cx = 9f, cy = 19f, r = 1.9f)
            dot(cx = 17f, cy = 19f, r = 1.9f)
        }
    }

    val TransitTrain: ImageVector by lazy {
        icon("TransitTrain") {
            moveTo(6f, 3f)
            horizontalLineTo(18f)
            lineTo(19.5f, 5.5f)
            verticalLineTo(16.5f)
            lineTo(17.5f, 18.5f)
            lineTo(19.5f, 21f)
            horizontalLineTo(16.5f)
            lineTo(15f, 19f)
            horizontalLineTo(9f)
            lineTo(7.5f, 21f)
            horizontalLineTo(4.5f)
            lineTo(6.5f, 18.5f)
            lineTo(4.5f, 16.5f)
            verticalLineTo(5.5f)
            close()
            bar(x = 7f, top = 6.5f, width = 10f, bottom = 11.5f)
        }
    }

    val DiningUtensils: ImageVector by lazy {
        icon("DiningUtensils") {
            bar(x = 5f, top = 3f, width = 1.8f, bottom = 10f)
            bar(x = 8.1f, top = 3f, width = 1.8f, bottom = 10f)
            bar(x = 11.2f, top = 3f, width = 1.8f, bottom = 10f)
            bar(x = 5f, top = 9.5f, width = 8f, bottom = 11.5f)
            bar(x = 8f, top = 11f, width = 2.2f, bottom = 21f)
            moveTo(16f, 3f)
            horizontalLineTo(19f)
            verticalLineTo(21f)
            horizontalLineTo(16.8f)
            verticalLineTo(13.5f)
            horizontalLineTo(15f)
            verticalLineTo(5f)
            close()
        }
    }

    val ShoppingBag: ImageVector by lazy {
        icon("ShoppingBag") {
            moveTo(5f, 8f)
            horizontalLineTo(19f)
            lineTo(20.5f, 21f)
            horizontalLineTo(3.5f)
            close()
            moveTo(8.5f, 8f)
            verticalLineTo(6.5f)
            curveTo(8.5f, 4.3f, 10f, 3f, 12f, 3f)
            curveTo(14f, 3f, 15.5f, 4.3f, 15.5f, 6.5f)
            verticalLineTo(8f)
            horizontalLineTo(13.5f)
            verticalLineTo(6.5f)
            curveTo(13.5f, 5.4f, 12.9f, 4.8f, 12f, 4.8f)
            curveTo(11.1f, 4.8f, 10.5f, 5.4f, 10.5f, 6.5f)
            verticalLineTo(8f)
            close()
        }
    }

    val Gamepad: ImageVector by lazy {
        icon("Gamepad") {
            moveTo(5f, 8f)
            horizontalLineTo(19f)
            lineTo(21.5f, 17f)
            lineTo(18f, 19f)
            lineTo(15.5f, 15.5f)
            horizontalLineTo(8.5f)
            lineTo(6f, 19f)
            lineTo(2.5f, 17f)
            close()
        }
    }

    private fun icon(name: String, block: PathBuilder.() -> Unit): ImageVector =
        ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(fill = SolidColor(Color.Black), pathBuilder = block)
        }.build()

    private fun PathBuilder.bar(x: Float, top: Float, width: Float, bottom: Float) {
        moveTo(x, top)
        horizontalLineTo(x + width)
        verticalLineTo(bottom)
        horizontalLineTo(x)
        close()
    }

    private fun PathBuilder.dot(cx: Float, cy: Float, r: Float) {
        moveTo(cx, cy - r)
        arcTo(r, r, 0f, isMoreThanHalf = true, isPositiveArc = true, cx - 0.01f, cy - r)
        close()
    }
}

/**
 * Original geometric comic bust placeholder demonstrating how consumer artwork slots into
 * [be.kichi.personaui.components.chrome.PersonaHeroHeader] and [be.kichi.personaui.components.avatar.PersonaPopOutAvatar].
 */
@Composable
internal fun StylizedComicBust(
    modifier: Modifier = Modifier,
) {
    val colors = PersonaTheme.colors
    Spacer(
        modifier = modifier
            .size(width = 124.dp, height = 132.dp)
            .drawWithCache {
                val w = size.width
                val h = size.height
                val torso = Path().apply {
                    moveTo(w * 0.14f, h)
                    lineTo(w * 0.28f, h * 0.66f)
                    lineTo(w * 0.50f, h * 0.74f)
                    lineTo(w * 0.74f, h * 0.65f)
                    lineTo(w * 0.90f, h)
                    close()
                }
                val hair = Path().apply {
                    moveTo(w * 0.24f, h * 0.64f)
                    lineTo(w * 0.18f, h * 0.30f)
                    lineTo(w * 0.36f, h * 0.08f)
                    lineTo(w * 0.68f, h * 0.06f)
                    lineTo(w * 0.86f, h * 0.28f)
                    lineTo(w * 0.80f, h * 0.64f)
                    lineTo(w * 0.68f, h * 0.56f)
                    lineTo(w * 0.32f, h * 0.56f)
                    close()
                }
                val face = Path().apply {
                    moveTo(w * 0.34f, h * 0.28f)
                    lineTo(w * 0.68f, h * 0.26f)
                    lineTo(w * 0.66f, h * 0.56f)
                    lineTo(w * 0.51f, h * 0.66f)
                    lineTo(w * 0.36f, h * 0.56f)
                    close()
                }
                val visor = Path().apply {
                    moveTo(w * 0.35f, h * 0.40f)
                    lineTo(w * 0.67f, h * 0.38f)
                    lineTo(w * 0.63f, h * 0.46f)
                    lineTo(w * 0.39f, h * 0.47f)
                    close()
                }
                val faceStroke = Stroke(width = 2.5.dp.toPx(), join = StrokeJoin.Miter)
                val eyeRadius = 3.dp.toPx()
                val leftEye = Offset(w * 0.44f, h * 0.43f)
                val rightEye = Offset(w * 0.58f, h * 0.42f)

                onDrawBehind {
                    drawPath(torso, color = colors.ink)
                    drawPath(hair, color = colors.ink)
                    drawPath(face, color = colors.surfacePaper)
                    drawPath(face, color = colors.ink, style = faceStroke)
                    drawPath(visor, color = colors.ink)
                    drawCircle(color = colors.accentPrimary, radius = eyeRadius, center = leftEye)
                    drawCircle(color = colors.accentPrimary, radius = eyeRadius, center = rightEye)
                }
            },
    )
}

/**
 * Original stylized dark cityscape silhouette for Reference Screen 4's footer slogan banner.
 */
@Composable
internal fun StylizedCityscapeSilhouette(
    modifier: Modifier = Modifier,
) {
    val colors = PersonaTheme.colors
    Spacer(
        modifier = modifier
            .size(width = 148.dp, height = 74.dp)
            .drawWithCache {
                val w = size.width
                val h = size.height
                val skyline = Path().apply {
                    moveTo(0f, h)
                    lineTo(0f, h * 0.55f)
                    lineTo(w * 0.14f, h * 0.55f)
                    lineTo(w * 0.14f, h * 0.32f)
                    lineTo(w * 0.26f, h * 0.32f)
                    lineTo(w * 0.26f, h * 0.48f)
                    lineTo(w * 0.38f, h * 0.48f)
                    lineTo(w * 0.38f, h * 0.16f)
                    lineTo(w * 0.44f, h * 0.16f)
                    lineTo(w * 0.44f, h * 0.04f)
                    lineTo(w * 0.47f, h * 0.04f)
                    lineTo(w * 0.47f, h * 0.16f)
                    lineTo(w * 0.58f, h * 0.16f)
                    lineTo(w * 0.58f, h * 0.42f)
                    lineTo(w * 0.70f, h * 0.42f)
                    lineTo(w * 0.70f, h * 0.22f)
                    lineTo(w * 0.86f, h * 0.22f)
                    lineTo(w * 0.86f, h * 0.38f)
                    lineTo(w, h * 0.38f)
                    lineTo(w, h)
                    close()
                }
                val windowSize = Size(width = 3.dp.toPx(), height = 4.dp.toPx())
                val windowColor = colors.accentSecondary.copy(alpha = 0.85f)
                val windowOffsets = listOf(
                    Offset(w * 0.18f, h * 0.42f),
                    Offset(w * 0.42f, h * 0.28f),
                    Offset(w * 0.49f, h * 0.36f),
                    Offset(w * 0.74f, h * 0.32f),
                    Offset(w * 0.79f, h * 0.44f),
                )

                onDrawBehind {
                    drawPath(skyline, color = colors.ink)
                    for (i in windowOffsets.indices) {
                        drawRect(color = windowColor, topLeft = windowOffsets[i], size = windowSize)
                    }
                }
            },
    )
}

/**
 * Original minimal geometric feline mascot placeholder for dialogue callout showcases.
 */
@Composable
internal fun StylizedCatMascot(
    modifier: Modifier = Modifier,
) {
    val colors = PersonaTheme.colors
    Spacer(
        modifier = modifier
            .size(width = 74.dp, height = 78.dp)
            .drawWithCache {
                val w = size.width
                val h = size.height
                val silhouette = Path().apply {
                    moveTo(w * 0.14f, h * 0.88f)
                    lineTo(w * 0.12f, h * 0.42f)
                    lineTo(w * 0.08f, h * 0.08f)
                    lineTo(w * 0.36f, h * 0.24f)
                    lineTo(w * 0.64f, h * 0.24f)
                    lineTo(w * 0.92f, h * 0.08f)
                    lineTo(w * 0.88f, h * 0.42f)
                    lineTo(w * 0.86f, h * 0.88f)
                    close()
                }
                val outlineStroke = Stroke(width = 2.dp.toPx(), join = StrokeJoin.Miter)
                val muzzle = Path().apply {
                    moveTo(w * 0.22f, h * 0.56f)
                    lineTo(w * 0.78f, h * 0.56f)
                    lineTo(w * 0.70f, h * 0.80f)
                    lineTo(w * 0.30f, h * 0.80f)
                    close()
                }
                val scarf = Path().apply {
                    moveTo(w * 0.18f, h * 0.80f)
                    lineTo(w * 0.82f, h * 0.80f)
                    lineTo(w * 0.74f, h * 0.96f)
                    lineTo(w * 0.26f, h * 0.96f)
                    close()
                }
                val eyeWhiteR = w * 0.14f
                val eyeIrisR = w * 0.08f
                val leftWhite = Offset(w * 0.35f, h * 0.46f)
                val rightWhite = Offset(w * 0.65f, h * 0.46f)
                val leftIris = Offset(w * 0.36f, h * 0.47f)
                val rightIris = Offset(w * 0.64f, h * 0.47f)
                val irisColor = colors.chartSeries[1]

                onDrawBehind {
                    drawPath(silhouette, color = colors.ink)
                    drawPath(silhouette, color = colors.surfacePaper, style = outlineStroke)
                    drawPath(muzzle, color = colors.surfacePaper)
                    drawCircle(color = colors.surfacePaper, radius = eyeWhiteR, center = leftWhite)
                    drawCircle(color = colors.surfacePaper, radius = eyeWhiteR, center = rightWhite)
                    drawCircle(color = irisColor, radius = eyeIrisR, center = leftIris)
                    drawCircle(color = irisColor, radius = eyeIrisR, center = rightIris)
                    drawPath(scarf, color = colors.accentSecondary)
                }
            },
    )
}
