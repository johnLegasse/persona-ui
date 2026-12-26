import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import org.gradle.api.publish.maven.MavenPublication

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kmp.library)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.kotlin.compose.compiler)
    `maven-publish`
}

kotlin {
    applyDefaultHierarchyTemplate()

    targets.withType<KotlinMultiplatformAndroidLibraryTarget>().configureEach {
        namespace = "be.kichi.personaui.core"
    }

    sourceSets {
        val nonAndroidMain = create("nonAndroidMain") {
            dependsOn(commonMain.get())
        }
        val desktopAndIosMain = create("desktopAndIosMain") {
            dependsOn(nonAndroidMain)
        }
        desktopMain.get().dependsOn(desktopAndIosMain)
        iosMain.get().dependsOn(desktopAndIosMain)
        wasmJsMain.get().dependsOn(nonAndroidMain)

        commonMain.dependencies {
            api(libs.kotlinx.collections)
            implementation(libs.compose.multiplatform.components.resources)
        }
    }
}

compose.resources {
    publicResClass = false
    packageOfResClass = "be.kichi.personaui.core.resources"
    generateResClass = always
}

publishing {
    publications.withType<MavenPublication>().configureEach {
        pom {
            name.set("Persona UI Core")
            description.set(
                "Foundation-first Compose Multiplatform design tokens, slanted shapes, surfaces, and textures in the Persona style",
            )
        }
    }
}
