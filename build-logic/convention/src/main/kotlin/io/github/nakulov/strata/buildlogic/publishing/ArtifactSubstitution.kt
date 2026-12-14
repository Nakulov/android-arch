package io.github.nakulov.strata.buildlogic.publishing

import io.github.nakulov.strata.buildlogic.config.StrataBuild
import org.gradle.api.Project
import org.gradle.api.artifacts.DependencySubstitutions

private const val USE_ARTIFACTS_PROPERTY = "strata.useArtifacts"

// -Pstrata.useArtifacts: sample берёт strata-* из mavenLocal — ловит ошибки публикации (api/implementation, POM,
// вариант десктопа), невидимые при зависимости на исходники.
internal fun Project.substituteStrataArtifacts() {
    val isArtifactsRequested = providers.gradleProperty(USE_ARTIFACTS_PROPERTY)
        .isPresent
    if (!isArtifactsRequested) return
    val strataProjects = rootProject.subprojects
        .filter { subproject ->
            subproject.name
                .startsWith(StrataBuild.MODULE_PREFIX)
        }
    val artifactVersion = version.toString()
    configurations.configureEach {
        resolutionStrategy.dependencySubstitution {
            substituteWithArtifacts(strataProjects, artifactVersion)
        }
    }
}

private fun DependencySubstitutions.substituteWithArtifacts(strataProjects: List<Project>, artifactVersion: String) {
    strataProjects.forEach { strataProject ->
        substitute(project(strataProject.path))
            .using(module("${StrataBuild.GROUP}:${strataProject.name}:$artifactVersion"))
    }
}
