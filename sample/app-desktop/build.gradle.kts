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
