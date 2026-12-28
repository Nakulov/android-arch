package io.github.nakulov.strata.dagger.gradle

import io.github.nakulov.strata.dagger.gradle.classpath.showRuntimeDependencies
import io.github.nakulov.strata.dagger.gradle.classpath.showTopLevelFunctions
import io.github.nakulov.strata.dagger.gradle.module.ModuleCompilation
import io.github.nakulov.strata.dagger.gradle.module.onKotlinModule
import org.gradle.api.Plugin
import org.gradle.api.Project

/**
 * Плагин приложения, id `io.github.nakulov.strata.dagger.app`. Он делает то же, что [StrataDaggerPlugin], и
 * показывает приложению зависимости его зависимостей.
 *
 * ### Как работает
 * Граф всего приложения Dagger собирает в самом приложении, поэтому должен видеть всё, что в него войдёт. Модули
 * экранов при этом оставляют свои зависимости в `implementation`. Экраны модуля, подключённого через другой модуль,
 * тоже попадают в приложение.
 *
 * ### Пример
 * ```
 * plugins {
 *     id("com.android.application")
 *     id("io.github.nakulov.strata.dagger.app") version "<версия>"
 * }
 * ```
 */
public class StrataDaggerAppPlugin : Plugin<Project> {

    override fun apply(project: Project) {
        project.pluginManager
            .apply(StrataDaggerPlugin::class.java)
        project.onKotlinModule { module ->
            module.onCompilation { compilation -> showMainDependencies(project, compilation) }
        }
    }

    // Компиляциям тестов то же самое делает StrataDaggerPlugin.
    private fun showMainDependencies(project: Project, compilation: ModuleCompilation) {
        if (compilation.isTest) return
        project.showRuntimeDependencies(compilation.classpathName)
        project.showTopLevelFunctions(compilation.classpathName, compilation.compileTaskName)
    }
}
