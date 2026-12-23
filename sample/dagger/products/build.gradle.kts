plugins {
    // Без strata.sample.library: экранов в модуле нет, Compose ему не нужен.
    alias(libs.plugins.strata.multiplatform)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // ProductStorage — в сигнатуре модуля Dagger.
            api(projects.sample.dagger.productsApi)
            implementation(libs.dagger)
        }
    }
}

// Порог — замер (KT-TEST-7): поднимается, не снижается.
standards {
    coverageMinBound = 100
}
