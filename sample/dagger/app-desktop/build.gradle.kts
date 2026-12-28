plugins {
    alias(libs.plugins.strata.sample.desktop)
    alias(libs.plugins.strata.generated)
    alias(libs.plugins.strata.dagger.app)
}

dependencies {
    implementation(projects.strataNavigation)
    implementation(projects.sample.dagger.catalog)
    implementation(projects.sample.dagger.checkout)
    implementation(projects.sample.dagger.home)
    implementation(projects.sample.dagger.orders)
    implementation(projects.sample.dagger.orderStorage)
    implementation(projects.sample.dagger.payment)
    implementation(projects.sample.dagger.paymentApi)
    implementation(projects.sample.dagger.products)
    implementation(compose.desktop.currentOs)
    implementation(libs.kotlinx.coroutines.swing)
    testImplementation(libs.compose.ui.test)
    testImplementation(libs.mockk)
}

compose.desktop {
    application {
        mainClass = "io.github.nakulov.strata.sample.dagger.app.desktop.MainKt"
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
                // Точка входа: application { } держит поток до закрытия окна, в тестах её не вызвать.
                classes(
                    "io.github.nakulov.strata.sample.dagger.app.desktop.MainKt",
                    "io.github.nakulov.strata.sample.dagger.app.desktop.MainKt\$*",
                    "io.github.nakulov.strata.sample.dagger.app.desktop.ComposableSingletons\$MainKt",
                )
            }
        }
    }
}
