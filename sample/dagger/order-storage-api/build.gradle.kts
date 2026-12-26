plugins {
    // Без strata.sample.library: экранов в модуле нет, Compose ему не нужен.
    alias(libs.plugins.strata.multiplatform)
    // Выбор доставки экраны сохраняют в своём состоянии.
    alias(libs.plugins.strata.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // Flow — в сигнатуре OrderStorage.
            api(libs.kotlinx.coroutines.core)
            // KSerializer — в созданной сериализации DeliveryModel.
            api(libs.kotlinx.serialization.core)
        }
    }
}

// Порог — замер (KT-TEST-7): в модуле только интерфейс и модель, спек нет.
standards {
    coverageMinBound = 0
}
