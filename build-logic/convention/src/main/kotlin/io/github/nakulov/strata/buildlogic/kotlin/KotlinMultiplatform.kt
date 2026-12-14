package io.github.nakulov.strata.buildlogic.kotlin

import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import io.github.nakulov.strata.buildlogic.config.StrataBuild
import io.github.nakulov.strata.buildlogic.config.createNamespace
import io.github.nakulov.strata.buildlogic.config.libs
import org.gradle.api.Project
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

private const val DESKTOP_TARGET = "desktop"
private const val COMMON_TEST = "commonTest"
private const val KOTESTKIT = "kotestkit"
private const val MOCKK = "mockk"

internal fun Project.configureKotlinMultiplatform() {
    val kotestkit = libs.findLibrary(KOTESTKIT)
        .get()
    val mockk = libs.findLibrary(MOCKK)
        .get()
    extensions.configure<KotlinMultiplatformExtension> {
        jvmToolchain(StrataBuild.JVM_VERSION)
        jvm(DESKTOP_TARGET)
        extensions.configure<KotlinMultiplatformAndroidLibraryTarget> {
            namespace = createNamespace()
            compileSdk {
                version = release(StrataBuild.ANDROID_COMPILE_SDK) {
                    minorApiLevel = StrataBuild.ANDROID_COMPILE_SDK_MINOR
                }
            }
            minSdk = StrataBuild.ANDROID_MIN_SDK
            // commonTest идёт и на Android JVM: код androidMain выполняется в тестах и входит в порог покрытия.
            withHostTest {
                // Неподменённый вызов Android API в тесте падает: заглушка — только явная (mockkStatic).
                isReturnDefaultValues = false
            }
        }
        sourceSets.getByName(COMMON_TEST)
            .dependencies {
                implementation(kotestkit)
                implementation(mockk)
            }
    }
    // Kotest — на JUnit Platform: и тесты desktop, и host-тесты Android.
    tasks.withType<Test>()
        .configureEach {
            useJUnitPlatform()
        }
}
