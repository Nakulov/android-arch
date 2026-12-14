package io.github.nakulov.strata.buildlogic

import io.github.nakulov.strata.buildlogic.config.StrataBuild
import io.github.nakulov.strata.buildlogic.config.libs
import io.github.nakulov.strata.buildlogic.kotlin.applyComposeCompiler
import io.github.nakulov.strata.buildlogic.publishing.substituteStrataArtifacts
import io.github.nakulov.strata.buildlogic.quality.configureDetektProjectConfig
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension

private const val KOTLIN_JVM_PLUGIN = "org.jetbrains.kotlin.jvm"
private const val COMPOSE_MULTIPLATFORM_PLUGIN = "org.jetbrains.compose"
private const val STANDARDS_PLUGIN = "standards.kotlin"
private const val KOTESTKIT = "kotestkit"
private const val TEST_IMPLEMENTATION = "testImplementation"

/**
 * Плагин десктоп-приложения sample: Kotlin JVM, Compose Desktop, detekt с правилами проекта, тесты Kotest на JUnit Platform и порог покрытия стандарта;
 * главный класс задаёт модуль в `compose.desktop`, порог — в `standards { coverageMinBound }`.
 */
class StrataSampleDesktopPlugin : Plugin<Project> {

    override fun apply(target: Project) {
        target.pluginManager
            .apply(KOTLIN_JVM_PLUGIN)
        target.pluginManager
            .apply(COMPOSE_MULTIPLATFORM_PLUGIN)
        target.pluginManager
            .apply(STANDARDS_PLUGIN)
        target.applyComposeCompiler()
        target.configureDetektProjectConfig()
        target.dependencies
            .add(TEST_IMPLEMENTATION, target.libs.findLibrary(KOTESTKIT).get())
        target.tasks
            .withType<Test>()
            .configureEach {
                useJUnitPlatform()
            }
        target.extensions
            .configure<KotlinJvmProjectExtension> {
                jvmToolchain(StrataBuild.JVM_VERSION)
            }
        target.substituteStrataArtifacts()
    }
}
