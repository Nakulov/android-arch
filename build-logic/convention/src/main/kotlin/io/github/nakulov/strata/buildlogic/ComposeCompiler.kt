package io.github.nakulov.strata.buildlogic

import org.gradle.api.Project

private const val COMPOSE_COMPILER_PLUGIN = "org.jetbrains.kotlin.plugin.compose"

internal fun Project.applyComposeCompiler() {
    pluginManager.apply(COMPOSE_COMPILER_PLUGIN)
}
