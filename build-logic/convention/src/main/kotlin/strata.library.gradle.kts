import io.github.nakulov.strata.buildlogic.config.StrataBuild
import org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation

// Библиотечный модуль strata-*: KMP-модуль Strata (strata.multiplatform), контроль публичного API и публикация.
// Порог покрытия `standards { coverageMinBound }` задаёт модуль.
plugins {
    id(/* id = */ "strata.multiplatform")
    `maven-publish`
}

group = StrataBuild.GROUP

kotlin {
    explicitApi()
    // Валидация ABI в KGP экспериментальная; отдельный binary-compatibility-validator отклонён — развитие ушло в KGP.
    @OptIn(ExperimentalAbiValidation::class)
    abiValidation()
}

tasks.check {
    dependsOn("checkLegacyAbi")
}

// KMP сам создаёт публикацию на каждую цель (strata-core-android, strata-core-desktop) и корневую с метаданными.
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
