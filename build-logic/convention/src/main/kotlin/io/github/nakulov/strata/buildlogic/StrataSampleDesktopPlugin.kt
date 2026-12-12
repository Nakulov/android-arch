package io.github.nakulov.strata.buildlogic

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension

private const val KOTLIN_JVM_PLUGIN = "org.jetbrains.kotlin.jvm"
private const val COMPOSE_MULTIPLATFORM_PLUGIN = "org.jetbrains.compose"

/**
 * Плагин десктоп-приложения sample: Kotlin JVM и Compose Desktop; главный класс задаёт модуль в `compose.desktop`.
 */
class StrataSampleDesktopPlugin : Plugin<Project> {

    override fun apply(target: Project) {
        target.pluginManager
            .apply(KOTLIN_JVM_PLUGIN)
        target.pluginManager
            .apply(COMPOSE_MULTIPLATFORM_PLUGIN)
        target.applyComposeCompiler()
        target.extensions
            .configure<KotlinJvmProjectExtension> {
                jvmToolchain(StrataBuild.JVM_VERSION)
            }
        target.substituteStrataArtifacts()
    }
}
