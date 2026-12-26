package be.kichi.personaui.gallery.web

import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import be.kichi.personaui.gallery.PersonaGalleryApp
import be.kichi.personaui.gallery.rememberPersonaGalleryAppState
import kotlinx.browser.document
import kotlinx.browser.window
import org.w3c.dom.events.Event
import org.w3c.dom.events.KeyboardEvent

/**
 * Browser WebAssembly (WasmJs) entry point hosting the interactive [PersonaGalleryApp].
 *
 * Build production static assets for GitHub Pages with:
 * `./gradlew :gallery-web:wasmJsBrowserDistribution`
 */
@OptIn(ExperimentalComposeUiApi::class)
public fun main() {
    val rootElement = document.getElementById("persona-root") ?: document.body ?: return

    ComposeViewport(viewportContainer = rootElement) {
        val appState = rememberPersonaGalleryAppState()

        LaunchedEffect(Unit) {
            document.getElementById("persona-loader")?.remove()
        }

        DisposableEffect(appState) {
            val onKeyDown: (Event) -> Unit = { event ->
                val keyEvent = event as? KeyboardEvent
                if (keyEvent?.key == "Escape" && appState.canNavigateBack) {
                    appState.navigateBack()
                    keyEvent.preventDefault()
                }
            }
            window.addEventListener("keydown", onKeyDown)
            onDispose {
                window.removeEventListener("keydown", onKeyDown)
            }
        }

        PersonaGalleryApp(state = appState)
    }
}
