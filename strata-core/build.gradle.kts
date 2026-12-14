plugins {
    alias(libs.plugins.strata.library)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(libs.kotlinx.coroutines.core)
            api(libs.kotlinx.serialization.core)
        }
        commonTest.dependencies {
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}

// Порог — замер (KT-TEST-7): поднимается, не снижается.
standards {
    coverageMinBound = 100
}

kover {
    reports {
        filters {
            excludes {
                // Обёртка системного вызова без логики — тест проверял бы JDK/Android.
                // Появилась логика — исключение снимается, нужен тест.
                classes(
                    "io.github.nakulov.strata.core.log.StderrLogger",
                    "io.github.nakulov.strata.core.log.AndroidLogger",
                )
            }
        }
    }
}
