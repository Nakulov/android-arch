plugins {
    alias(libs.plugins.strata.sample.android)
    alias(libs.plugins.strata.generated)
    alias(libs.plugins.strata.dagger.app)
}

android {
    buildTypes {
        // Релиз — как у пользователя: с R8. Своих правил нет: понадобились — их не хватает в библиотеке.
        release {
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile(/* name = */ "proguard-android-optimize.txt"))
            // Отладочный ключ: релиз ставится на устройство без своего хранилища ключей.
            signingConfig = signingConfigs.getByName(/* name = */ "debug")
        }
    }
}

dependencies {
    implementation(projects.strataNavigation)
    implementation(projects.strataScreen)
    implementation(projects.sample.dagger.catalog)
    implementation(projects.sample.dagger.checkout)
    implementation(projects.sample.dagger.home)
    implementation(projects.sample.dagger.launch)
    implementation(projects.sample.dagger.orders)
    implementation(projects.sample.dagger.orderStorage)
    implementation(projects.sample.dagger.payment)
    implementation(projects.sample.dagger.products)
    implementation(libs.androidx.activity.compose)
}

// Порог — замер (KT-TEST-7): тестов в модуле нет.
standards {
    coverageMinBound = 0
}
