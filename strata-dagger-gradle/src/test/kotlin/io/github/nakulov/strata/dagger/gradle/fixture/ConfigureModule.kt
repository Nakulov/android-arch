package io.github.nakulov.strata.dagger.gradle.fixture

import org.gradle.api.Project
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

private fun findConfigurations(project: Project, artifact: String): List<String> {
    // Разрешаемые конфигурации — копии: в них зависимости складывает уже Android-плагин.
    return project.configurations
        .filter { configuration -> !configuration.isCanBeResolved }
        .filter { configuration ->
            configuration.dependencies
                .any { dependency -> dependency.name == artifact }
        }
        .map { configuration -> configuration.name }
        .sorted()
}
