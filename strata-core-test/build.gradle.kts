plugins {
    alias(libs.plugins.strata.library)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(projects.strataCore)
            api(libs.kotlinx.coroutines.test)
        }
    }
}

// Порог — замер (KT-TEST-7): поднимается, не снижается.
standards {
    coverageMinBound = 100
}
