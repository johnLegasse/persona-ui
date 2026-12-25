package be.kichi.personaui.components.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable

/**
 * Navigation destination descriptor shared by [PersonaBottomBar] and [PersonaNavigationRail].
 */
@Immutable
public data class PersonaNavItem(
    public val id: String,
    public val label: String,
    public val contentDescription: String? = null,
    public val icon: @Composable () -> Unit,
)
