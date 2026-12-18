plugins {
    alias(libs.plugins.strata.library)
    alias(libs.plugins.strata.compose)
    // Тесты объявляют маршруты (@Serializable).
    alias(libs.plugins.strata.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // Presentation, Route и SceneStrategy — в API модуля.
            api(projects.strataNavigation)
            // Типов adaptive в API модуля нет: библиотека экспериментальная.
            implementation(libs.adaptive.layout)
        }
        // UI-тесты Compose — только на десктопе: Android host-тестам нужен Robolectric.
        getByName(/* name = */ "desktopTest").dependencies {
            implementation(projects.strataNavigationMaterial3)
            implementation(projects.strataNavigationTest)
            implementation(libs.compose.ui.test)
            implementation(compose.desktop.currentOs)
        }
    }
}

// Порог — замер (KT-TEST-7): поднимается, не снижается.
standards {
    coverageMinBound = 100
}
