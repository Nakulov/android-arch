import io.github.nakulov.strata.buildlogic.config.StrataBuild
import io.github.nakulov.strata.buildlogic.config.createNamespace
import io.github.nakulov.strata.buildlogic.publishing.substituteStrataArtifacts

// Android-приложение sample с Compose: Kotlin встроен в AGP 9, отдельный плагин Kotlin не применяется.
plugins {
    id(/* id = */ "com.android.application")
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

substituteStrataArtifacts()
