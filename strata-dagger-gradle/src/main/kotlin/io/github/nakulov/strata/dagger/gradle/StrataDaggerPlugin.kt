package io.github.nakulov.strata.dagger.gradle

import io.github.nakulov.strata.dagger.gradle.artifact.StrataArtifacts
import io.github.nakulov.strata.dagger.gradle.module.KotlinModule
import io.github.nakulov.strata.dagger.gradle.module.onKotlinModule
import org.gradle.api.GradleException
import org.gradle.api.Plugin
import org.gradle.api.Project

private const val KSP_PLUGIN = "com.google.devtools.ksp"
private const val NO_KOTLIN =
    "Плагин io.github.nakulov.strata.dagger работает в модуле с Kotlin: подключи Kotlin Multiplatform, Android или " +
        "Kotlin JVM. Модуль: "

/**
 * Плагин модуля экранов, id `io.github.nakulov.strata.dagger`. Он подключает `strata-dagger`, KSP и процессор
 * `strata-dagger-ksp` ко всем платформам модуля, в том числе к тестам.
 *
 * ### Как работает
 * Работает в Kotlin Multiplatform, Android и Kotlin JVM. Версия `strata-dagger` равна версии плагина.
 *
 * ### Пример
 * ```
 * plugins {
 *     id("org.jetbrains.kotlin.multiplatform")
 *     id("io.github.nakulov.strata.dagger") version "<версия>"
 * }
 * ```
 */
public class StrataDaggerPlugin : Plugin<Project> {

    override fun apply(project: Project) {
        project.pluginManager
            .apply(KSP_PLUGIN)
        project.onKotlinModule { module -> connect(project, module) }
        project.afterEvaluate { evaluated -> requireKotlin(evaluated) }
    }

    private fun connect(project: Project, module: KotlinModule) {
        project.dependencies
            .add(module.dependencyConfiguration, StrataArtifacts.library)
        module.onProcessorConfiguration { name ->
            project.configurations
                .matching { configuration -> configuration.name == name }
                .configureEach { configuration ->
                    val processor = project.dependencies
                        .create(StrataArtifacts.processor)
                    configuration.dependencies
                        .add(processor)
                }
        }
    }

    private fun requireKotlin(project: Project) {
        val plugins = project.pluginManager
        val hasKotlin = KotlinModule.PLUGINS
            .any { id -> plugins.hasPlugin(id) }
        if (!hasKotlin) throw GradleException(NO_KOTLIN + project.path)
    }
}
