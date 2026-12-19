plugins {
    alias(libs.plugins.strata.library)
    // TestProcess — @Composable; тесты объявляют экраны (@Composable-лямбды) и маршруты (@Serializable).
    alias(libs.plugins.strata.compose)
    alias(libs.plugins.strata.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(projects.strataNavigation)
            implementation(libs.lifecycle.viewmodel.savedstate)
            implementation(libs.savedstate)
        }
        // UI-тесты Compose — только на десктопе: Android host-тестам нужен Robolectric.
        getByName(/* name = */ "desktopTest").dependencies {
            implementation(libs.compose.foundation)
            implementation(libs.compose.ui.test)
            implementation(compose.desktop.currentOs)
        }
    }
}

// Порог — замер (KT-TEST-7): поднимается, не снижается.
standards {
    coverageMinBound = 100
}
