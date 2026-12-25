package be.kichi.personaui.components.chrome

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import be.kichi.personaui.core.shape.PopOutClipShape
import be.kichi.personaui.core.theme.PersonaTheme

/**
 * Asymmetric top hero banner pairing a start-aligned [PersonaTitleRibbon] with an optional
 * end-aligned [heroArt] illustration slot clipped via [PopOutClipShape] so portraits or emblems
 * can break boldly above the slanted frame while staying cleanly trimmed at the bottom edge
 * (Ref Screens 1 & 4).
 */
@Composable
public fun PersonaHeroHeader(
    title: String,
    modifier: Modifier = Modifier,
    windowInsets: WindowInsets = WindowInsets.statusBars,
    titleRotationDegrees: Float = -4.5f,
    minHeight: Dp = 132.dp,
    bottomClipSlopeEnd: Dp = 10.dp,
    heroArt: (@Composable BoxScope.() -> Unit)? = null,
) {
    val spacing = PersonaTheme.spacing

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(windowInsets)
            .heightIn(min = minHeight)
            .padding(horizontal = spacing.md, vertical = spacing.xs),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomStart),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PersonaTitleRibbon(
                title = title,
                rotationDegrees = titleRotationDegrees,
                modifier = Modifier
                    .padding(top = spacing.md, bottom = spacing.sm),
            )

            Spacer(modifier = Modifier.width(spacing.sm))

            if (heroArt != null) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = minHeight)
                        .clip(
                            PopOutClipShape(
                                bottomStartOffsetY = 0.dp,
                                bottomEndOffsetY = bottomClipSlopeEnd,
                                overflowTop = 48.dp,
                                overflowHorizontal = 24.dp,
                            ),
                        ),
                    contentAlignment = Alignment.BottomEnd,
                    content = heroArt,
                )
            }
        }
    }
}
