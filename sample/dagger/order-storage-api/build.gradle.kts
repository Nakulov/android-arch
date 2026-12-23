plugins {
    // Без strata.sample.library: экранов в модуле нет, Compose ему не нужен.
    alias(libs.plugins.strata.multiplatform)
}

// Порог — замер (KT-TEST-7): в модуле только интерфейс и модель, спек нет.
standards {
    coverageMinBound = 0
}
