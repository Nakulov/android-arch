package io.github.nakulov.strata.dagger.gradle.fixture

import io.kotest.assertions.throwables.shouldThrowExactly
import org.gradle.api.Project
import org.gradle.api.ProjectConfigurationException

// Исключение KT-TEST-6: сообщение плагина Gradle прячет в причину, сверху — общее «A problem occurred configuring root
// project».
internal fun findConfigurationError(pluginId: String, setupConsumer: (Project) -> Unit): String? {
    val error = shouldThrowExactly<ProjectConfigurationException> {
        configureModule(pluginId, setupConsumer = setupConsumer)
    }
    return error.cause
        ?.message
}
