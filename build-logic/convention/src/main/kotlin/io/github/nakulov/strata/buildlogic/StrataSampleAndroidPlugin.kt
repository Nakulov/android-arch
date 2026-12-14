package io.github.nakulov.strata.buildlogic

import com.android.build.api.dsl.ApplicationExtension
import io.github.nakulov.strata.buildlogic.config.StrataBuild
import io.github.nakulov.strata.buildlogic.config.createNamespace
import io.github.nakulov.strata.buildlogic.kotlin.applyComposeCompiler
import io.github.nakulov.strata.buildlogic.publishing.substituteStrataArtifacts
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension

private const val ANDROID_APPLICATION_PLUGIN = "com.android.application"

/**
 * Плагин Android-приложения sample с Compose: Kotlin встроен в AGP 9, отдельный плагин Kotlin не применяется.
 */
class StrataSampleAndroidPlugin : Plugin<Project> {

    override fun apply(target: Project) {
        target.pluginManager
            .apply(ANDROID_APPLICATION_PLUGIN)
        target.applyComposeCompiler()
        target.extensions
            .configure<ApplicationExtension> {
                namespace = target.createNamespace()
                compileSdk {
                    version = release(StrataBuild.ANDROID_COMPILE_SDK) {
                        minorApiLevel = StrataBuild.ANDROID_COMPILE_SDK_MINOR
                    }
                }
                defaultConfig {
                    applicationId = target.createNamespace()
                    minSdk = StrataBuild.ANDROID_MIN_SDK
                    targetSdk = StrataBuild.ANDROID_TARGET_SDK
                }
            }
        target.extensions
            .configure<KotlinAndroidProjectExtension> {
                jvmToolchain(StrataBuild.JVM_VERSION)
            }
        target.substituteStrataArtifacts()
    }
}
