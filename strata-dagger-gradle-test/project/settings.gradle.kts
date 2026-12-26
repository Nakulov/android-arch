// Проект пользователя: strata-* и плагины — опубликованные, версии остального — из каталога репозитория.
val strataRoot: String = providers.gradleProperty(/* propertyName = */ "strataRoot")
    .get()
val strataModules: List<String> = providers.gradleProperty(/* propertyName = */ "strataModules")
    .get()
    .split(",")

pluginManagement {
    val strataRoot = providers.gradleProperty(/* propertyName = */ "strataRoot")
        .get()
    val strataVersion = providers.gradleProperty(/* propertyName = */ "strataVersion")
        .get()
    plugins {
        id(/* id = */ "io.github.nakulov.strata.dagger") version strataVersion
    }
    repositories {
        maven { url = uri(/* path = */ "$strataRoot/strata-dagger-gradle/build/testkit-repository") }
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

plugins {
    // Версия строкой: каталог libs в блоке plugins настроек недоступен.
    id(/* id = */ "org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

dependencyResolutionManagement {
    repositories {
        strataModules.forEach { module ->
            maven { url = uri(/* path = */ "$strataRoot/$module/build/testkit-repository") }
        }
        google()
        mavenCentral()
        // KotestKit публикуется только в GitHub Packages: gpr.user/gpr.key — из ~/.gradle, как у самого репозитория.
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
            from(files("$strataRoot/gradle/libs.versions.toml"))
        }
    }
}

rootProject.name = "strata-dagger-user"

include(":shared")
include(":home")
include(":search")
include(":search-api")
include(":history")
include(":history-api")
include(":profile")
include(":app-android")
include(":app-desktop")
