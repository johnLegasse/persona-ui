package be.kichi.personaui.core.preview

import androidx.compose.ui.tooling.preview.Preview

private const val PreviewVoidBackground: Long = 0xFF0A0A0A

/**
 * Standard compact-phone Compose preview on the Persona void canvas.
 */
@Preview(
    name = "Phone (360dp)",
    widthDp = 360,
    heightDp = 780,
    showBackground = true,
    backgroundColor = PreviewVoidBackground,
)
public annotation class PersonaPreview

/**
 * Multi-form-factor & accessibility Compose preview suite verifying responsive fixed-drop
 * geometry and font-scaling resilience across phone, tablet/desktop, and 1.5x text scale.
 */
@Preview(
    name = "Phone (360dp)",
    widthDp = 360,
    heightDp = 780,
    showBackground = true,
    backgroundColor = PreviewVoidBackground,
)
@Preview(
    name = "Phone Font 1.5x",
    widthDp = 360,
    heightDp = 780,
    fontScale = 1.5f,
    showBackground = true,
    backgroundColor = PreviewVoidBackground,
)
@Preview(
    name = "Tablet / Desktop (900dp)",
    widthDp = 900,
    heightDp = 640,
    showBackground = true,
    backgroundColor = PreviewVoidBackground,
)
public annotation class PersonaDevicePreviews
