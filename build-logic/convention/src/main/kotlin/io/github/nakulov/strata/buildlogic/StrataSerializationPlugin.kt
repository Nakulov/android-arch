package io.github.nakulov.strata.buildlogic

import org.gradle.api.Plugin
import org.gradle.api.Project

private const val SERIALIZATION_PLUGIN = "org.jetbrains.kotlin.plugin.serialization"

/**
 * Плагин компилятора kotlinx.serialization (`@Serializable`). Зависимости библиотек сериализации модуль объявляет сам.
 */
class StrataSerializationPlugin : Plugin<Project> {

    override fun apply(target: Project) {
        target.pluginManager
            .apply(SERIALIZATION_PLUGIN)
    }
}
