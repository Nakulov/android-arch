pluginManagement {
    includeBuild(/* rootProject = */ "build-logic")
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
        // Только для -Pstrata.useArtifacts: sample на опубликованных strata-*, остальное — не из ~/.m2.
        val isArtifactsRequested = providers.gradleProperty(/* propertyName = */ "strata.useArtifacts")
            .isPresent
        if (isArtifactsRequested) {
            mavenLocal {
                content {
                    includeGroup(/* group = */ "io.github.nakulov.strata")
                }
            }
        }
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
}

enableFeaturePreview(/* name = */ "TYPESAFE_PROJECT_ACCESSORS")

rootProject.name = "strata"

includeBuild(/* rootProject = */ "strata-dagger-gradle")

include(":strata-core")
include(":strata-core-test")
include(":strata-dagger")
include(":strata-dagger-gradle-test")
include(":strata-dagger-ksp")
include(":strata-detekt")
include(":strata-navigation")
include(":strata-navigation-adaptive")
include(":strata-navigation-material3")
include(":strata-navigation-test")
include(":strata-screen")
include(":strata-screen-test")
include(":sample:app-android")
include(":sample:app-desktop")
include(":sample:counter")
include(":sample:counter-api")
include(":sample:dagger:app-android")
include(":sample:dagger:app-desktop")
include(":sample:dagger:catalog")
include(":sample:dagger:catalog-api")
include(":sample:dagger:checkout")
include(":sample:dagger:checkout-api")
include(":sample:dagger:home")
include(":sample:dagger:launch")
include(":sample:dagger:order-storage")
include(":sample:dagger:order-storage-api")
include(":sample:dagger:orders")
include(":sample:dagger:orders-api")
include(":sample:dagger:payment")
include(":sample:dagger:payment-api")
include(":sample:dagger:products")
include(":sample:dagger:products-api")
include(":sample:home")
include(":sample:list-detail")
include(":sample:list-detail-api")
include(":sample:palette")
include(":sample:payment")
include(":sample:picker")
include(":sample:picker-api")
include(":sample:session")
include(":sample:sheet")
include(":sample:sheet-api")
include(":sample:tabs")
include(":sample:wizard")
include(":sample:wizard-api")
include(":sample:windows")
