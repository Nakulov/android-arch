plugins {
    // Без strata.sample.library: экранов в модуле нет, Compose ему не нужен.
    alias(libs.plugins.strata.multiplatform)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // Flow — в сигнатуре OrderStorage.
            api(libs.kotlinx.coroutines.core)
        }
    }
}

// Порог — замер (KT-TEST-7): в модуле только интерфейс и модель, спек нет.
standards {
    coverageMinBound = 0
}
