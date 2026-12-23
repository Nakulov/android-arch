package io.github.nakulov.strata.dagger.gradle.fixture

import com.google.devtools.ksp.gradle.KspAATask
import org.gradle.api.Project
import org.gradle.api.attributes.Usage
import org.gradle.api.internal.project.ProjectInternal
import org.gradle.testfixtures.ProjectBuilder

private const val LIBRARY = "strata-dagger"
private const val PROCESSOR = "strata-dagger-ksp"

// Исключение KT-TEST-6: проект Gradle с ожидаемым целиком не сравнить, поэтому настроенный модуль переводится в списки
// имён. evaluate() — внутренняя функция Gradle: без неё afterEvaluate плагинов не выполнится.
// isPluginFirst — в блоке plugins плагин Strata стоит раньше Kotlin и Android-плагина.
internal fun configureModule(
    pluginId: String,
    isPluginFirst: Boolean = false,
    setupConsumer: (Project) -> Unit,
): ConfiguredModule {
    val project = ProjectBuilder.builder()
        .withName(/* name = */ "search")
        .build()
    if (isPluginFirst) {
        project.pluginManager
            .apply(pluginId)
    }
    setupConsumer(project)
    // Плагин, который уже подключён, Gradle второй раз не подключает.
    project.pluginManager
        .apply(pluginId)
    (project as ProjectInternal).evaluate()
    return ConfiguredModule(
        library = findConfigurations(project, LIBRARY),
        processor = findConfigurations(project, PROCESSOR),
        wideClasspaths = findWideClasspaths(project),
        notAppTasks = findNotAppTasks(project),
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

private fun findWideClasspaths(project: Project): List<String> {
    return project.configurations
        .filter { configuration ->
            configuration.attributes
                .getAttribute(Usage.USAGE_ATTRIBUTE)
                ?.name == Usage.JAVA_RUNTIME
        }
        .map { configuration -> configuration.name }
        .filter { name -> name.endsWith(suffix = "compileClasspath", ignoreCase = true) }
        .sorted()
}

private fun findNotAppTasks(project: Project): List<String> {
    return project.tasks
        .withType(KspAATask::class.java)
        .filter { task ->
            task.commandLineArgumentProviders
                .get()
                .any { provider -> "strata.dagger.appPlugin=missing" in provider.asArguments() }
        }
        .map { task -> task.name }
        .sorted()
}
