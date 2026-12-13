plugins {
    alias(libs.plugins.strata.sample.android)
    alias(libs.plugins.kotlin.serialization)
}

dependencies {
    implementation(projects.strataCore)
    implementation(projects.strataNavigation)
    implementation(libs.androidx.activity.compose)
    implementation(libs.compose.foundation)
}
