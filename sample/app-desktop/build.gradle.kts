plugins {
    alias(libs.plugins.strata.sample.desktop)
}

dependencies {
    implementation(projects.strataCore)
    implementation(compose.desktop.currentOs)
    implementation(libs.compose.foundation)
}

compose.desktop {
    application {
        mainClass = "io.github.nakulov.strata.sample.app.desktop.MainKt"
    }
}

// Кроме точки входа кода нет: замерять нечего, порог — 100 (KT-TEST-7).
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
