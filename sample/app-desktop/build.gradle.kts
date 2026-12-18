plugins {
    alias(libs.plugins.strata.sample.desktop)
    alias(libs.plugins.strata.serialization)
}

dependencies {
    implementation(projects.strataCore)
    implementation(projects.strataNavigation)
    implementation(projects.strataNavigationMaterial3)
    implementation(projects.strataNavigationAdaptive)
    implementation(projects.sample.listDetail)
    implementation(projects.sample.sheet)
    implementation(projects.sample.tabs)
    implementation(projects.sample.wizard)
    implementation(projects.sample.picker)
    implementation(projects.sample.palette)
    implementation(projects.sample.windows)
    implementation(compose.desktop.currentOs)
    implementation(libs.kotlinx.coroutines.swing)
    implementation(libs.compose.foundation)
    testImplementation(libs.kotestkit.serialization)
    testImplementation(libs.kotlinx.serialization.json)
    testImplementation(libs.compose.ui.test)
    testImplementation(libs.mockk)
}

compose.desktop {
    application {
        mainClass = "io.github.nakulov.strata.sample.app.desktop.MainKt"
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
                    "io.github.nakulov.strata.sample.app.desktop.MainKt",
                    "io.github.nakulov.strata.sample.app.desktop.MainKt\$*",
                    "io.github.nakulov.strata.sample.app.desktop.ComposableSingletons\$MainKt",
                )
            }
        }
    }
}
