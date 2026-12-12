package io.github.nakulov.strata.buildlogic

import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import org.gradle.api.Project
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

private const val DESKTOP_TARGET = "desktop"
private const val COMMON_TEST = "commonTest"
private const val KOTESTKIT = "kotestkit"

internal fun Project.configureKotlinMultiplatform() {
    val kotestkit = libs.findLibrary(KOTESTKIT)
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
        }
        sourceSets.getByName(COMMON_TEST)
            .dependencies {
                implementation(kotestkit)
            }
    }
    // Android host-тесты выключены: тесты commonTest идут только на цели desktop, Kotest — на JUnit Platform.
    tasks.withType<Test>()
        .configureEach {
            useJUnitPlatform()
        }
}
