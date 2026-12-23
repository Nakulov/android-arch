package io.github.nakulov.strata.dagger.gradle.fixture

import io.kotest.assertions.throwables.shouldThrowExactly
import org.gradle.api.Project
import org.gradle.api.ProjectConfigurationException
import org.gradle.api.internal.project.ProjectInternal
import org.gradle.testfixtures.ProjectBuilder

private const val LIBRARY = "strata-dagger"
private const val PROCESSOR = "strata-dagger-ksp"

// Исключение KT-TEST-6: проект Gradle с ожидаемым целиком не сравнить, поэтому настроенный модуль переводится в списки
// имён. evaluate() — внутренняя функция Gradle: без неё afterEvaluate плагинов не выполнится.
internal fun configureModule(pluginId: String, setupConsumer: (Project) -> Unit): ConfiguredModule {
    val project = ProjectBuilder.builder()
        .withName(/* name = */ "search")
        .build()
    setupConsumer(project)
    project.pluginManager
        .apply(pluginId)
    (project as ProjectInternal).evaluate()
    return ConfiguredModule(
        library = findConfigurations(project, LIBRARY),
        processor = findConfigurations(project, PROCESSOR),
    )
}

// Сообщение плагина Gradle прячет в причину: сверху — общее «A problem occurred configuring root project».
internal fun findConfigurationError(pluginId: String, setupConsumer: (Project) -> Unit): String? {
    val error = shouldThrowExactly<ProjectConfigurationException> { configureModule(pluginId, setupConsumer) }
    return error.cause
        ?.message
}

private fun findConfigurations(project: Project, artifact: String): List<String> {
    return project.configurations
        .filter { configuration ->
            configuration.dependencies
                .any { dependency -> dependency.name == artifact }
        }
        .map { configuration -> configuration.name }
        .sorted()
}
