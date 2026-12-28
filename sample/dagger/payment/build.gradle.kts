plugins {
    alias(libs.plugins.strata.sample.library)
    alias(libs.plugins.strata.serialization)
    alias(libs.plugins.strata.generated)
    alias(libs.plugins.strata.dagger)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.strataCore)
            implementation(projects.strataNavigation)
            implementation(projects.strataScreen)
            implementation(projects.sample.dagger.orderStorageApi)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
        }
        androidMain.dependencies {
            // PaymentOpener нужен графу приложения: его отдаёт ActivityPaymentModule.
            api(projects.sample.dagger.paymentApi)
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
        getByName(/* name = */ "androidHostTest").dependencies {
            implementation(projects.strataNavigationTest)
            implementation(projects.strataScreenTest)
            implementation(libs.kotestkit.serialization)
            implementation(libs.kotlinx.serialization.json)
        }
    }
}

// Порог — замер (KT-TEST-7): поднимается, не снижается.
standards {
    coverageMinBound = 100
}

kover {
    reports {
        filters {
            excludes {
                // Точка входа Android: Activity создаёт система, в host-тестах без Robolectric её не вызвать.
                classes("io.github.nakulov.strata.sample.dagger.payment.activity.PaymentActivity")
            }
        }
    }
}
