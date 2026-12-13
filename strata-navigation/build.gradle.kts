plugins {
    alias(libs.plugins.strata.library)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.kotlin.serialization)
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
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.lifecycle.viewmodel.savedstate)
            implementation(libs.lifecycle.viewmodel.navigation3)
            implementation(libs.savedstate)
        }
        commonTest.dependencies {
            implementation(libs.mockk)
            implementation(libs.kotestkit.serialization)
        }
        // UI-тесты Compose — только на десктопе: Android host-тестам нужен Robolectric.
        getByName(/* name = */ "desktopTest").dependencies {
            implementation(libs.compose.ui.test)
            implementation(libs.kotlinx.coroutines.test)
            implementation(compose.desktop.currentOs)
        }
    }
}

// Тестовые source set'ы KMP (`commonTest`, `desktopTest`) не попадают под маску `**/test/**` стандарта.
detekt {
    config.from(rootProject.file("detekt-project.yml"))
}

// Порог — замер (KT-TEST-7): поднимается каждым блоком, не снижается; в блоке 1 кода модуля нет.
standards {
    coverageMinBound = 96
}
