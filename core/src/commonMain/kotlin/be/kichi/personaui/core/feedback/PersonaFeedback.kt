package be.kichi.personaui.core.feedback

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.Stable
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Semantic tactile and audio rhythm events emitted by Persona UI interactions and transitions
 * (reflecting Masayoshi Sudo & Kenichi Tsuchiya's tightly synced motion + feedback philosophy).
 */
@Immutable
public enum class PersonaFeedbackEvent {
    /** Crisp navigation tick when cycling commands, tabs, or picker options. */
    Select,

    /** Punchy confirmation click when committing an action or primary CTA. */
    Confirm,

    /** Subtle back/dismiss cue when closing overlays or stepping backward. */
    Cancel,

    /** Sharp slash cue synced with screen/tab wipe transitions. */
    TabSlash,

    /** Heavy celebratory thud synced with `PersonaImpactCallout` or `PersonaCutInBanner`. */
    Impact,
}

/**
 * Pluggable tactile and audio feedback sink consumed via [LocalPersonaFeedback].
 */
@Stable
public fun interface PersonaFeedbackController {
    /** Triggers platform haptics and/or custom sound feedback for [event]. */
    public fun trigger(event: PersonaFeedbackEvent)
}

/** Silent default [PersonaFeedbackController] used when no platform controller is provided. */
public val NoOpPersonaFeedbackController: PersonaFeedbackController = PersonaFeedbackController {}

/** Active [PersonaFeedbackController] provided by [be.kichi.personaui.core.theme.PersonaTheme]. */
public val LocalPersonaFeedback: ProvidableCompositionLocal<PersonaFeedbackController> =
    staticCompositionLocalOf { NoOpPersonaFeedbackController }

/**
 * Remembers the platform-appropriate [PersonaFeedbackController] (native Android view haptics on
 * Android, KMP `LocalHapticFeedback` on iOS/Desktop), optionally chaining [onSoundEvent] for
 * custom SFX playback.
 */
@Composable
public expect fun rememberPlatformPersonaFeedbackController(
    onSoundEvent: ((PersonaFeedbackEvent) -> Unit)? = null,
): PersonaFeedbackController
