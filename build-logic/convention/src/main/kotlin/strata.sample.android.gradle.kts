import io.github.nakulov.strata.buildlogic.config.StrataBuild
import io.github.nakulov.strata.buildlogic.config.createNamespace
import io.github.nakulov.strata.buildlogic.publishing.substituteStrataArtifacts

// Android-приложение sample с Compose: Kotlin встроен в AGP 9, отдельный плагин Kotlin не применяется. Detekt с правилами
// проекта и порог покрытия стандарта; порог задаёт модуль в `standards { coverageMinBound }`.
plugins {
    id(/* id = */ "com.android.application")
    id(/* id = */ "standards.kotlin")
    id(/* id = */ "org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = createNamespace()
    compileSdk {
        version = release(StrataBuild.ANDROID_COMPILE_SDK) {
            minorApiLevel = StrataBuild.ANDROID_COMPILE_SDK_MINOR
        }
    }
    defaultConfig {
        applicationId = createNamespace()
        minSdk = StrataBuild.ANDROID_MIN_SDK
        targetSdk = StrataBuild.ANDROID_TARGET_SDK
    }
}

kotlin {
    jvmToolchain(StrataBuild.JVM_VERSION)
}

// Соглашения ядра Strata — как в strata.multiplatform.
dependencies {
    detektPlugins(project(path = ":strata-detekt"))
}

// Правила проекта поверх стандарта — как в strata.multiplatform.
detekt {
    config.from(rootProject.file(/* path = */ "detekt-project.yml"))
}

substituteStrataArtifacts()
