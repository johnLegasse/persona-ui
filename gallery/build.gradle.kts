import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import org.gradle.api.tasks.testing.Test

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kmp.library)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.kotlin.compose.compiler)
}

kotlin {
    targets.withType<KotlinMultiplatformAndroidLibraryTarget>().configureEach {
        namespace = "be.kichi.personaui.gallery"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.core)
            implementation(projects.components)
            implementation(projects.charts)
        }
    }
}

tasks.withType<Test>().configureEach {
    systemProperty(
        "persona.recordGoldens",
        providers.systemProperty("persona.recordGoldens").orElse("false").get(),
    )
    systemProperty(
        "persona.generateMedia",
        providers.systemProperty("persona.generateMedia").orElse("false").get(),
    )
    systemProperty(
        "persona.goldenDir",
        projectDir.resolve("src/desktopTest/resources/goldens").absolutePath,
    )
    systemProperty(
        "persona.mediaDir",
        rootProject.projectDir.resolve("docs/media").absolutePath,
    )
    systemProperty(
        "persona.diffDir",
        layout.buildDirectory.dir("reports/persona-visual-diffs").get().asFile.absolutePath,
    )
}
