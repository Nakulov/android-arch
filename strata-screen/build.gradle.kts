import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget

plugins {
    alias(libs.plugins.strata.library)
    alias(libs.plugins.strata.compose)
    // Тесты сохраняют @Serializable-модель фичи и маршруты.
    alias(libs.plugins.strata.serialization)
}

kotlin {
    extensions.configure<KotlinMultiplatformAndroidLibraryTarget> {
        optimization {
            consumerKeepRules.publish = true
            consumerKeepRules.file(/* path = */ "consumer-rules.pro")
        }
    }
    sourceSets {
        commonMain.dependencies {
            api(projects.strataCore)
            api(projects.strataNavigation)
            api(libs.lifecycle.viewmodel.savedstate)
            api(libs.lifecycle.runtime.compose)
            api(libs.savedstate)
        }
        androidMain.dependencies {
            implementation(libs.androidx.startup.runtime)
            // StrataActivity наследует ComponentActivity: супертип публичного класса модуля нужен потребителю.
            api(libs.androidx.activity.compose)
        }
        commonTest.dependencies {
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.compose.foundation)
        }
        // UI-тесты Compose — только на десктопе: Android host-тестам нужен Robolectric.
        getByName(/* name = */ "desktopTest").dependencies {
            implementation(projects.strataNavigationTest)
            implementation(libs.compose.ui.test)
            implementation(compose.desktop.currentOs)
        }
    }
}

// Порог — замер (KT-TEST-7): поднимается каждым блоком, не снижается.
standards {
    coverageMinBound = 99
}

kover {
    reports {
        filters {
            excludes {
                // Склейка Android: @Composable берёт LocalActivity, в host-тестах без Activity его не вызвать;
                // логику проверяет ActivityHideReasonSourceSpec.
                classes(
                    "io.github.nakulov.strata.screen.visibility.RememberHideReasonSource_androidKt",
                    "io.github.nakulov.strata.screen.visibility.RememberHideReasonSource_androidKt\$*",
                )
                // Обёртка системного вызова без логики — тест проверял бы JDK/Android.
                // Появилась логика — исключение снимается, нужен тест.
                classes(
                    "io.github.nakulov.strata.screen.log.StderrLogger",
                    "io.github.nakulov.strata.screen.log.AndroidLogger",
                )
                // Точка входа Android: Activity создаёт система, onCreate и setContent в host-тестах без Robolectric
                // не вызвать. Порядок связки и видимость проверяет ActivityConnectionSpec,
                // закрытие — ActivityCloserSpec, приём результата хоста — HostResultEffectSpec.
                classes(
                    "io.github.nakulov.strata.screen.host.StrataActivity",
                    "io.github.nakulov.strata.screen.host.StrataActivity\$*",
                    "io.github.nakulov.strata.screen.host.ComponentActivityPort",
                    "io.github.nakulov.strata.screen.host.ComponentActivityPort\$*",
                )
                // Склейка с AppInitializer: счёт Activity создаёт androidx.startup; источник проверяет
                // ActivityHideReasonSourceSpec, регистрацию — StartedActivitiesInitializerSpec.
                classes("io.github.nakulov.strata.screen.visibility.CreateActivityHideReasonSourceKt")
            }
        }
    }
}
