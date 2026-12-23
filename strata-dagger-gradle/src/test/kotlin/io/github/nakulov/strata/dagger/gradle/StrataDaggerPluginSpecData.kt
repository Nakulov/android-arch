package io.github.nakulov.strata.dagger.gradle

import io.github.nakulov.strata.dagger.gradle.fixture.ConfiguredModule
import org.gradle.api.Project

const val MODULE_PLUGIN = "io.github.nakulov.strata.dagger"
const val NO_KOTLIN_MESSAGE =
    "Плагин io.github.nakulov.strata.dagger работает в модуле с Kotlin: подключи Kotlin JVM. Модуль: :"

fun makeJvmSetup(): (Project) -> Unit {
    return { project ->
        project.pluginManager
            .apply(/* pluginId = */ "org.jetbrains.kotlin.jvm")
    }
}

fun makeNoKotlinSetup(): (Project) -> Unit {
    return { project ->
        project.pluginManager
            .apply(/* pluginId = */ "java")
    }
}

internal fun makeJvmModule(): ConfiguredModule {
    return ConfiguredModule(
        library = listOf(element = "implementation"),
        processor = listOf("ksp", "kspTest"),
    )
}
