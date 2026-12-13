plugins {
    alias(libs.plugins.strata.library)
    // Тесты объявляют экраны (@Composable-лямбды) и маршруты (@Serializable).
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(projects.strataNavigation)
        }
        commonTest.dependencies {
            implementation(libs.mockk)
        }
    }
}

// Тестовые source set'ы KMP (`commonTest`, `desktopTest`) не попадают под маску `**/test/**` стандарта.
detekt {
    config.from(rootProject.file("detekt-project.yml"))
}

// Порог — замер (KT-TEST-7): поднимается, не снижается.
standards {
    coverageMinBound = 100
}
