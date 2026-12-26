plugins {
    // Без strata.sample.library: экранов в модуле нет, Compose ему не нужен.
    alias(libs.plugins.strata.multiplatform)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // OrderStorage — в сигнатуре модуля Dagger.
            api(projects.sample.dagger.orderStorageApi)
            implementation(libs.dagger)
        }
        getByName(/* name = */ "desktopTest").dependencies {
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}

// Порог — замер (KT-TEST-7): поднимается, не снижается.
standards {
    coverageMinBound = 100
}
