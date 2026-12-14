package io.github.nakulov.strata.buildlogic

import io.github.nakulov.strata.buildlogic.kotlin.configureKotlinMultiplatform
import io.github.nakulov.strata.buildlogic.publishing.configurePublishing
import io.github.nakulov.strata.buildlogic.quality.configureDetektProjectConfig
import io.github.nakulov.strata.buildlogic.quality.configurePublicApi
import org.gradle.api.Plugin
import org.gradle.api.Project

private const val KOTLIN_MULTIPLATFORM_PLUGIN = "org.jetbrains.kotlin.multiplatform"
private const val ANDROID_LIBRARY_PLUGIN = "com.android.kotlin.multiplatform.library"
private const val STANDARDS_PLUGIN = "standards.kotlin"

/**
 * Плагин библиотечного модуля `strata-*`: KMP-цели Android и десктоп, контроль публичного API, публикация,
 * detekt с правилами проекта (`detekt-project.yml`) и порог покрытия стандарта. Порог `standards { coverageMinBound }` задаёт модуль.
 */
class StrataLibraryPlugin : Plugin<Project> {

    override fun apply(target: Project) {
        target.pluginManager
            .apply(KOTLIN_MULTIPLATFORM_PLUGIN)
        target.pluginManager
            .apply(ANDROID_LIBRARY_PLUGIN)
        target.pluginManager
            .apply(STANDARDS_PLUGIN)
        target.configureKotlinMultiplatform()
        target.configureDetektProjectConfig()
        target.configurePublicApi()
        target.configurePublishing()
    }
}
