package be.kichi.personaui.core.feedback

import android.os.Build
import android.view.HapticFeedbackConstants
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalView

@Composable
public actual fun rememberPlatformPersonaFeedbackController(
    onSoundEvent: ((PersonaFeedbackEvent) -> Unit)?,
): PersonaFeedbackController {
    val view = LocalView.current
    val soundCallback = rememberUpdatedState(onSoundEvent)

    return remember(view) {
        PersonaFeedbackController { event ->
            val constant = when (event) {
                PersonaFeedbackEvent.Select -> HapticFeedbackConstants.CLOCK_TICK

                PersonaFeedbackEvent.TabSlash -> HapticFeedbackConstants.KEYBOARD_TAP

                PersonaFeedbackEvent.Confirm -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    HapticFeedbackConstants.CONFIRM
                } else {
                    HapticFeedbackConstants.CONTEXT_CLICK
                }

                PersonaFeedbackEvent.Cancel -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    HapticFeedbackConstants.REJECT
                } else {
                    HapticFeedbackConstants.CLOCK_TICK
                }

                PersonaFeedbackEvent.Impact -> HapticFeedbackConstants.LONG_PRESS
            }
            view.performHapticFeedback(constant)
            soundCallback.value?.invoke(event)
        }
    }
}
