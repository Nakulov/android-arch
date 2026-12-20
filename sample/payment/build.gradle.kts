plugins {
    alias(libs.plugins.strata.sample.library)
    alias(libs.plugins.strata.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.strataCore)
            implementation(projects.strataNavigation)
            implementation(projects.strataScreen)
            implementation(libs.compose.foundation)
        }
        androidMain.dependencies {
            // PaymentContract наследует ActivityResultContract: супертип публичного класса нужен приложению.
            api(libs.androidx.activity.compose)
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
            implementation(projects.strataScreenTest)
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
                classes(
                    "io.github.nakulov.strata.sample.payment.main.PaymentActivity",
                    "io.github.nakulov.strata.sample.payment.main.PaymentActivity\$*",
                    "io.github.nakulov.strata.sample.payment.main.ComposableSingletons\$PaymentActivityKt",
                )
            }
        }
    }
}
