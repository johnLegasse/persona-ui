package be.kichi.personaui.gallery

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import be.kichi.personaui.charts.bar.PersonaBarChart
import be.kichi.personaui.charts.bar.PersonaBarEntry
import be.kichi.personaui.charts.bar.PersonaBarOrientation
import be.kichi.personaui.charts.bar.PersonaBarSeries
import be.kichi.personaui.charts.gauge.PersonaDualTelemetryStrip
import be.kichi.personaui.components.badge.PersonaActionHintBar
import be.kichi.personaui.components.badge.PersonaKeycapPrompt
import be.kichi.personaui.components.badge.PersonaModifierChip
import be.kichi.personaui.components.badge.PersonaModifierDirection
import be.kichi.personaui.components.badge.PersonaStampBadge
import be.kichi.personaui.components.badge.PersonaStarburstBadge
import be.kichi.personaui.components.badge.PersonaStarburstSticker
import be.kichi.personaui.components.badge.PersonaStatusTag
import be.kichi.personaui.components.badge.PersonaStatusTone
import be.kichi.personaui.components.card.PersonaCard
import be.kichi.personaui.components.card.PersonaCardTone
import be.kichi.personaui.components.card.PersonaPaletteSwatchStrip
import be.kichi.personaui.components.card.PersonaSelectableOptionCard
import be.kichi.personaui.components.card.PersonaStatRowItem
import be.kichi.personaui.components.card.PersonaSteppedStatCard
import be.kichi.personaui.components.chrome.PersonaSectionRibbon
import be.kichi.personaui.components.chrome.PersonaSectionRibbonStyle
import be.kichi.personaui.components.chrome.PersonaTopBar
import be.kichi.personaui.components.command.PersonaCommandAction
import be.kichi.personaui.components.command.PersonaCommandLayout
import be.kichi.personaui.components.command.PersonaCommandMenu
import be.kichi.personaui.components.control.PersonaButton
import be.kichi.personaui.components.control.PersonaButtonVariant
import be.kichi.personaui.components.control.PersonaExtendedFab
import be.kichi.personaui.components.control.PersonaFab
import be.kichi.personaui.components.control.PersonaFabShape
import be.kichi.personaui.components.control.PersonaFabSize
import be.kichi.personaui.components.control.PersonaFabStyle
import be.kichi.personaui.components.control.PersonaSegmentOption
import be.kichi.personaui.components.control.PersonaSegmentedControl
import be.kichi.personaui.components.feedback.PersonaInlineBanner
import be.kichi.personaui.components.feedback.PersonaInlineBannerTone
import be.kichi.personaui.components.input.PersonaCalendarDate
import be.kichi.personaui.components.input.PersonaCalendarDatePicker
import be.kichi.personaui.components.input.PersonaCalendarMonth
import be.kichi.personaui.components.input.PersonaCalendarStyle
import be.kichi.personaui.components.input.PersonaDropdownField
import be.kichi.personaui.components.input.PersonaDropdownOption
import be.kichi.personaui.components.input.PersonaNumberStepper
import be.kichi.personaui.components.input.PersonaNumberStepperStyle
import be.kichi.personaui.components.input.PersonaNumericKeypad
import be.kichi.personaui.components.input.PersonaPinField
import be.kichi.personaui.components.input.PersonaSearchBar
import be.kichi.personaui.components.input.PersonaSearchBarStyle
import be.kichi.personaui.components.input.PersonaSlider
import be.kichi.personaui.components.input.PersonaSwitch
import be.kichi.personaui.components.list.PersonaDataTable
import be.kichi.personaui.components.list.PersonaSortDirection
import be.kichi.personaui.components.list.PersonaTableAlignment
import be.kichi.personaui.components.list.PersonaTableCell
import be.kichi.personaui.components.list.PersonaTableCellTone
import be.kichi.personaui.components.list.PersonaTableColumn
import be.kichi.personaui.components.list.PersonaTableRow
import be.kichi.personaui.components.list.PersonaTableSortState
import be.kichi.personaui.components.list.PersonaTableStyle
import be.kichi.personaui.components.motion.PersonaWipeOverlay
import be.kichi.personaui.components.motion.PersonaWipeStyle
import be.kichi.personaui.components.navigation.PersonaStepIndicator
import be.kichi.personaui.components.navigation.PersonaStepItem
import be.kichi.personaui.components.navigation.PersonaTabItem
import be.kichi.personaui.components.navigation.PersonaTabRow
import be.kichi.personaui.components.navigation.PersonaTabRowStyle
import be.kichi.personaui.components.overlay.PersonaDialog
import be.kichi.personaui.components.overlay.PersonaImpactCallout
import be.kichi.personaui.components.scaffold.PersonaScaffold
import be.kichi.personaui.core.color.PersonaPalettePreset
import be.kichi.personaui.core.primitive.PersonaIcon
import be.kichi.personaui.core.primitive.PersonaRansomStyle
import be.kichi.personaui.core.primitive.PersonaRansomText
import be.kichi.personaui.core.primitive.PersonaText
import be.kichi.personaui.core.shape.ParallelogramShape
import be.kichi.personaui.core.shape.PersonaCutouts
import be.kichi.personaui.core.surface.PersonaSurface
import be.kichi.personaui.core.texture.PersonaBackdrop
import be.kichi.personaui.core.texture.PersonaBackdropPreset
import be.kichi.personaui.core.texture.PersonaSplatterZone
import be.kichi.personaui.core.texture.personaInkSplatter
import be.kichi.personaui.core.theme.PersonaBorderStyle
import be.kichi.personaui.core.theme.PersonaShadowSpec
import be.kichi.personaui.core.theme.PersonaTheme
import be.kichi.personaui.gallery.icons.GalleryIcons
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentSetOf
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image
import java.awt.image.BufferedImage
import java.io.ByteArrayInputStream
import java.io.File
import javax.imageio.IIOImage
import javax.imageio.ImageIO
import javax.imageio.ImageTypeSpecifier
import javax.imageio.metadata.IIOMetadataNode
import javax.imageio.stream.FileImageOutputStream
import kotlin.math.roundToInt
import kotlin.test.Test

/**
 * On-demand headless Skia generator for README showcase media (`docs/media/`).
 *
 * Skipped during regular CI/unit test runs; invoke explicitly with:
 * ```bash
 * ./gradlew :gallery:desktopTest -Dpersona.generateMedia=true --tests "*PersonaMediaGeneratorTest*"
 * ```
 */
internal class PersonaMediaGeneratorTest {

    private data class GifFrame(
        val image: BufferedImage,
        val delayCentiseconds: Int,
    )

    @Test
    fun `generate readme showcase media assets when enabled`() {
        if (System.getProperty("persona.generateMedia")?.toBoolean() != true) return

        val mediaDir = File(System.getProperty("persona.mediaDir"))
        mediaDir.mkdirs()

        // 1. Hero Banner (1360x420 @ 2x)
        renderPng(
            file = File(mediaDir, "hero-banner.png"),
            widthDp = 680,
            heightDp = 210,
            densityScale = 2f,
        ) {
            HeroBannerComposition()
        }

        // 2. Multi-Palette Strip (uniform 360x740 @ 2x)
        renderPng(File(mediaDir, "palette-crimson.png"), 360, 740, 2f) {
            PersonaFinancesScreenShowcase(palette = PersonaPalettePreset.PhantomCrimson)
        }
        renderPng(File(mediaDir, "palette-velvet-blue.png"), 360, 740, 2f) {
            PersonaFinancesScreenShowcase(palette = PersonaPalettePreset.VelvetBlue)
        }
        renderPng(File(mediaDir, "palette-midnight-yellow.png"), 360, 740, 2f) {
            PersonaFinancesScreenShowcase(palette = PersonaPalettePreset.MidnightYellow)
        }

        // 3. Reference Finance App Screens (uniform 360x740 @ 2x)
        renderPng(File(mediaDir, "demo-spending.png"), 360, 740, 2f) {
            PersonaSpendingScreenShowcase(palette = PersonaPalettePreset.PhantomCrimson)
        }
        renderPng(File(mediaDir, "demo-budget.png"), 360, 740, 2f) {
            PersonaBudgetScreenShowcase(palette = PersonaPalettePreset.PhantomCrimson)
        }
        renderPng(File(mediaDir, "demo-more.png"), 360, 740, 2f) {
            PersonaMoreScreenShowcase(palette = PersonaPalettePreset.PhantomCrimson)
        }

        // 4. P5R Signature Kit (uniform 360x740 @ 2x)
        renderPng(File(mediaDir, "p5r-hub-phone.png"), 360, 740, 2f) {
            PersonaTheme(
                colors = PersonaPalettePreset.PhantomCrimson.toColors(),
                reducedMotion = true,
            ) {
                PersonaP5InteractiveHubScreen(
                    palette = PersonaPalettePreset.PhantomCrimson,
                    onSelectPalette = {},
                    onBackClick = {},
                )
            }
        }
        renderPng(File(mediaDir, "p5r-collage-velvet.png"), 360, 740, 2f) {
            PersonaP5CoreShowcase(
                palette = PersonaPalettePreset.VelvetBlue,
                reducedMotion = true,
            )
        }
        renderPng(File(mediaDir, "p5r-theatrical.png"), 360, 740, 2f) {
            PersonaP5TheatricalOverlayShowcase(palette = PersonaPalettePreset.PhantomCrimson)
        }
        renderPng(File(mediaDir, "p5r-mid-wipe.png"), 360, 740, 2f) {
            PersonaP5MidWipeShowcase(palette = PersonaPalettePreset.PhantomCrimson)
        }

        // 5. Curated Component Gallery Viewports (uniform 360x740 @ 2x)
        renderPng(File(mediaDir, "gallery-catalog.png"), 360, 740, 2f) {
            PersonaGalleryApp(
                state = PersonaGalleryAppState(
                    initialTab = PersonaGalleryTab.Catalog,
                    initialPalette = PersonaPalettePreset.PhantomCrimson,
                    initialReducedMotion = true,
                ),
            )
        }
        renderPng(File(mediaDir, "gallery-controls.png"), 360, 740, 2f) {
            CuratedControlsMediaComposition()
        }
        renderPng(File(mediaDir, "gallery-charts-table.png"), 360, 740, 2f) {
            CuratedChartsAndTableComposition()
        }
        renderPng(File(mediaDir, "gallery-calendar-nav.png"), 360, 740, 2f) {
            CuratedCalendarAndNavComposition()
        }
        renderPng(File(mediaDir, "gallery-app-patterns.png"), 360, 740, 2f) {
            CuratedAppPatternsComposition()
        }
        renderPng(File(mediaDir, "gallery-overlays.png"), 360, 740, 2f) {
            CuratedOverlaysComposition()
        }

        // 6. Desktop Adaptive Showcase (960x640 @ 1.5x = 1440x960)
        renderPng(File(mediaDir, "desktop-p5r-hub.png"), 960, 640, 1.5f) {
            PersonaTheme(
                colors = PersonaPalettePreset.PhantomCrimson.toColors(),
                reducedMotion = true,
            ) {
                PersonaP5InteractiveHubScreen(
                    palette = PersonaPalettePreset.PhantomCrimson,
                    onSelectPalette = {},
                    onBackClick = {},
                )
            }
        }
        renderPng(File(mediaDir, "desktop-catalog-rail.png"), 960, 640, 1.5f) {
            PersonaGalleryApp(
                state = PersonaGalleryAppState(
                    initialTab = PersonaGalleryTab.Catalog,
                    initialPalette = PersonaPalettePreset.PhantomCrimson,
                    initialReducedMotion = true,
                ),
            )
        }
        renderPng(File(mediaDir, "desktop-more-rail.png"), 960, 640, 1.5f) {
            PersonaMoreScreenShowcase(palette = PersonaPalettePreset.PhantomCrimson)
        }
        renderPng(File(mediaDir, "desktop-data-display.png"), 960, 640, 1.5f) {
            PersonaDataDisplayShowcase(
                palette = PersonaPalettePreset.VelvetBlue,
                reducedMotion = true,
            )
        }

        // 7. Seamless Animated Motion GIF (all 3 palettes + all 3 wipes + stepped cursor + 1 MORE!)
        generateMotionGif(File(mediaDir, "persona-motion.gif"))
    }

    @OptIn(androidx.compose.ui.InternalComposeUiApi::class)
    private fun renderPng(
        file: File,
        widthDp: Int,
        heightDp: Int,
        densityScale: Float,
        content: @Composable () -> Unit,
    ) {
        val widthPx = (widthDp * densityScale).roundToInt()
        val heightPx = (heightDp * densityScale).roundToInt()
        val density = Density(density = densityScale, fontScale = 1f)
        val scene = ImageComposeScene(width = widthPx, height = heightPx, density = density) {
            CompositionLocalProvider(LocalDensity provides density) {
                content()
            }
        }
        try {
            var image: Image = scene.render(nanoTime = 0L)
            for (step in 1..12) {
                Thread.sleep(20)
                image = scene.render(nanoTime = step * 80_000_000L)
            }
            val bytes = image.encodeToData(EncodedImageFormat.PNG)?.bytes
                ?: error("Failed to encode PNG for ${file.name}")
            file.writeBytes(bytes)
        } finally {
            scene.close()
        }
    }

    @OptIn(androidx.compose.ui.InternalComposeUiApi::class)
    private fun generateMotionGif(targetFile: File) {
        val widthDp = 360
        val heightDp = 700
        val densityScale = 1.15f
        val widthPx = (widthDp * densityScale).roundToInt()
        val heightPx = (heightDp * densityScale).roundToInt()
        val density = Density(density = densityScale, fontScale = 1f)

        var activeSceneIndex by mutableIntStateOf(0)
        var wipeStyle by mutableStateOf(PersonaWipeStyle.DiagonalSlashWipe)
        var wipeProgress by mutableFloatStateOf(0f)
        var wipePrimary by mutableStateOf(PersonaPalettePreset.PhantomCrimson.toColors().accentPrimary)
        var wipeSecondary by mutableStateOf(PersonaPalettePreset.PhantomCrimson.toColors().canvas)
        var hudSelectedId by mutableStateOf("persona")
        var showImpact by mutableStateOf(false)

        val scene = ImageComposeScene(width = widthPx, height = heightPx, density = density) {
            CompositionLocalProvider(LocalDensity provides density) {
                Box(modifier = Modifier.fillMaxSize()) {
                    when (activeSceneIndex) {
                        0 -> PersonaFinancesScreenShowcase(
                            palette = PersonaPalettePreset.PhantomCrimson,
                        )

                        1 -> PersonaSpendingScreenShowcase(
                            palette = PersonaPalettePreset.VelvetBlue,
                        )

                        else -> AnimatedHudScene(
                            selectedCommandId = hudSelectedId,
                            showImpact = showImpact,
                        )
                    }

                    if (wipeProgress > 0f && wipeProgress < 1f) {
                        PersonaWipeOverlay(
                            progressProvider = { wipeProgress },
                            wipeStyle = wipeStyle,
                            primaryColor = wipePrimary,
                            secondaryColor = wipeSecondary,
                            borderColor = Color.White,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            }
        }

        val frames = mutableListOf<GifFrame>()
        var clockNs = 0L

        fun pumpAndCapture(delayCs: Int, settleSteps: Int = 1, stepNs: Long = 60_000_000L) {
            var img: Image = scene.render(nanoTime = clockNs)
            repeat(settleSteps) {
                clockNs += stepNs
                img = scene.render(nanoTime = clockNs)
            }
            frames.add(GifFrame(image = skiaToRgbBufferedImage(img), delayCentiseconds = delayCs))
        }

        fun recordWipe(
            style: PersonaWipeStyle,
            nextScene: Int,
            primary: Color,
            secondary: Color,
        ) {
            wipeStyle = style
            wipePrimary = primary
            wipeSecondary = secondary
            val coverSteps = listOf(0.10f, 0.22f, 0.36f, 0.48f)
            val revealSteps = listOf(0.54f, 0.66f, 0.78f, 0.90f)
            for (p in coverSteps) {
                wipeProgress = p
                pumpAndCapture(delayCs = 5)
            }
            activeSceneIndex = nextScene
            // Pre-settle newly composed screen behind full cover
            wipeProgress = 0.50f
            repeat(6) {
                clockNs += 80_000_000L
                scene.render(nanoTime = clockNs)
            }
            frames.add(GifFrame(image = skiaToRgbBufferedImage(scene.render(clockNs)), delayCentiseconds = 5))
            for (p in revealSteps) {
                wipeProgress = p
                pumpAndCapture(delayCs = 5)
            }
            wipeProgress = 0f
        }

        try {
            // Warm up fonts & initial animations
            repeat(13) {
                Thread.sleep(20)
                clockNs += 80_000_000L
                scene.render(nanoTime = clockNs)
            }

            // Scene 0: Phantom Crimson — My Finances
            pumpAndCapture(delayCs = 115)

            // Wipe 1: DiagonalSlashWipe -> Velvet Blue Spending
            val velvet = PersonaPalettePreset.VelvetBlue.toColors()
            recordWipe(
                style = PersonaWipeStyle.DiagonalSlashWipe,
                nextScene = 1,
                primary = velvet.accentPrimary,
                secondary = velvet.canvas,
            )
            pumpAndCapture(delayCs = 115, settleSteps = 4)

            // Wipe 2: StarBurstWipe -> Midnight Yellow P5R HUD
            val gold = PersonaPalettePreset.MidnightYellow.toColors()
            hudSelectedId = "persona"
            showImpact = false
            recordWipe(
                style = PersonaWipeStyle.StarBurstWipe,
                nextScene = 2,
                primary = gold.accentPrimary,
                secondary = gold.canvas,
            )

            // Stepped P5R cursor cadence on PERSONA (260ms stepped frames)
            repeat(3) {
                pumpAndCapture(delayCs = 26, settleSteps = 1, stepNs = 260_000_000L)
            }
            // Move selection to ATTACK
            hudSelectedId = "attack"
            repeat(2) {
                pumpAndCapture(delayCs = 26, settleSteps = 1, stepNs = 260_000_000L)
            }
            // Slam in 1 MORE! impact callout
            showImpact = true
            pumpAndCapture(delayCs = 115, settleSteps = 5, stepNs = 70_000_000L)

            // Wipe 3: PaperCutSlide -> loop seamlessly back to Phantom Crimson Finances
            val crimson = PersonaPalettePreset.PhantomCrimson.toColors()
            showImpact = false
            recordWipe(
                style = PersonaWipeStyle.PaperCutSlide,
                nextScene = 0,
                primary = crimson.accentPrimary,
                secondary = crimson.canvas,
            )
            pumpAndCapture(delayCs = 10, settleSteps = 2)

            writeAnimatedGif(targetFile, frames)
        } finally {
            scene.close()
        }
    }

    private fun skiaToRgbBufferedImage(image: Image): BufferedImage {
        val bytes = image.encodeToData(EncodedImageFormat.PNG)?.bytes
            ?: error("Failed to encode Skia frame")
        val argb = ImageIO.read(ByteArrayInputStream(bytes))
        val rgb = BufferedImage(argb.width, argb.height, BufferedImage.TYPE_INT_RGB)
        val graphics = rgb.createGraphics()
        graphics.drawImage(argb, 0, 0, null)
        graphics.dispose()
        return rgb
    }

    private fun writeAnimatedGif(file: File, frames: List<GifFrame>) {
        val writer = ImageIO.getImageWritersByFormatName("gif").next()
        val writeParam = writer.defaultWriteParam
        FileImageOutputStream(file).use { output ->
            writer.output = output
            writer.prepareWriteSequence(null)
            frames.forEachIndexed { index, frame ->
                val metadata = writer.getDefaultImageMetadata(
                    ImageTypeSpecifier.createFromBufferedImageType(BufferedImage.TYPE_INT_RGB),
                    writeParam,
                )
                val formatName = metadata.nativeMetadataFormatName
                val root = metadata.getAsTree(formatName) as IIOMetadataNode

                val gce = getOrCreateChild(root, "GraphicControlExtension")
                gce.setAttribute("disposalMethod", "none")
                gce.setAttribute("userInputFlag", "FALSE")
                gce.setAttribute("transparentColorFlag", "FALSE")
                gce.setAttribute("delayTime", frame.delayCentiseconds.toString())
                gce.setAttribute("transparentColorIndex", "0")

                if (index == 0) {
                    val appExtensions = getOrCreateChild(root, "ApplicationExtensions")
                    val appNode = IIOMetadataNode("ApplicationExtension")
                    appNode.setAttribute("applicationID", "NETSCAPE")
                    appNode.setAttribute("authenticationCode", "2.0")
                    appNode.userObject = byteArrayOf(0x1, 0x0, 0x0) // Infinite loop
                    appExtensions.appendChild(appNode)
                }

                metadata.setFromTree(formatName, root)
                writer.writeToSequence(IIOImage(frame.image, null, metadata), writeParam)
            }
            writer.endWriteSequence()
        }
        writer.dispose()
    }

    private fun getOrCreateChild(root: IIOMetadataNode, name: String): IIOMetadataNode {
        for (i in 0 until root.length) {
            val child = root.item(i)
            if (child.nodeName.equals(name, ignoreCase = true)) {
                return child as IIOMetadataNode
            }
        }
        val created = IIOMetadataNode(name)
        root.appendChild(created)
        return created
    }
}

@Composable
private fun HeroBannerComposition() {
    PersonaTheme(
        colors = PersonaPalettePreset.PhantomCrimson.toColors(),
        reducedMotion = true,
    ) {
        val colors = PersonaTheme.colors
        val typography = PersonaTheme.typography
        PersonaBackdrop(
            preset = PersonaBackdropPreset.StarSpiral,
            watermarkText = "SHOWTIME",
            watermarkAlpha = 0.14f,
            watermarkColor = colors.accentPrimary,
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .personaInkSplatter(
                        color = colors.surfacePaper.copy(alpha = 0.90f),
                        seed = 19,
                        count = 26,
                        zone = PersonaSplatterZone.Corners,
                    )
                    .padding(horizontal = 28.dp, vertical = 18.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // Left: Ransom Title + Subtitle Ribbon + Capability Tags
                    Column(
                        modifier = Modifier.weight(1.32f),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        PersonaRansomText(
                            text = "PERSONA UI",
                            style = PersonaRansomStyle.Headline,
                            textStyle = typography.displayRibbon.copy(fontSize = 36.sp),
                            seed = 5,
                            letterSpacing = 1.dp,
                        )

                        PersonaSurface(
                            shape = ParallelogramShape(skewX = 12.dp),
                            backgroundColor = colors.accentPrimary,
                            contentColor = colors.onAccentPrimary,
                            borderStyle = PersonaBorderStyle.Uniform(2.dp, colors.surfacePaper),
                            shadow = PersonaShadowSpec.Bold,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 5.dp),
                            modifier = Modifier.graphicsLayer { rotationZ = -1.6f },
                        ) {
                            PersonaText(
                                text = "COMPOSE MULTIPLATFORM • ZERO MATERIAL 3",
                                style = typography.label.copy(fontSize = 11.sp),
                                color = colors.onAccentPrimary,
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            PersonaStatusTag(
                                text = "ANDROID • JVM • iOS",
                                tone = PersonaStatusTone.Dark,
                            )
                            PersonaStatusTag(
                                text = "100% SKIPPABLE",
                                tone = PersonaStatusTone.AccentSecondary,
                            )
                            PersonaStatusTag(
                                text = "WCAG AA",
                                tone = PersonaStatusTone.Positive,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Right: 3 Live Palette Plates + Starburst Seal (zero overlap)
                    Row(
                        modifier = Modifier.weight(0.92f),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(7.dp),
                            horizontalAlignment = Alignment.End,
                        ) {
                            listOf(
                                Triple("PHANTOM CRIMSON", PersonaPalettePreset.PhantomCrimson, -2.0f),
                                Triple("VELVET BLUE", PersonaPalettePreset.VelvetBlue, 1.3f),
                                Triple("MIDNIGHT YELLOW", PersonaPalettePreset.MidnightYellow, -1.5f),
                            ).forEach { (label, preset, angle) ->
                                val presetColors = preset.toColors()
                                PersonaSurface(
                                    shape = ParallelogramShape(skewX = 9.dp),
                                    backgroundColor = presetColors.surfaceDark,
                                    contentColor = presetColors.onDark,
                                    borderStyle = PersonaBorderStyle.Uniform(2.dp, presetColors.surfacePaper),
                                    shadow = PersonaShadowSpec.Standard,
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp),
                                    modifier = Modifier.graphicsLayer { rotationZ = angle },
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        PersonaText(
                                            text = label,
                                            style = typography.label.copy(fontSize = 9.5.sp),
                                            color = presetColors.onDark,
                                        )
                                        PersonaPaletteSwatchStrip(
                                            paletteColors = presetColors,
                                            borderColor = presetColors.surfacePaper,
                                        )
                                    }
                                }
                            }
                        }

                        PersonaStarburstBadge(
                            topLabel = "PURE",
                            value = "KMP",
                            bottomLabel = "DEMO",
                            size = 76.dp,
                            modifier = Modifier.graphicsLayer { rotationZ = 7f },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AnimatedHudScene(
    selectedCommandId: String,
    showImpact: Boolean,
) {
    val palette = PersonaPalettePreset.MidnightYellow
    val actions = persistentListOf(
        PersonaCommandAction("persona", "PERSONA", "Cast skill (-8 SP)", "△", highlightIndex = 4),
        PersonaCommandAction("baton", "BATON PASS", "Rank up & Cut-In", "R2", highlightIndex = 7),
        PersonaCommandAction("item", "ITEM", "Restore +45 HP", "□", highlightIndex = 0),
        PersonaCommandAction("guard", "GUARD", "Recover +15 SP", "○", highlightIndex = 2),
        PersonaCommandAction("attack", "ATTACK", "Critical -> 1 MORE!", "✕", highlightIndex = 2),
    )
    val stats = persistentListOf(
        PersonaStatRowItem("Melee Atk", "316"),
        PersonaStatRowItem("Ranged Atk", "216×8"),
        PersonaStatRowItem("Defense", "338", accentValue = true),
    )

    PersonaTheme(
        colors = palette.toColors(),
        reducedMotion = false,
    ) {
        val colors = PersonaTheme.colors
        val spacing = PersonaTheme.spacing

        Box(modifier = Modifier.fillMaxSize()) {
            PersonaScaffold(
                backdropPreset = PersonaBackdropPreset.StarSpiral,
                backdropWatermark = "PHANTOM",
                topBar = { PersonaTopBar(title = "P5R Hub") },
            ) { innerPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .personaInkSplatter(
                            color = colors.surfacePaper.copy(alpha = 0.85f),
                            seed = 10,
                            count = 18,
                            zone = PersonaSplatterZone.Corners,
                        )
                        .padding(innerPadding)
                        .padding(horizontal = spacing.md, vertical = spacing.xs),
                    verticalArrangement = Arrangement.spacedBy(spacing.sm),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            PersonaModifierChip(code = "ATK", direction = PersonaModifierDirection.Up)
                            PersonaModifierChip(code = "DEF", direction = PersonaModifierDirection.Down)
                            PersonaModifierChip(code = "AGI", direction = PersonaModifierDirection.Up)
                        }
                        PersonaStampBadge(text = "LEADER", stampColor = colors.accentPrimary)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        PersonaSteppedStatCard(
                            title = "Ren",
                            levelTag = "LV 98",
                            subtitle = "NEXT 11417",
                            rows = stats,
                            modifier = Modifier.weight(1f),
                            footer = {
                                PersonaDualTelemetryStrip(
                                    primaryLabel = "HP",
                                    primaryCurrent = 418,
                                    primaryMax = 593,
                                    secondaryLabel = "SP",
                                    secondaryCurrent = 240,
                                    secondaryMax = 359,
                                    showMaximum = false,
                                )
                            },
                        )
                        PersonaStarburstBadge(
                            topLabel = "BATON",
                            value = "3",
                            bottomLabel = "MAX",
                            size = 86.dp,
                        )
                    }

                    PersonaCommandMenu(
                        actions = actions,
                        selectedId = selectedCommandId,
                        onSelect = {},
                        layout = PersonaCommandLayout.StaggeredFan,
                        secondarySlashColor = Color(0xFF00E5FF),
                    )

                    PersonaActionHintBar {
                        PersonaKeycapPrompt(keycap = "L1", label = "Reset", onClick = {})
                        PersonaKeycapPrompt(keycap = "R1", label = "Cut-In", onClick = {})
                        PersonaKeycapPrompt(keycap = "✕", label = "1 MORE!", onClick = {})
                    }
                }
            }

            if (showImpact) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    PersonaImpactCallout(
                        visible = true,
                        text = "1 MORE",
                        subtitle = "Critical Hit • Bonus Turn",
                        autoDismissMillis = 0L,
                        onDismiss = {},
                    )
                }
            }
        }
    }
}

@Composable
private fun CuratedControlsMediaComposition() {
    PersonaTheme(
        colors = PersonaPalettePreset.PhantomCrimson.toColors(),
        reducedMotion = true,
    ) {
        val spacing = PersonaTheme.spacing
        val searchState = rememberTextFieldState(initialText = "Persona")
        val segments = persistentListOf(
            PersonaSegmentOption("1m", "1M"),
            PersonaSegmentOption("3m", "3M"),
            PersonaSegmentOption("6m", "6M"),
            PersonaSegmentOption("1y", "1Y"),
        )
        val dropdownOptions = persistentListOf(
            PersonaDropdownOption("checking", "Checking Vault", subtitle = "Daily"),
            PersonaDropdownOption("brokerage", "Phantom Brokerage", subtitle = "Equities & ETFs"),
        )

        PersonaScaffold(
            backdropPreset = PersonaBackdropPreset.NoirShards,
            backdropWatermark = "CONTROLS",
            topBar = { PersonaTopBar(title = "Controls") },
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = spacing.lg, vertical = spacing.xs),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                PersonaSegmentedControl(
                    options = segments,
                    selectedId = "3m",
                    onSelect = {},
                )

                PersonaSearchBar(
                    state = searchState,
                    placeholder = "Search components...",
                    style = PersonaSearchBarStyle.Paper,
                )

                PersonaDropdownField(
                    label = "Account",
                    options = dropdownOptions,
                    selectedId = "brokerage",
                    onSelect = {},
                )

                PersonaSectionRibbon(title = "Actions & FABs")

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PersonaButton(
                        text = "Primary",
                        onClick = {},
                        variant = PersonaButtonVariant.Primary,
                        showTrailingChevron = true,
                        modifier = Modifier.weight(1f),
                    )
                    PersonaButton(
                        text = "Outline",
                        onClick = {},
                        variant = PersonaButtonVariant.OutlineDark,
                        modifier = Modifier.weight(1f),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PersonaFab(
                        onClick = {},
                        contentDescription = "Add",
                        style = PersonaFabStyle.Primary,
                        size = PersonaFabSize.Standard,
                    ) {
                        PersonaIcon(GalleryIcons.EditPencil, contentDescription = null)
                    }
                    PersonaFab(
                        onClick = {},
                        contentDescription = "Star",
                        style = PersonaFabStyle.Secondary,
                        shape = PersonaFabShape.Starburst,
                        size = PersonaFabSize.Standard,
                    ) {
                        PersonaIcon(GalleryIcons.SparkStar, contentDescription = null)
                    }
                    PersonaExtendedFab(
                        text = "Add Widget",
                        onClick = {},
                        expanded = true,
                        style = PersonaFabStyle.Paper,
                        icon = { PersonaIcon(GalleryIcons.CatalogGrid, contentDescription = null) },
                    )
                }

                PersonaSectionRibbon(
                    title = "Sliders & Switches",
                    style = PersonaSectionRibbonStyle.PaperOnDark,
                )

                PersonaSlider(
                    value = 0.72f,
                    onValueChange = {},
                    showValueTooltip = true,
                    valueLabel = { "72%" },
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PersonaText(
                        text = "Kinetic Slash Motion",
                        style = PersonaTheme.typography.title,
                        color = PersonaTheme.colors.onDark,
                    )
                    PersonaSwitch(checked = true, onCheckedChange = {})
                }
            }
        }
    }
}

@Composable
private fun CuratedChartsAndTableComposition() {
    PersonaTheme(
        colors = PersonaPalettePreset.PhantomCrimson.toColors(),
        reducedMotion = true,
    ) {
        val colors = PersonaTheme.colors
        val spacing = PersonaTheme.spacing
        val barEntries = persistentListOf(
            PersonaBarEntry("2023", "2023", persistentListOf(10f, 18.5f), "$10k -> $18.5k"),
            PersonaBarEntry("2024", "2024", persistentListOf(11f, 14.2f), "$11k -> $14.2k"),
            PersonaBarEntry("2025", "2025", persistentListOf(10.2f, 9.6f), "$10.2k -> $9.6k"),
            PersonaBarEntry("2026", "2026", persistentListOf(6.5f, 8.4f), "$6.5k -> $8.4k"),
        )
        val barSeries = persistentListOf(
            PersonaBarSeries("invested", "Invested", colors.chartSeries[2]),
            PersonaBarSeries("value", "Value", colors.accentPrimary),
        )
        val columns = persistentListOf(
            PersonaTableColumn("asset", "Asset", weight = 1.25f, alignment = PersonaTableAlignment.Start),
            PersonaTableColumn("value", "Value", weight = 0.85f, alignment = PersonaTableAlignment.End, numeric = true),
            PersonaTableColumn("delta", "P&L", weight = 0.85f, alignment = PersonaTableAlignment.End, numeric = true),
        )
        val rows = persistentListOf(
            PersonaTableRow(
                "2023",
                persistentListOf(
                    PersonaTableCell("Batch 2023", bold = true),
                    PersonaTableCell("$18.5k", numericSortValue = 18_500.0, bold = true),
                    PersonaTableCell("+85.0%", numericSortValue = 85.0, tone = PersonaTableCellTone.Positive, bold = true),
                ),
            ),
            PersonaTableRow(
                "2024",
                persistentListOf(
                    PersonaTableCell("Batch 2024", bold = true),
                    PersonaTableCell("$14.2k", numericSortValue = 14_200.0, bold = true),
                    PersonaTableCell("+29.1%", numericSortValue = 29.1, tone = PersonaTableCellTone.Positive, bold = true),
                ),
            ),
            PersonaTableRow(
                "2025",
                persistentListOf(
                    PersonaTableCell("Batch 2025", bold = true),
                    PersonaTableCell("$9.6k", numericSortValue = 9_600.0, bold = true),
                    PersonaTableCell("-5.4%", numericSortValue = -5.4, tone = PersonaTableCellTone.Danger, bold = true),
                ),
            ),
        )

        PersonaScaffold(
            backdropPreset = PersonaBackdropPreset.NoirShards,
            backdropWatermark = "DATA",
            topBar = { PersonaTopBar(title = "Data Viz") },
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = spacing.md, vertical = spacing.xs),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                PersonaSectionRibbon(
                    title = "Grouped Bar Chart",
                    style = PersonaSectionRibbonStyle.PaperOnDark,
                )

                PersonaCard(
                    modifier = Modifier.fillMaxWidth(),
                    tone = PersonaCardTone.Dark,
                    cutoutSpec = PersonaCutouts.FallingSubtle,
                    shadow = PersonaShadowSpec.Standard,
                    contentPadding = PaddingValues(12.dp),
                ) {
                    PersonaBarChart(
                        entries = barEntries,
                        series = barSeries,
                        orientation = PersonaBarOrientation.Vertical,
                        selectedIndex = 0,
                        onSelectEntry = {},
                        yAxisLabelFormatter = { "$${it.roundToInt()}k" },
                        animate = false,
                    )
                }

                PersonaSectionRibbon(
                    title = "Sortable Data Table",
                    style = PersonaSectionRibbonStyle.PaperOnDark,
                )

                PersonaDataTable(
                    columns = columns,
                    rows = rows,
                    sortState = PersonaTableSortState("value", PersonaSortDirection.Descending),
                    onSortColumn = {},
                    selectedRowId = "2024",
                    onRowClick = {},
                    style = PersonaTableStyle.PaperLedger,
                )
            }
        }
    }
}

@Composable
private fun CuratedCalendarAndNavComposition() {
    PersonaTheme(
        colors = PersonaPalettePreset.VelvetBlue.toColors(),
        reducedMotion = true,
    ) {
        val spacing = PersonaTheme.spacing
        val tabs = persistentListOf(
            PersonaTabItem("overview", "Overview"),
            PersonaTabItem("alerts", "Alerts", badgeText = "4"),
            PersonaTabItem("archive", "Archive"),
        )
        val steps = persistentListOf(
            PersonaStepItem("Plan"),
            PersonaStepItem("Target"),
            PersonaStepItem("Heist"),
            PersonaStepItem("Escape"),
        )

        PersonaScaffold(
            backdropPreset = PersonaBackdropPreset.SlashDiagonal,
            backdropWatermark = "SCHEDULE",
            topBar = { PersonaTopBar(title = "Calendar & Nav") },
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = spacing.md, vertical = spacing.xs),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                PersonaTabRow(
                    tabs = tabs,
                    selectedId = "alerts",
                    onSelect = {},
                    style = PersonaTabRowStyle.DarkStrip,
                )

                PersonaStepIndicator(
                    steps = steps,
                    currentStep = 2,
                )

                PersonaSectionRibbon(
                    title = "Pure-KMP Calendar Picker",
                    style = PersonaSectionRibbonStyle.PaperOnDark,
                )

                PersonaCalendarDatePicker(
                    displayedMonth = PersonaCalendarMonth(2026, 12),
                    onMonthChange = {},
                    selectedDate = PersonaCalendarDate(2026, 12, 10),
                    rangeEnd = PersonaCalendarDate(2026, 12, 18),
                    today = PersonaCalendarDate(2026, 12, 24),
                    highlightedDates = persistentSetOf(
                        PersonaCalendarDate(2026, 12, 5),
                        PersonaCalendarDate(2026, 12, 18),
                        PersonaCalendarDate(2026, 12, 24),
                    ),
                    style = PersonaCalendarStyle.DarkCanvas,
                    onSelectDate = {},
                )
            }
        }
    }
}

@Composable
private fun CuratedAppPatternsComposition() {
    PersonaTheme(
        colors = PersonaPalettePreset.PhantomCrimson.toColors(),
        reducedMotion = true,
    ) {
        val colors = PersonaTheme.colors
        val spacing = PersonaTheme.spacing

        PersonaScaffold(
            backdropPreset = PersonaBackdropPreset.SlashDiagonal,
            backdropWatermark = "PATTERNS",
            topBar = { PersonaTopBar(title = "App Patterns") },
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = spacing.md, vertical = spacing.xs),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                PersonaInlineBanner(
                    message = "Cached quotes shown — sync delayed.",
                    tone = PersonaInlineBannerTone.Warning,
                    actionLabel = "Retry",
                    onActionClick = {},
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PersonaStarburstSticker(text = "NEW")
                    PersonaNumberStepper(
                        value = 12,
                        onValueChange = {},
                        style = PersonaNumberStepperStyle.AccentHighlight,
                    )
                }

                PersonaSelectableOptionCard(
                    title = "Phantom Crimson",
                    isSelected = true,
                    onClick = {},
                    trailingContent = {
                        PersonaPaletteSwatchStrip(
                            paletteColors = PersonaPalettePreset.PhantomCrimson.toColors(),
                            borderColor = colors.borderOnLight,
                        )
                    },
                )

                PersonaPinField(
                    title = "Enter 4-Digit Passcode",
                    value = "12",
                    isVisible = false,
                    isActive = true,
                    isError = false,
                    onToggleVisibility = {},
                )

                PersonaNumericKeypad(
                    onKeyClick = {},
                    onBackspaceClick = {},
                    onClearClick = {},
                )
            }
        }
    }
}

@Composable
private fun CuratedOverlaysComposition() {
    PersonaTheme(
        colors = PersonaPalettePreset.MidnightYellow.toColors(),
        reducedMotion = true,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            PersonaBackdrop(
                preset = PersonaBackdropPreset.CrimsonBurst,
                modifier = Modifier.fillMaxSize(),
            ) {}
            PersonaDialog(
                title = "Reset Monthly Cap?",
                onDismissRequest = {},
                dismissButton = {
                    PersonaButton(
                        text = "Cancel",
                        onClick = {},
                        variant = PersonaButtonVariant.OutlineDark,
                    )
                },
                confirmButton = {
                    PersonaButton(
                        text = "Confirm",
                        onClick = {},
                        variant = PersonaButtonVariant.Primary,
                    )
                },
            ) {
                PersonaText(
                    text = "All category caps will snap back to your $3,000 baseline.",
                    style = PersonaTheme.typography.body,
                )
            }
        }
    }
}
