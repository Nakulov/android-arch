plugins {
    id(/* id = */ "org.jetbrains.kotlin.jvm")
    id(/* id = */ "io.github.nakulov.strata.dagger.app")
    application
}

kotlin {
    jvmToolchain(jdkVersion = 17)
}

application {
    mainClass = "user.app.MainKt"
}

// Третий модуль экранов: тест подключает его, не трогая код приложения.
val withProfile: Provider<String> = providers.gradleProperty(/* propertyName = */ "withProfile")

dependencies {
    implementation(project(path = ":home"))
    implementation(project(path = ":search"))
    // Только контракт: сам модуль history приложение не подключает.
    implementation(project(path = ":history-api"))
    if (withProfile.isPresent) {
        implementation(project(path = ":profile"))
    }
}
