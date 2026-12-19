plugins {
    alias(libs.plugins.strata.sample.library)
    alias(libs.plugins.strata.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // ScreenFactory и Route — в API модуля: приложение кладёт фабрики в свой Screens.
            api(projects.strataNavigation)
        }
        getByName(/* name = */ "desktopTest").dependencies {
            implementation(libs.kotestkit.serialization)
            implementation(libs.kotlinx.serialization.json)
        }
    }
}

// Порог — замер (KT-TEST-7): поднимается, не снижается.
standards {
    coverageMinBound = 100
}
