plugins {
    alias(libs.plugins.strata.library)
    alias(libs.plugins.strata.compose)
    // Тесты объявляют маршруты и результат (@Serializable).
    alias(libs.plugins.strata.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // Presentation, Route и SceneStrategy — в API модуля.
            api(projects.strataNavigation)
            // Типов Material3 в API модуля нет.
            implementation(libs.compose.material3)
        }
        // UI-тесты Compose — только на десктопе: Android host-тестам нужен Robolectric.
        getByName(/* name = */ "desktopTest").dependencies {
            implementation(projects.strataNavigationTest)
            implementation(libs.compose.ui.test)
            implementation(compose.desktop.currentOs)
        }
    }
}

// Порог — замер (KT-TEST-7): поднимается, не снижается.
standards {
    coverageMinBound = 97
}
