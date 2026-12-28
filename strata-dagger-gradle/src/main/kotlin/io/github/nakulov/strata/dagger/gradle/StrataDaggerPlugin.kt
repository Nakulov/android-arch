package io.github.nakulov.strata.dagger.gradle

import com.google.devtools.ksp.gradle.KspAATask
import io.github.nakulov.strata.dagger.gradle.artifact.StrataArtifacts
import io.github.nakulov.strata.dagger.gradle.classpath.showOwnInternals
import io.github.nakulov.strata.dagger.gradle.classpath.showRuntimeDependencies
import io.github.nakulov.strata.dagger.gradle.classpath.showTopLevelFunctions
import io.github.nakulov.strata.dagger.gradle.module.KotlinModule
import io.github.nakulov.strata.dagger.gradle.module.onKotlinModule
import io.github.nakulov.strata.dagger.gradle.processor.AppPluginMissingArgument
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
 * Работает в Kotlin Multiplatform, Android и Kotlin JVM. Версия `strata-dagger` равна версии плагина. Тесты модуля
 * видят зависимости его зависимостей, чтобы Dagger собрал в тесте граф из модулей экранов.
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
        module.onCompilation { compilation ->
            if (compilation.isTest) {
                project.showRuntimeDependencies(compilation.classpathName)
                project.showTopLevelFunctions(compilation.classpathName, compilation.compileTaskName)
                project.showOwnInternals(compilation.compileTaskName)
            } else {
                addAppPluginMissingArgument(project, compilation.processorTaskName)
            }
        }
    }

    // Процессор узнаёт, что @StrataApp стоит не в приложении. В тестах @StrataApp — маленький граф, ему .app не нужен.
    private fun addAppPluginMissingArgument(project: Project, processorTaskName: String) {
        val isApp = project.plugins
            .hasPlugin(StrataDaggerAppPlugin::class.java)
        if (isApp) return
        project.tasks
            .withType(KspAATask::class.java)
            .matching { task -> task.name == processorTaskName }
            .configureEach { task ->
                task.commandLineArgumentProviders
                    .add(AppPluginMissingArgument())
            }
    }

    private fun requireKotlin(project: Project) {
        val plugins = project.pluginManager
        val hasKotlin = KotlinModule.PLUGINS
            .any { id -> plugins.hasPlugin(id) }
        if (!hasKotlin) throw GradleException(NO_KOTLIN + project.path)
    }
}
