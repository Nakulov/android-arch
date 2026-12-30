package io.github.nakulov.strata.buildlogic.config

internal object StrataBuild {

    const val GROUP = "io.github.nakulov.strata"
    const val MODULE_PREFIX = "strata-"
    const val JVM_VERSION = 17
    // Номера compileSdk и minSdk повторяет strata-dagger/README.md: их требует Compose, меняются вместе с ним.
    const val ANDROID_COMPILE_SDK = 37
    const val ANDROID_COMPILE_SDK_MINOR = 1
    // Приложения sample тестируются на последней платформе — без минорной версии.
    const val ANDROID_TARGET_SDK = 37
    // Номер — и в strata-dagger/README.md.
    const val ANDROID_MIN_SDK = 24
}
