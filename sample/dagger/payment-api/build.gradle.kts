plugins {
    alias(libs.plugins.strata.sample.library)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // Navigator — параметр PaymentOpener: вызывающий видит его через api этого модуля.
            api(projects.strataNavigation)
        }
    }
}

// Порог — замер (KT-TEST-7): в модуле только интерфейс, спек нет.
standards {
    coverageMinBound = 0
}
