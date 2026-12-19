plugins {
    alias(libs.plugins.strata.sample.library)
    alias(libs.plugins.strata.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // ScreenFactory и Route — в API модуля: приложение кладёт фабрики в свой Screens; CounterPickerContract —
            // в сигнатуре createCounterScreens.
            api(projects.strataNavigation)
            api(projects.sample.counterApi)
            implementation(projects.strataCore)
            implementation(projects.strataScreen)
            implementation(libs.compose.foundation)
        }
        // UI-тесты Compose — только на десктопе: Android host-тестам нужен Robolectric.
        getByName(/* name = */ "desktopTest").dependencies {
            implementation(projects.strataCoreTest)
            implementation(projects.strataScreenTest)
            implementation(projects.strataNavigationTest)
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.compose.ui.test)
            implementation(compose.desktop.currentOs)
        }
    }
}

// Порог — замер (KT-TEST-7): поднимается, не снижается. Не покрыт errorFunction актора: действия без загрузки не падают.
standards {
    coverageMinBound = 98
}

kover {
    reports {
        filters {
            excludes {
                // Склейка Android: @Composable берёт LocalContext, в host-тестах без Robolectric его не вызвать;
                // экран проверяет CounterScreenSpec.
                classes(
                    "io.github.nakulov.strata.sample.counter.CounterScreensKt",
                    "io.github.nakulov.strata.sample.counter.CounterScreensKt\$*",
                    "io.github.nakulov.strata.sample.counter.ComposableSingletons\$CounterScreensKt",
                )
                // Обёртка системного вызова без логики — тест проверял бы Android.
                classes("io.github.nakulov.strata.sample.counter.main.view.ToastSavedCountNotice")
            }
        }
    }
}
