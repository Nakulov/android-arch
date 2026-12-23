import io.github.nakulov.strata.buildlogic.config.StrataBuild

// Публикация модуля strata-*: группа, POM и репозиторий. Применяют strata.library, strata.jvm.library
// и strata-dagger-gradle.
plugins {
    `maven-publish`
}

group = StrataBuild.GROUP

publishing {
    publications.withType<MavenPublication>()
        .configureEach {
            pom {
                name = project.name
                url = "https://github.com/Nakulov/android-arch"
            }
        }
    repositories {
        maven {
            name = "GitHubPackages"
            url = uri(/* path = */ "https://maven.pkg.github.com/Nakulov/android-arch")
            // Логин и токен — свойства GitHubPackagesUsername / GitHubPackagesPassword, нужны только при publish.
            credentials(PasswordCredentials::class)
        }
    }
}
