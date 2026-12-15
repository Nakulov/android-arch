plugins {
    alias(libs.plugins.strata.sample.library)
    alias(libs.plugins.strata.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // Контракт, вход и результат наследуют базы навигации: вызывающий видит их через api этого модуля.
            api(projects.strataNavigation)
        }
        getByName(/* name = */ "desktopTest").dependencies {
            implementation(libs.kotestkit.serialization)
            implementation(libs.kotlinx.serialization.json)
        }
    }
}

// Порог — замер: сериализатор sealed-родителя вызывает только Screens приложения (KT-TEST-7).
standards {
    coverageMinBound = 71
}
