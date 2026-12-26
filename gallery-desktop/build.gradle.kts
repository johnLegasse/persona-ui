plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.kotlin.compose.compiler)
}

kotlin {
    jvmToolchain(libs.versions.javaVersion.get().toInt())
}

dependencies {
    implementation(projects.gallery)
    implementation(libs.compose.multiplatform.runtime)
    implementation(libs.compose.multiplatform.foundation)
    implementation(libs.compose.multiplatform.ui)
    implementation(libs.kotlinx.coroutines.swing)
}

compose.desktop {
    application {
        mainClass = "be.kichi.personaui.gallery.desktop.PersonaGalleryDesktopMainKt"
        jvmArgs += listOf(
            "-Dskiko.rendering.macos.metalSynchronousLiveResize=true",
            "-Dskiko.rendering.windows.direct3DSynchronousLiveResize=true",
            "-Dapple.awt.application.appearance=NSAppearanceNameDarkAqua",
        )
    }
}
