package io.github.nakulov.strata.buildlogic.kotlin

import org.gradle.api.Project

private const val COMPOSE_COMPILER_PLUGIN = "org.jetbrains.kotlin.plugin.compose"
private const val COMPOSE_MULTIPLATFORM_PLUGIN = "org.jetbrains.compose"

internal fun Project.applyComposeCompiler() {
    pluginManager.apply(COMPOSE_COMPILER_PLUGIN)
}

internal fun Project.applyComposeMultiplatform() {
    pluginManager.apply(COMPOSE_MULTIPLATFORM_PLUGIN)
}
