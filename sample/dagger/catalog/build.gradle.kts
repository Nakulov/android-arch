plugins {
    alias(libs.plugins.strata.sample.library)
    alias(libs.plugins.strata.serialization)
    alias(libs.plugins.strata.generated)
    alias(libs.plugins.strata.dagger)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // CatalogContract нужен графу приложения: его отдаёт созданный CreateCatalogContractBindings.
            api(projects.sample.dagger.catalogApi)
            implementation(projects.strataCore)
            implementation(projects.strataNavigation)
            implementation(projects.strataScreen)
            implementation(projects.sample.dagger.orderStorageApi)
            implementation(projects.sample.dagger.ordersApi)
            implementation(projects.sample.dagger.productsApi)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
        }
        // UI-тесты Compose — только на десктопе: Android host-тестам нужен Robolectric.
        getByName(/* name = */ "desktopTest").dependencies {
            implementation(projects.strataCoreTest)
            implementation(projects.strataNavigationTest)
            implementation(libs.kotestkit.serialization)
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.compose.ui.test)
            implementation(compose.desktop.currentOs)
        }
    }
}

// Порог — замер (KT-TEST-7): поднимается, не снижается.
standards {
    coverageMinBound = 100
}
