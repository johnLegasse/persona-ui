package be.kichi.personaui.gallery.android

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.imePadding
import androidx.compose.ui.Modifier
import be.kichi.personaui.gallery.PersonaGalleryApp
import be.kichi.personaui.gallery.rememberPersonaGalleryAppState

/**
 * Standalone Android launcher hosting the interactive [PersonaGalleryApp].
 */
class PersonaGalleryActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )

        setContent {
            val appState = rememberPersonaGalleryAppState()

            BackHandler(enabled = appState.canNavigateBack) {
                appState.navigateBack()
            }

            PersonaGalleryApp(
                state = appState,
                modifier = Modifier.imePadding(),
            )
        }
    }
}
