// Проект пользователя без Android: Android-плагин не объявлен нигде, и его классов плагин Strata не видит.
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
        id(/* id = */ "io.github.nakulov.strata.dagger.app") version strataVersion
    }
    repositories {
        maven { url = uri(/* path = */ "$strataRoot/strata-dagger-gradle/build/testkit-repository") }
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        strataModules.forEach { module ->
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

rootProject.name = "strata-dagger-desktop-user"
