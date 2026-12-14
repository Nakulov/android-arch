package io.github.nakulov.strata.buildlogic.publishing

import io.github.nakulov.strata.buildlogic.config.StrataBuild
import org.gradle.api.Project
import org.gradle.api.credentials.PasswordCredentials
import org.gradle.api.publish.PublishingExtension
import org.gradle.api.publish.maven.MavenPublication
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.credentials
import org.gradle.kotlin.dsl.withType

private const val MAVEN_PUBLISH_PLUGIN = "maven-publish"
private const val REPOSITORY_NAME = "GitHubPackages"
private const val REPOSITORY_URL = "https://maven.pkg.github.com/Nakulov/android-arch"
private const val PROJECT_URL = "https://github.com/Nakulov/android-arch"

// KMP сам создаёт публикацию на каждую цель (strata-core-android, strata-core-desktop) и корневую с метаданными.
internal fun Project.configurePublishing() {
    pluginManager.apply(MAVEN_PUBLISH_PLUGIN)
    group = StrataBuild.GROUP
    extensions.configure<PublishingExtension> {
        publications.withType<MavenPublication>()
            .configureEach {
                pom {
                    name.set(project.name)
                    url.set(PROJECT_URL)
                }
            }
        repositories {
            maven {
                name = REPOSITORY_NAME
                url = uri(REPOSITORY_URL)
                // Логин и токен — свойства GitHubPackagesUsername / GitHubPackagesPassword, нужны только при publish.
                credentials(PasswordCredentials::class)
            }
        }
    }
}
