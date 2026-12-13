plugins {
    alias(libs.plugins.strata.library)
    // Тесты объявляют экраны (@Composable-лямбды) и маршруты (@Serializable).
    alias(libs.plugins.strata.compose)
    alias(libs.plugins.strata.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(projects.strataNavigation)
        }
    }
}

// Порог — замер (KT-TEST-7): поднимается, не снижается.
standards {
    coverageMinBound = 100
}
