plugins {
    alias(libs.plugins.strata.sample.library)
    alias(libs.plugins.strata.serialization)
    alias(libs.plugins.strata.generated)
    alias(libs.plugins.strata.dagger)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // CheckoutContract нужен графу приложения: его отдаёт созданный CreateCheckoutContractBindings.
            api(projects.sample.dagger.checkoutApi)
            implementation(projects.strataNavigation)
        }
        getByName(/* name = */ "desktopTest").dependencies {
            implementation(libs.kotestkit.serialization)
            implementation(libs.kotlinx.serialization.json)
        }
    }
}

// Порог — замер (KT-TEST-7): поднимается, не снижается. Поля CheckoutRoute прочитает экран оформления.
standards {
    coverageMinBound = 71
}
