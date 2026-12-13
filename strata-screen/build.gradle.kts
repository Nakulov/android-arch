plugins {
    alias(libs.plugins.strata.library)
    alias(libs.plugins.strata.compose)
    // Тесты сохраняют @Serializable-модель фичи и маршруты.
    alias(libs.plugins.strata.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(projects.strataCore)
            api(projects.strataNavigation)
            api(libs.lifecycle.viewmodel.savedstate)
            api(libs.savedstate)
        }
        androidMain.dependencies {
            implementation(libs.androidx.startup.runtime)
        }
        commonTest.dependencies {
            implementation(libs.kotlinx.coroutines.test)
        }
        // UI-тесты Compose — только на десктопе: Android host-тестам нужен Robolectric.
        getByName(/* name = */ "desktopTest").dependencies {
            implementation(libs.compose.foundation)
            implementation(libs.compose.ui.test)
            implementation(compose.desktop.currentOs)
        }
    }
}

// Порог — замер (KT-TEST-7): поднимается каждым блоком, не снижается.
standards {
    coverageMinBound = 99
}
