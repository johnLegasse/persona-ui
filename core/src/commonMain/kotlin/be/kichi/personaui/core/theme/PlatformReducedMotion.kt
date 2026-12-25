package be.kichi.personaui.core.theme

import androidx.compose.runtime.Composable

/**
 * Queries the platform's reduced-motion / animator-scale preference when available.
 */
@Composable
public expect fun rememberSystemReducedMotion(): Boolean
