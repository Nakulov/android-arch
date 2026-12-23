// Отдельная сборка: плагин нужен корневой сборке раньше, чем она настроит свои модули.
pluginManagement {
    includeBuild(/* rootProject = */ "../build-logic")
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
        // standards.kotlin публикуется только в GitHub Packages: без gpr.user/gpr.key не скачать.
        maven {
            url = uri(/* path = */ "https://maven.pkg.github.com/Nakulov/engineering-standards")
            credentials {
                username = providers.gradleProperty(/* propertyName = */ "gpr.user")
                    .orNull
                password = providers.gradleProperty(/* propertyName = */ "gpr.key")
                    .orNull
            }
            // Маркер плагина — группа standards.kotlin, сам плагин и правила detekt — io.github.nakulov.standards.
            content {
                includeGroup(/* group = */ "standards.kotlin")
                includeGroup(/* group = */ "io.github.nakulov.standards")
            }
        }
    }
}

plugins {
    // Версия строкой: каталог libs в блоке plugins настроек недоступен.
    id(/* id = */ "org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        // KotestKit публикуется только в GitHub Packages: без gpr.user/gpr.key не скачать.
        maven {
            url = uri(/* path = */ "https://maven.pkg.github.com/Nakulov/KotestKit")
            credentials {
                username = providers.gradleProperty(/* propertyName = */ "gpr.user")
                    .orNull
                password = providers.gradleProperty(/* propertyName = */ "gpr.key")
                    .orNull
            }
            content {
                includeGroup(/* group = */ "io.github.nakulov")
            }
        }
    }
    versionCatalogs {
        create(/* name = */ "libs") {
            // Один каталог на все сборки репозитория.
            from(files("../gradle/libs.versions.toml"))
        }
    }
}

rootProject.name = "strata-dagger-gradle"
