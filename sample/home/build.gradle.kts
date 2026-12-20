plugins {
    alias(libs.plugins.strata.sample.library)
    alias(libs.plugins.strata.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // ScreenFactory и Route — в API модуля: приложение кладёт фабрики в свой Screens и даёт маршруты пунктов.
            api(projects.strataNavigation)
            implementation(projects.strataCore)
            implementation(projects.strataScreen)
        }
        getByName(/* name = */ "desktopTest").dependencies {
            implementation(projects.strataCoreTest)
            implementation(projects.strataNavigationTest)
            implementation(libs.kotestkit.serialization)
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.kotlinx.serialization.json)
        }
    }
}

// Порог — замер (KT-TEST-7): поднимается, не снижается.
standards {
    coverageMinBound = 100
}
