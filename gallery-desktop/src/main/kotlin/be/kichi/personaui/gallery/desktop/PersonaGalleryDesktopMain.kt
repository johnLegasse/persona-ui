package be.kichi.personaui.gallery.desktop

import androidx.compose.ui.Alignment
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import be.kichi.personaui.gallery.PersonaGalleryApp
import be.kichi.personaui.gallery.rememberPersonaGalleryAppState

/**
 * Standalone Compose Desktop launcher for exploring [PersonaGalleryApp] on macOS, Linux, or Windows.
 *
 * Launch with `./gradlew :gallery-desktop:run`. Resize the window below/above `720.dp` width to
 * test live adaptive transitions between `PersonaBottomBar` and `PersonaNavigationRail`, and press
 * `Escape` to unwind sub-screens.
 */
public fun main() {
    application {
        val appState = rememberPersonaGalleryAppState()
        val windowState = rememberWindowState(
            size = DpSize(width = 1040.dp, height = 760.dp),
            position = WindowPosition.Aligned(Alignment.Center),
        )

        Window(
            onCloseRequest = ::exitApplication,
            state = windowState,
            title = "Persona UI — Interactive Gallery",
            onPreviewKeyEvent = { event ->
                if (event.type == KeyEventType.KeyDown && event.key == Key.Escape && appState.canNavigateBack) {
                    appState.navigateBack()
                } else {
                    false
                }
            },
        ) {
            PersonaGalleryApp(state = appState)
        }
    }
}
