plugins {
    alias(libs.plugins.strata.sample.library)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // Базовые классы частей — в API модуля: приложение собирает их в своей Activity.
            api(projects.strataCore)
            api(projects.strataScreen)
            implementation(libs.compose.foundation)
        }
        // UI-тесты Compose — только на десктопе: Android host-тестам нужен Robolectric.
        getByName(/* name = */ "desktopTest").dependencies {
            implementation(libs.compose.ui.test)
            implementation(compose.desktop.currentOs)
        }
    }
}

// Порог — замер (KT-TEST-7): поднимается, не снижается.
standards {
    coverageMinBound = 100
}
