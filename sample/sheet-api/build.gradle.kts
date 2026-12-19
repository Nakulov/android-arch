plugins {
    alias(libs.plugins.strata.sample.library)
    alias(libs.plugins.strata.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // Результат наследует базу навигации: вызывающий видит её через api этого модуля.
            api(projects.strataNavigation)
        }
        getByName(/* name = */ "desktopTest").dependencies {
            implementation(libs.kotestkit.serialization)
            implementation(libs.kotlinx.serialization.json)
        }
    }
}

// Порог — замер (KT-TEST-7): поднимается, не снижается. Не покрыт геттер count: тест образца читает поле напрямую,
// а тест только ради геттера ничего не проверяет.
standards {
    coverageMinBound = 75
}
