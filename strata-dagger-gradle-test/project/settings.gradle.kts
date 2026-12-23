// Проект пользователя: strata-* и плагины — опубликованные, версии остального — из каталога репозитория.
val strataRoot: String = providers.gradleProperty(/* propertyName = */ "strataRoot")
    .get()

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
        listOf(
            "strata-core",
            "strata-navigation",
            "strata-screen",
            "strata-dagger",
            "strata-dagger-ksp",
        ).forEach { module ->
            maven { url = uri(/* path = */ "$strataRoot/$module/build/testkit-repository") }
        }
        google()
        mavenCentral()
    }
    versionCatalogs {
        create(/* name = */ "libs") {
            from(files("$strataRoot/gradle/libs.versions.toml"))
        }
    }
}

rootProject.name = "strata-dagger-user"

include(":shared")
include(":search")
include(":app-desktop")
