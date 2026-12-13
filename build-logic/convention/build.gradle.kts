plugins {
    `kotlin-dsl`
}

dependencies {
    // compileOnly: классы плагинов нужны для компиляции, а на classpath сборки их кладёт корень (apply false).
    compileOnly(libs.android.gradle.plugin)
    compileOnly(libs.kotlin.gradle.plugin)
    compileOnly(libs.detekt.gradle.plugin)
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
