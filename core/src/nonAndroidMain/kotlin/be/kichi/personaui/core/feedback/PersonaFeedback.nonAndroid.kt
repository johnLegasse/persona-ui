package be.kichi.personaui.core.feedback

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback

@Composable
public actual fun rememberPlatformPersonaFeedbackController(
    onSoundEvent: ((PersonaFeedbackEvent) -> Unit)?,
): PersonaFeedbackController {
    val haptics = LocalHapticFeedback.current
    val soundCallback = rememberUpdatedState(onSoundEvent)

    return remember(haptics) {
        PersonaFeedbackController { event ->
            val type = when (event) {
                PersonaFeedbackEvent.Select,
                PersonaFeedbackEvent.TabSlash,
                PersonaFeedbackEvent.Cancel,
                -> HapticFeedbackType.TextHandleMove

                PersonaFeedbackEvent.Confirm,
                PersonaFeedbackEvent.Impact,
                -> HapticFeedbackType.LongPress
            }
            haptics.performHapticFeedback(type)
            soundCallback.value?.invoke(event)
        }
    }
}
