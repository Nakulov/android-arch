plugins {
    alias(libs.plugins.strata.sample.library)
    alias(libs.plugins.strata.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // ScreenFactory, Route и NavigationResult — в API модуля: приложение кладёт фабрики в свой Screens.
            api(projects.strataNavigation)
            implementation(projects.strataCore)
            implementation(projects.strataScreen)
        }
        getByName(/* name = */ "desktopTest").dependencies {
            implementation(projects.strataCoreTest)
            implementation(projects.strataScreenTest)
            implementation(projects.strataNavigationTest)
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}

// Порог — замер (KT-TEST-7): поднимается каждым блоком, не снижается.
standards {
    coverageMinBound = 87
}
