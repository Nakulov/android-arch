package io.github.nakulov.strata.buildlogic

internal object StrataBuild {

    const val GROUP = "io.github.nakulov.strata"
    const val MODULE_PREFIX = "strata-"
    const val JVM_VERSION = 17
    const val ANDROID_COMPILE_SDK = 37
    // Приложения sample тестируются на последней платформе — та же, что для компиляции.
    const val ANDROID_TARGET_SDK = 37
    const val ANDROID_MIN_SDK = 23
}
