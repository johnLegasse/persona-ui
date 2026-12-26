import com.android.build.api.dsl.KotlinMultiplatformAndroidHostTestCompilation
import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import dev.detekt.gradle.Detekt
import org.gradle.api.publish.PublishingExtension
import org.gradle.api.publish.maven.MavenPublication
import org.gradle.api.tasks.testing.Test
import org.jetbrains.kotlin.compose.compiler.gradle.ComposeCompilerGradlePluginExtension
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.kmp.library) apply false
    alias(libs.plugins.compose.multiplatform) apply false
    alias(libs.plugins.kotlin.compose.compiler) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.multiplatform) apply false
    alias(libs.plugins.detekt)
}

val personaGroup = providers.gradleProperty("GROUP").orElse("be.kichi").get()
val personaVersion = providers.gradleProperty("VERSION_NAME").orElse("0.1.0").get()
val personaGitHubRepo = providers.environmentVariable("GITHUB_REPOSITORY")
    .orElse(providers.gradleProperty("GITHUB_REPO"))
    .orElse("johnLegasse/persona-ui")
    .get()
val personaJavaVersion = libs.versions.javaVersion.get().toInt()
val personaMinSdk = libs.versions.minSdk.get().toInt()
val rawCompileSdkParts = libs.versions.compileSdk.get().trim().split(".")
val personaCompileSdkMajor = rawCompileSdkParts[0].toInt()
val personaCompileSdkMinor = rawCompileSdkParts.getOrNull(1)?.toInt()

// Detekt verification & auto-format tasks scoped to persona-ui
val detektCheck = tasks.register<Detekt>("detektCheck") {
    description = "Run Detekt static analysis across all Persona UI modules"
    autoCorrect.set(false)
}
val detektApply = tasks.register<Detekt>("detektApply") {
    description = "Apply Detekt formatting rules across all Persona UI modules"
    autoCorrect.set(true)
}

listOf(detektCheck, detektApply).forEach { taskProvider ->
    taskProvider.configure {
        group = "verification"
        setSource(rootProject.projectDir)
        include("**/*.kt", "**/*.kts")
        exclude("**/resources/**", "**/build/**", "**/generated/**", "**/.gradle/**")
        parallel.set(true)
        ignoreFailures.set(false)
        buildUponDefaultConfig.set(true)
        config.setFrom(files("${rootProject.projectDir}/gradle/scripts/detekt.yml"))
        reports {
            checkstyle.required.set(true)
            html.required.set(true)
        }
    }
}

dependencies {
    detektPlugins(libs.detekt.ktlint.wrapper)
    detektPlugins(libs.detekt.kode.compose.rules)
    detektPlugins(libs.detekt.nlopez.compose.rules)
}

// Aggregate Compose stability reports task across all Compose-enabled modules
val composeStabilityReports = tasks.register("composeStabilityReports") {
    group = "verification"
    description = "Compile all Compose-enabled Persona UI modules to emit fresh stability metrics & reports"
}

subprojects {
    group = personaGroup
    version = personaVersion

    // Configure Compose Compiler metrics & reports when opt-in properties are passed
    pluginManager.withPlugin("org.jetbrains.kotlin.plugin.compose") {
        extensions.configure<ComposeCompilerGradlePluginExtension> {
            val reportDirName = "persona-ui-${project.name}"
            val metricsEnabled = providers.gradleProperty("enableComposeCompilerMetrics")
                .map { it.toBoolean() }
                .orElse(false)
            val reportsEnabled = providers.gradleProperty("enableComposeCompilerReports")
                .map { it.toBoolean() }
                .orElse(false)

            metricsDestination.set(
                metricsEnabled.flatMap { enabled ->
                    if (enabled) {
                        rootProject.layout.buildDirectory.dir("compose-metrics/$reportDirName")
                    } else {
                        provider { null }
                    }
                },
            )
            reportsDestination.set(
                reportsEnabled.flatMap { enabled ->
                    if (enabled) {
                        rootProject.layout.buildDirectory.dir("compose-reports/$reportDirName")
                    } else {
                        provider { null }
                    }
                },
            )
        }

        val subproject = this@subprojects
        composeStabilityReports.configure {
            dependsOn(
                subproject.tasks.matching { task ->
                    task.name in setOf("compileAndroidMain", "compileDebugKotlin", "compileKotlin")
                },
            )
        }
    }

    // Shared KMP + Foundation-only Compose + Kotest setup for :core, :components, :charts, :gallery
    pluginManager.withPlugin("org.jetbrains.kotlin.multiplatform") {
        extensions.configure<KotlinMultiplatformExtension> {
            jvmToolchain(personaJavaVersion)
            explicitApi()
        }

        tasks.withType<Test>().configureEach {
            useJUnitPlatform()
        }
    }

    pluginManager.withPlugin("com.android.kotlin.multiplatform.library") {
        extensions.configure<KotlinMultiplatformExtension> {
            jvm("desktop")
            iosArm64()
            iosSimulatorArm64()
            @OptIn(ExperimentalWasmDsl::class)
            wasmJs {
                browser()
            }

            targets.withType<KotlinMultiplatformAndroidLibraryTarget>().configureEach {
                compileSdk {
                    version = release(personaCompileSdkMajor) {
                        minorApiLevel = personaCompileSdkMinor
                    }
                }
                minSdk = personaMinSdk
                androidResources {
                    enable = true
                }
                withHostTest {}
                compilations.withType<KotlinMultiplatformAndroidHostTestCompilation>().configureEach {
                    isIncludeAndroidResources = true
                }
            }

            sourceSets {
                commonMain.dependencies {
                    implementation(libs.compose.multiplatform.runtime)
                    implementation(libs.compose.multiplatform.foundation)
                    implementation(libs.compose.multiplatform.ui)
                    implementation(libs.compose.multiplatform.ui.tooling.preview)
                }

                commonTest.dependencies {
                    implementation(libs.kotlin.test)
                    implementation(project.dependencies.platform(libs.kotest.bom))
                    implementation(libs.kotest.framework.engine)
                    implementation(libs.kotest.assertions.core)
                    implementation(libs.kotest.property)
                }

                matching { it.name in setOf("androidHostTest", "desktopTest") }.configureEach {
                    dependencies {
                        implementation(project.dependencies.platform(libs.kotest.bom))
                        implementation(libs.kotest.runner.junit5)
                    }
                }
            }
        }

        dependencies {
            add("androidRuntimeClasspath", libs.compose.multiplatform.ui.tooling)
        }
    }

    // Shared Maven Publishing (MITNC-1.0 + GitHub Packages) for publishable library modules
    pluginManager.withPlugin("maven-publish") {
        val artifactIdValue = "persona-ui-${project.name}"
        val githubUrl = "https://github.com/$personaGitHubRepo"

        extensions.configure<PublishingExtension> {
            publications.withType<MavenPublication>().configureEach {
                groupId = personaGroup
                version = personaVersion
                if (artifactId == project.name) {
                    artifactId = artifactIdValue
                } else if (artifactId.startsWith("${project.name}-")) {
                    artifactId = artifactIdValue + artifactId.removePrefix(project.name)
                }

                pom {
                    url.set(githubUrl)
                    licenses {
                        license {
                            name.set("MIT + NO CLAUDE License (MITNC-1.0)")
                            url.set("$githubUrl/blob/main/LICENSE")
                            distribution.set("repo")
                        }
                    }
                    developers {
                        developer {
                            id.set("johnLegasse")
                            name.set("John Legasse")
                        }
                    }
                    scm {
                        connection.set("scm:git:git://github.com/$personaGitHubRepo.git")
                        developerConnection.set("scm:git:ssh://github.com/$personaGitHubRepo.git")
                        url.set(githubUrl)
                    }
                }
            }

            repositories {
                maven {
                    name = "GitHubPackages"
                    url = uri("https://maven.pkg.github.com/$personaGitHubRepo")
                    credentials {
                        username = providers.environmentVariable("GITHUB_ACTOR")
                            .orElse(providers.gradleProperty("gpr.user"))
                            .orNull
                        password = providers.environmentVariable("GITHUB_TOKEN")
                            .orElse(providers.gradleProperty("gpr.key"))
                            .orNull
                    }
                }
            }
        }
    }
}
