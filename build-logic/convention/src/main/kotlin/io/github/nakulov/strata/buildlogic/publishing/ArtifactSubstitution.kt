package io.github.nakulov.strata.buildlogic.publishing

import io.github.nakulov.strata.buildlogic.config.StrataBuild
import org.gradle.api.Project
import org.gradle.api.artifacts.DependencySubstitutions

private const val USE_ARTIFACTS_PROPERTY = "strata.useArtifacts"

// Sample берёт все strata-* из одного места. По умолчанию — исходники: плагин io.github.nakulov.strata.dagger
// подключает strata-dagger по координатам, как у пользователя, а такой версии в репозиториях нет.
// -Pstrata.useArtifacts — из mavenLocal: ловит ошибки публикации (api/implementation, POM, вариант десктопа),
// невидимые при зависимости на исходники.
internal fun Project.substituteStrataArtifacts() {
    val isArtifactsRequested = providers.gradleProperty(USE_ARTIFACTS_PROPERTY)
        .isPresent
    val strataProjects = rootProject.subprojects
        .filter { subproject ->
            subproject.name
                .startsWith(StrataBuild.MODULE_PREFIX)
        }
    val artifactVersion = version.toString()
    configurations.configureEach {
        resolutionStrategy.dependencySubstitution {
            if (isArtifactsRequested) {
                substituteWithArtifacts(strataProjects, artifactVersion)
            } else {
                substituteWithSources(strataProjects)
            }
        }
    }
}

private fun DependencySubstitutions.substituteWithArtifacts(strataProjects: List<Project>, artifactVersion: String) {
    strataProjects.forEach { strataProject ->
        substitute(project(strataProject.path))
            .using(module("${StrataBuild.GROUP}:${strataProject.name}:$artifactVersion"))
    }
}

private fun DependencySubstitutions.substituteWithSources(strataProjects: List<Project>) {
    strataProjects.forEach { strataProject ->
        substitute(module("${StrataBuild.GROUP}:${strataProject.name}"))
            .using(project(strataProject.path))
    }
}
