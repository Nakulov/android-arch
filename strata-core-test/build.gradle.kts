plugins {
    alias(libs.plugins.strata.library)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(projects.strataCore)
            api(libs.kotlinx.coroutines.test)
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
