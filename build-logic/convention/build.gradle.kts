plugins {
    `kotlin-dsl`
}

dependencies {
    // Скрипты подключают плагины по id без версии: классы и версии даёт build-logic, а не корень сборки.
    implementation(libs.plugins.kotlin.multiplatform.toMarker())
    implementation(libs.plugins.kotlin.jvm.toMarker())
    implementation(libs.plugins.kotlin.compose.toMarker())
    implementation(libs.plugins.kotlin.serialization.toMarker())
    implementation(libs.plugins.android.kotlin.multiplatform.library.toMarker())
    implementation(libs.plugins.android.application.toMarker())
    implementation(libs.plugins.compose.multiplatform.toMarker())
    implementation(libs.plugins.standards.kotlin.toMarker())
    // detekt применяет standards.kotlin; класс DetektExtension нужен для `detekt { }` в скриптах.
    implementation(libs.detekt.gradle.plugin)
}

gradlePlugin {
    plugins {
        register(/* name = */ "strataLibrary") {
            id = libs.plugins.strata.library.get()
                .pluginId
            implementationClass = "io.github.nakulov.strata.buildlogic.StrataLibraryPlugin"
        }
        register(/* name = */ "strataCompose") {
            id = libs.plugins.strata.compose.get()
                .pluginId
            implementationClass = "io.github.nakulov.strata.buildlogic.StrataComposePlugin"
        }
        register(/* name = */ "strataSerialization") {
            id = libs.plugins.strata.serialization.get()
                .pluginId
            implementationClass = "io.github.nakulov.strata.buildlogic.StrataSerializationPlugin"
        }
        register(/* name = */ "strataSampleAndroid") {
            id = libs.plugins.strata.sample.android.get()
                .pluginId
            implementationClass = "io.github.nakulov.strata.buildlogic.StrataSampleAndroidPlugin"
        }
        register(/* name = */ "strataSampleDesktop") {
            id = libs.plugins.strata.sample.desktop.get()
                .pluginId
            implementationClass = "io.github.nakulov.strata.buildlogic.StrataSampleDesktopPlugin"
        }
    }
}

// Маркер `<id>:<id>.gradle.plugin` — артефакт, по которому Gradle находит плагин по id.
fun Provider<PluginDependency>.toMarker(): Provider<String> = map { plugin ->
    "${plugin.pluginId}:${plugin.pluginId}.gradle.plugin:${plugin.version.requiredVersion}"
}
