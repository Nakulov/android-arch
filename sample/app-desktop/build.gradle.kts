plugins {
    alias(libs.plugins.strata.sample.desktop)
    alias(libs.plugins.kotlin.serialization)
}

dependencies {
    implementation(projects.strataCore)
    implementation(projects.strataNavigation)
    implementation(compose.desktop.currentOs)
    implementation(libs.compose.foundation)
    testImplementation(libs.kotestkit)
    testImplementation(libs.kotestkit.serialization)
    testImplementation(libs.kotlinx.serialization.json)
    testImplementation(libs.compose.ui.test)
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
}

// Исключение для имён @Composable (DemoScreen, DemoApp) — общее для проекта, задача 1.
detekt {
    config.from(rootProject.file("detekt-project.yml"))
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
