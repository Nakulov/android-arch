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
    // Типизированный каталог в скриптах (`libs.kotestkit`): приём опирается на сгенерированный класс Gradle
    // и может сломаться при обновлении Gradle — опечатка в имени библиотеки зато видна при компиляции build-logic.
    val catalogClasses = libs.javaClass
        .superclass
        .protectionDomain
        .codeSource
        .location
    implementation(files(catalogClasses))
}

gradlePlugin {
    plugins {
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
