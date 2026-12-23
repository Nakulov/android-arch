package io.github.nakulov.strata.dagger.gradle

import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import com.android.build.api.dsl.LibraryExtension
import io.github.nakulov.strata.dagger.gradle.fixture.ConfiguredModule
import org.gradle.api.Project
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

const val MODULE_PLUGIN = "io.github.nakulov.strata.dagger"
const val NO_KOTLIN_MESSAGE =
    "Плагин io.github.nakulov.strata.dagger работает в модуле с Kotlin: подключи Kotlin Multiplatform, Android или " +
        "Kotlin JVM. Модуль: :"
const val COMPILE_SDK = 36
const val MIN_SDK = 24

fun makeMultiplatformSetup(): (Project) -> Unit {
    return { project ->
        project.pluginManager
            .apply(/* pluginId = */ "org.jetbrains.kotlin.multiplatform")
        project.pluginManager
            .apply(/* pluginId = */ "com.android.kotlin.multiplatform.library")
        val kotlin = project.extensions
            .getByType(KotlinMultiplatformExtension::class.java)
        kotlin.jvm(name = "desktop")
        kotlin.targets
            .withType(KotlinMultiplatformAndroidLibraryTarget::class.java)
            .configureEach { target ->
                target.namespace = "search"
                target.compileSdk = COMPILE_SDK
                target.minSdk = MIN_SDK
                target.withHostTest { }
            }
    }
}

// Dagger работает только на JVM: к цели JS плагин ничего не подключает.
fun makeDesktopAndJsSetup(): (Project) -> Unit {
    return { project ->
        project.pluginManager
            .apply(/* pluginId = */ "org.jetbrains.kotlin.multiplatform")
        val kotlin = project.extensions
            .getByType(KotlinMultiplatformExtension::class.java)
        kotlin.jvm(name = "desktop")
        kotlin.js { nodejs() }
    }
}

fun makeAndroidLibrarySetup(): (Project) -> Unit {
    return { project ->
        project.pluginManager
            .apply(/* pluginId = */ "com.android.library")
        val android = project.extensions
            .getByType(LibraryExtension::class.java)
        android.namespace = "search"
        android.compileSdk = COMPILE_SDK
    }
}

fun makeAndroidAppSetup(): (Project) -> Unit {
    return { project ->
        project.pluginManager
            .apply(/* pluginId = */ "com.android.application")
        val android = project.extensions
            .getByType(ApplicationExtension::class.java)
        android.namespace = "search"
        android.compileSdk = COMPILE_SDK
    }
}

fun makeJvmSetup(): (Project) -> Unit {
    return { project ->
        project.pluginManager
            .apply(/* pluginId = */ "org.jetbrains.kotlin.jvm")
    }
}

fun makeNoKotlinSetup(): (Project) -> Unit {
    return { project ->
        project.pluginManager
            .apply(/* pluginId = */ "java")
    }
}

internal fun makeMultiplatformModule(): ConfiguredModule {
    return ConfiguredModule(
        library = listOf(element = "commonMainImplementation"),
        processor = listOf(
            "kspAndroid",
            "kspAndroidHostTest",
            "kspDesktop",
            "kspDesktopTest",
        ),
    )
}

internal fun makeDesktopModule(): ConfiguredModule {
    return ConfiguredModule(
        library = listOf(element = "commonMainImplementation"),
        processor = listOf("kspDesktop", "kspDesktopTest"),
    )
}

internal fun makeAndroidModule(): ConfiguredModule {
    return ConfiguredModule(
        library = listOf(element = "implementation"),
        processor = listOf(
            "ksp",
            "kspAndroidTest",
            "kspTest",
        ),
    )
}

internal fun makeJvmModule(): ConfiguredModule {
    return ConfiguredModule(
        library = listOf(element = "implementation"),
        processor = listOf("ksp", "kspTest"),
    )
}
