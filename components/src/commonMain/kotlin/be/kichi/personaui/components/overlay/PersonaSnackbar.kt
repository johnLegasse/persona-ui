package be.kichi.personaui.components.overlay

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import be.kichi.personaui.components.control.PersonaButton
import be.kichi.personaui.components.control.PersonaButtonVariant
import be.kichi.personaui.core.primitive.PersonaText
import be.kichi.personaui.core.shape.PersonaCutouts
import be.kichi.personaui.core.shape.SlantedCutoutShape
import be.kichi.personaui.core.surface.PersonaSurface
import be.kichi.personaui.core.theme.PersonaBorderStyle
import be.kichi.personaui.core.theme.PersonaShadowSpec
import be.kichi.personaui.core.theme.PersonaTheme
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.delay
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.coroutines.resume
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

/** Semantic accent stripe tone for [PersonaSnackbar]. */
@Immutable
public enum class PersonaSnackbarTone {
    Info,
    Positive,
    Danger,
}

/** Auto-dismiss durations for [PersonaSnackbarHostState.showSnackbar]. */
@Immutable
public enum class PersonaSnackbarDuration(public val duration: Duration?) {
    Short(2800.milliseconds),
    Long(4800.milliseconds),
    Indefinite(null),
}

/** Outcome returned by [PersonaSnackbarHostState.showSnackbar]. */
@Immutable
public enum class PersonaSnackbarResult {
    Dismissed,
    ActionPerformed,
}

/**
 * Active snackbar payload managed by [PersonaSnackbarHostState].
 */
@Stable
public interface PersonaSnackbarData {
    public val message: String
    public val actionLabel: String?
    public val tone: PersonaSnackbarTone
    public val duration: PersonaSnackbarDuration
    public fun performAction()
    public fun dismiss()
}

/**
 * Pure-Kotlin coroutine-queued host state for [PersonaSnackbarHost] (zero Material 3 dependency).
 */
@Stable
public class PersonaSnackbarHostState {
    private val mutex = Mutex()

    public var currentSnackbarData: PersonaSnackbarData? by mutableStateOf(null)
        private set

    /**
     * Enqueues and displays a snackbar one at a time, suspending until the user performs the
     * action, dismisses it, or [duration] elapses.
     */
    public suspend fun showSnackbar(
        message: String,
        actionLabel: String? = null,
        tone: PersonaSnackbarTone = PersonaSnackbarTone.Info,
        duration: PersonaSnackbarDuration = PersonaSnackbarDuration.Short,
    ): PersonaSnackbarResult = mutex.withLock {
        try {
            suspendCancellableCoroutine { continuation ->
                currentSnackbarData = SnackbarDataImpl(
                    message = message,
                    actionLabel = actionLabel,
                    tone = tone,
                    duration = duration,
                    continuation = continuation,
                )
            }
        } finally {
            currentSnackbarData = null
        }
    }

    private class SnackbarDataImpl(
        override val message: String,
        override val actionLabel: String?,
        override val tone: PersonaSnackbarTone,
        override val duration: PersonaSnackbarDuration,
        private val continuation: CancellableContinuation<PersonaSnackbarResult>,
    ) : PersonaSnackbarData {
        override fun performAction() {
            if (continuation.isActive) {
                continuation.resume(PersonaSnackbarResult.ActionPerformed)
            }
        }

        override fun dismiss() {
            if (continuation.isActive) {
                continuation.resume(PersonaSnackbarResult.Dismissed)
            }
        }
    }
}

/**
 * Remembers a [PersonaSnackbarHostState].
 */
@Composable
public fun rememberPersonaSnackbarHostState(): PersonaSnackbarHostState =
    remember { PersonaSnackbarHostState() }

/**
 * Host composable plugging cleanly into `PersonaScaffold(snackbarHost = { ... })`.
 */
@Composable
public fun PersonaSnackbarHost(
    hostState: PersonaSnackbarHostState,
    modifier: Modifier = Modifier,
) {
    val current = hostState.currentSnackbarData
    val reducedMotion = PersonaTheme.reducedMotion
    val timeout = current?.duration?.duration

    if (current != null && timeout != null) {
        LaunchedEffect(current) {
            delay(timeout)
            current.dismiss()
        }
    }

    AnimatedContent(
        targetState = current,
        modifier = modifier.padding(horizontal = PersonaTheme.spacing.md),
        transitionSpec = {
            if (reducedMotion) {
                fadeIn() togetherWith fadeOut()
            } else {
                (slideInVertically { it / 2 } + fadeIn()) togetherWith
                    (slideOutVertically { it / 2 } + fadeOut())
            }
        },
        label = "PersonaSnackbarHostTransition",
    ) { data ->
        if (data != null) {
            PersonaSnackbar(
                message = data.message,
                tone = data.tone,
                actionLabel = data.actionLabel,
                onActionClick = data::performAction,
            )
        }
    }
}

/**
 * Angled comic ticker notification banner with semantic status stripe and optional skewed action.
 */
@Composable
public fun PersonaSnackbar(
    message: String,
    modifier: Modifier = Modifier,
    tone: PersonaSnackbarTone = PersonaSnackbarTone.Info,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
) {
    val colors = PersonaTheme.colors
    val stripeColor = when (tone) {
        PersonaSnackbarTone.Info -> colors.accentPrimary
        PersonaSnackbarTone.Positive -> colors.positive
        PersonaSnackbarTone.Danger -> colors.danger
    }

    PersonaSurface(
        modifier = modifier
            .fillMaxWidth()
            .semantics { liveRegion = LiveRegionMode.Polite },
        shape = SlantedCutoutShape(PersonaCutouts.SectionRibbon),
        backgroundColor = colors.surfaceDark,
        contentColor = colors.onDark,
        borderStyle = PersonaBorderStyle.Uniform(
            width = PersonaTheme.borders.standard,
            color = colors.borderOnDark,
        ),
        shadow = PersonaShadowSpec.Standard,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .height(28.dp)
                    .background(stripeColor),
            )
            Spacer(modifier = Modifier.width(12.dp))

            PersonaText(
                text = message,
                style = PersonaTheme.typography.body,
                color = colors.onDark,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )

            if (actionLabel != null && onActionClick != null) {
                Spacer(modifier = Modifier.width(10.dp))
                PersonaButton(
                    text = actionLabel,
                    onClick = onActionClick,
                    variant = when (tone) {
                        PersonaSnackbarTone.Danger -> PersonaButtonVariant.Danger
                        PersonaSnackbarTone.Positive -> PersonaButtonVariant.Secondary
                        PersonaSnackbarTone.Info -> PersonaButtonVariant.Primary
                    },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.defaultMinSize(minWidth = 64.dp, minHeight = 40.dp),
                )
            }
        }
    }
}
