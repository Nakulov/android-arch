plugins {
    alias(libs.plugins.strata.sample.android)
}

dependencies {
    implementation(projects.strataCore)
    implementation(projects.strataNavigation)
    implementation(projects.strataNavigationMaterial3)
    implementation(projects.strataScreen)
    implementation(projects.strataNavigationAdaptive)
    implementation(projects.sample.counter)
    implementation(projects.sample.home)
    implementation(projects.sample.listDetail)
    implementation(projects.sample.sheet)
    implementation(projects.sample.tabs)
    implementation(projects.sample.wizard)
    implementation(projects.sample.picker)
    implementation(projects.sample.palette)
    implementation(projects.sample.payment)
    implementation(projects.sample.session)
    implementation(libs.androidx.activity.compose)
}

// Порог — замер (KT-TEST-7): тестов в модуле нет.
standards {
    coverageMinBound = 0
}
