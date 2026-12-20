plugins {
    alias(libs.plugins.strata.sample.android)
    alias(libs.plugins.strata.serialization)
}

dependencies {
    implementation(projects.strataCore)
    implementation(projects.strataNavigation)
    implementation(projects.strataNavigationMaterial3)
    implementation(projects.strataScreen)
    implementation(projects.strataNavigationAdaptive)
    implementation(projects.sample.counter)
    implementation(projects.sample.listDetail)
    implementation(projects.sample.sheet)
    implementation(projects.sample.tabs)
    implementation(projects.sample.wizard)
    implementation(projects.sample.picker)
    implementation(projects.sample.palette)
    implementation(projects.sample.payment)
    implementation(projects.sample.session)
    implementation(libs.androidx.activity.compose)
    implementation(libs.compose.foundation)
}
