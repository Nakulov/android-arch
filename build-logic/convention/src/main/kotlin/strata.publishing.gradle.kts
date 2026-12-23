import io.github.nakulov.strata.buildlogic.config.StrataBuild

// Публикация модуля strata-*: группа, POM и репозиторий. Применяют strata.library, strata.jvm.library
// и strata-dagger-gradle.
plugins {
    `maven-publish`
}

group = StrataBuild.GROUP

// Репозиторий для strata-dagger-gradle-test: его тесты берут модули такими, какими их получит пользователь. SNAPSHOT
// публикуется каждый раз под новым именем, поэтому перед публикацией папка очищается.
val testKitRepository: Provider<Directory> = layout.buildDirectory
    .dir(/* path = */ "testkit-repository")
val cleanTestKitRepository = tasks.register<Delete>(/* name = */ "cleanTestKitRepository") {
    delete(testKitRepository)
}

tasks.withType<PublishToMavenRepository>()
    .named { name -> name.endsWith(suffix = "ToTestKitRepository") }
    .configureEach { dependsOn(cleanTestKitRepository) }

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
        maven {
            name = "TestKit"
            url = uri(testKitRepository)
        }
    }
}
