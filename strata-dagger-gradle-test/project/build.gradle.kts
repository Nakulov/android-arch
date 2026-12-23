import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

plugins {
    alias(libs.plugins.kotlin.multiplatform) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    id(/* id = */ "io.github.nakulov.strata.dagger") apply false
}

// Общее для всех модулей: свои скрипты показывают только то, что проверяют тесты.
subprojects {
    pluginManager.withPlugin(/* id = */ "org.jetbrains.kotlin.multiplatform") {
        extensions.configure<KotlinMultiplatformExtension> {
            jvmToolchain(jdkVersion = 17)
            jvm(name = "desktop")
        }
    }
}
