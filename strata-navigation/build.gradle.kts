plugins {
    alias(libs.plugins.strata.library)
    alias(libs.plugins.strata.compose)
    alias(libs.plugins.strata.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(libs.kotlinx.coroutines.core)
            api(libs.kotlinx.serialization.core)
            api(libs.compose.runtime)
            api(libs.compose.ui)
            api(libs.compose.animation)
            api(libs.navigation3.ui)
            api(libs.lifecycle.viewmodel.compose)
            api(libs.lifecycle.runtime.compose)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.lifecycle.viewmodel.savedstate)
            implementation(libs.lifecycle.viewmodel.navigation3)
            implementation(libs.savedstate)
        }
        androidMain.dependencies {
            api(libs.androidx.activity.compose)
        }
        commonTest.dependencies {
            implementation(libs.kotestkit.serialization)
        }
        // UI-тесты Compose — только на десктопе: Android host-тестам нужен Robolectric.
        getByName(/* name = */ "desktopTest").dependencies {
            // TestProcess. Цикла нет: strata-navigation-test зависит от основного кода модуля, а не от его тестов.
            implementation(projects.strataNavigationTest)
            implementation(libs.compose.ui.test)
            implementation(libs.kotlinx.coroutines.test)
            implementation(compose.desktop.currentOs)
        }
    }
}

// Порог — замер (KT-TEST-7): поднимается каждым блоком, не снижается; в блоке 1 кода модуля нет.
standards {
    coverageMinBound = 99
}

kover {
    reports {
        filters {
            excludes {
                // Обёртка системного вызова без логики — тест проверял бы JDK/Android.
                // Появилась логика — исключение снимается, нужен тест.
                classes(
                    "io.github.nakulov.strata.navigation.log.StderrLogger",
                    "io.github.nakulov.strata.navigation.log.AndroidLogger",
                    "io.github.nakulov.strata.navigation.UuidSupplier",
                )
                // Склейка с Activity Result API: rememberLauncherForActivityResult в host-тестах без Robolectric не
                // вызвать. Запуск один раз проверяет OutsideLaunchEffectSpec, закрытие записи — LocalEntryCloseConsumerSpec.
                classes(
                    "io.github.nakulov.strata.navigation.screen.ActivityScreenFactory",
                    "io.github.nakulov.strata.navigation.screen.ActivityScreenFactory\$*",
                    "io.github.nakulov.strata.navigation.screen.ActivityBuilderKt",
                    "io.github.nakulov.strata.navigation.screen.PlainActivityScreenFactory",
                    "io.github.nakulov.strata.navigation.screen.PlainActivityScreenFactory\$*",
                )
            }
        }
    }
}
