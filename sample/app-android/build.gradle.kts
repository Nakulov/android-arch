plugins {
    alias(libs.plugins.strata.sample.android)
}

dependencies {
    implementation(projects.strataCore)
    implementation(libs.androidx.activity.compose)
    implementation(libs.compose.foundation)
}
