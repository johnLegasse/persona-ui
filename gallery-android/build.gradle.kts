plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose.compiler)
}

val rawCompileSdk = libs.versions.compileSdk.get().trim().split(".")
val targetMajorSdk = rawCompileSdk[0].toInt()
val targetMinorSdk = rawCompileSdk.getOrNull(1)?.toInt()
val javaTarget = JavaVersion.toVersion(libs.versions.javaVersion.get())

android {
    namespace = "be.kichi.personaui.gallery.android"

    compileSdk {
        version = release(targetMajorSdk) {
            minorApiLevel = targetMinorSdk
        }
    }

    defaultConfig {
        applicationId = "com.example.personaui.gallery"
        minSdk = libs.versions.minSdk.get().toInt()
        targetSdk = libs.versions.targetSdk.get().toInt()
        versionCode = 1
        versionName = providers.gradleProperty("VERSION_NAME").orElse("0.1.0").get()
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = javaTarget
        targetCompatibility = javaTarget
    }

    buildFeatures {
        compose = true
    }
}

kotlin {
    jvmToolchain(libs.versions.javaVersion.get().toInt())
}

dependencies {
    implementation(projects.gallery)

    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.ui)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
