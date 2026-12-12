package io.github.nakulov.strata.buildlogic

import org.gradle.api.Plugin
import org.gradle.api.Project

private const val KOTLIN_MULTIPLATFORM_PLUGIN = "org.jetbrains.kotlin.multiplatform"
private const val ANDROID_LIBRARY_PLUGIN = "com.android.kotlin.multiplatform.library"

/**
 * Плагин библиотечного модуля `strata-*`: KMP-цели Android и десктоп, контроль публичного API, публикация.
 */
class StrataLibraryPlugin : Plugin<Project> {

    override fun apply(target: Project) {
        target.pluginManager
            .apply(KOTLIN_MULTIPLATFORM_PLUGIN)
        target.pluginManager
            .apply(ANDROID_LIBRARY_PLUGIN)
        target.configureKotlinMultiplatform()
        target.configurePublicApi()
        target.configurePublishing()
    }
}
