package be.kichi.personaui.components.chrome

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import be.kichi.personaui.core.theme.PersonaTheme
import be.kichi.personaui.core.theme.ProvidePersonaContentColor

/**
 * Persona navigation top bar featuring a centered [PersonaTitleRibbon] flanked by optional
 * leading navigation and trailing action slots (Ref Screens 2 & 3).
 */
@Composable
public fun PersonaTopBar(
    title: String,
    modifier: Modifier = Modifier,
    windowInsets: WindowInsets = WindowInsets.statusBars,
    rotationDegrees: Float = -2.5f,
    navigationIcon: (@Composable () -> Unit)? = null,
    actions: (@Composable RowScope.() -> Unit)? = null,
) {
    val spacing = PersonaTheme.spacing

    ProvidePersonaContentColor(PersonaTheme.colors.onDark) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .windowInsetsPadding(windowInsets)
                .defaultMinSize(minHeight = 64.dp)
                .padding(horizontal = spacing.md, vertical = spacing.sm),
        ) {
            if (navigationIcon != null) {
                Box(
                    modifier = Modifier.align(Alignment.CenterStart),
                    contentAlignment = Alignment.Center,
                ) {
                    navigationIcon()
                }
            }

            PersonaTitleRibbon(
                title = title,
                rotationDegrees = rotationDegrees,
                modifier = Modifier.align(Alignment.Center),
            )

            if (actions != null) {
                Row(
                    modifier = Modifier.align(Alignment.CenterEnd),
                    verticalAlignment = Alignment.CenterVertically,
                    content = actions,
                )
            }
        }
    }
}
