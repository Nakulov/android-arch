package io.github.nakulov.strata.buildlogic

import io.github.nakulov.strata.buildlogic.kotlin.applyComposeCompiler
import io.github.nakulov.strata.buildlogic.kotlin.applyComposeMultiplatform
import org.gradle.api.Plugin
import org.gradle.api.Project

/**
 * Compose в библиотечном модуле: компилятор Compose и Compose Multiplatform. Подключается модулем, которому нужен Compose, —
 * `strata.library` Compose не включает.
 */
class StrataComposePlugin : Plugin<Project> {

    override fun apply(target: Project) {
        target.applyComposeCompiler()
        target.applyComposeMultiplatform()
    }
}
