import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

plugins {
    alias(libs.plugins.kotlin.multiplatform) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.android.kotlin.multiplatform.library) apply false
    alias(libs.plugins.android.application) apply false
    id(/* id = */ "io.github.nakulov.strata.dagger") apply false
}

// Общее для всех модулей: свои скрипты показывают только то, что проверяют тесты.
subprojects {
    pluginManager.withPlugin(/* id = */ "com.android.kotlin.multiplatform.library") {
        extensions.configure<KotlinMultiplatformExtension> {
            jvmToolchain(jdkVersion = 17)
            jvm(name = "desktop")
            targets.withType<KotlinMultiplatformAndroidLibraryTarget>()
                .configureEach {
                    val packageName = project.name
                        .replace(oldChar = '-', newChar = '.')
                    namespace = "user.$packageName"
                    compileSdk {
                        version = release(version = 37) { minorApiLevel = 1 }
                    }
                    minSdk = 24
                }
        }
    }
}
