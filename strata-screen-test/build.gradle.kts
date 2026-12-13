plugins {
    alias(libs.plugins.strata.library)
    // Тесты сохраняют @Serializable-модель фичи.
    alias(libs.plugins.strata.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(projects.strataScreen)
            api(projects.strataNavigationTest)
            api(libs.kotlinx.coroutines.test)
        }
    }
}

// Порог — замер (KT-TEST-7): поднимается каждым блоком, не снижается.
standards {
    coverageMinBound = 100
}
