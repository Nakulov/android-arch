package io.github.nakulov.strata.dagger.gradle

import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import com.android.build.api.dsl.LibraryExtension
import io.github.nakulov.strata.dagger.gradle.fixture.ConfiguredModule
import org.gradle.api.Project
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

const val MODULE_PLUGIN = "io.github.nakulov.strata.dagger"
const val APP_PLUGIN = "io.github.nakulov.strata.dagger.app"
const val NO_KOTLIN_MESSAGE =
    "Плагин io.github.nakulov.strata.dagger работает в модуле с Kotlin: подключи Kotlin Multiplatform, Android или " +
        "Kotlin JVM. Модуль: :"
const val ANDROID_HOST_TEST_CLASSPATH = "androidHostTestCompileClasspath"
const val DESKTOP_TEST_CLASSPATH = "desktopTestCompileClasspath"
const val DEBUG_ANDROID_TEST_CLASSPATH = "debugAndroidTestCompileClasspath"
const val DEBUG_UNIT_TEST_CLASSPATH = "debugUnitTestCompileClasspath"
const val JVM_TEST_CLASSPATH = "testCompileClasspath"
private const val COMPILE_SDK = 36
private const val MIN_SDK = 24
private const val MULTIPLATFORM_PLUGIN = "org.jetbrains.kotlin.multiplatform"
private const val DESKTOP_TARGET = "desktop"
private const val NAMESPACE = "search"
private const val MULTIPLATFORM_LIBRARY = "commonMainImplementation"
private const val DESKTOP_PROCESSOR = "kspDesktop"
private const val DESKTOP_TEST_PROCESSOR = "kspDesktopTest"
private const val LIBRARY = "implementation"
private const val PROCESSOR = "ksp"
private const val TEST_PROCESSOR = "kspTest"
private const val DESKTOP_PROCESSOR_TASK = "kspKotlinDesktop"
private const val DEBUG_PROCESSOR_TASK = "kspDebugKotlin"
private const val RELEASE_PROCESSOR_TASK = "kspReleaseKotlin"

fun makeMultiplatformSetup(): (Project) -> Unit {
    return { project ->
        project.pluginManager
            .apply(MULTIPLATFORM_PLUGIN)
        project.pluginManager
            .apply(/* pluginId = */ "com.android.kotlin.multiplatform.library")
        val kotlin = project.extensions
            .getByType(KotlinMultiplatformExtension::class.java)
        kotlin.jvm(DESKTOP_TARGET)
        kotlin.targets
            .withType(KotlinMultiplatformAndroidLibraryTarget::class.java)
            .configureEach { target ->
                target.namespace = NAMESPACE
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
            .apply(MULTIPLATFORM_PLUGIN)
        val kotlin = project.extensions
            .getByType(KotlinMultiplatformExtension::class.java)
        kotlin.jvm(DESKTOP_TARGET)
        kotlin.js { nodejs() }
    }
}

// В имени компиляции нет слова Test, но она не основная: для плагина это тест.
fun makeIntegrationSetup(): (Project) -> Unit {
    return { project ->
        project.pluginManager
            .apply(MULTIPLATFORM_PLUGIN)
        val kotlin = project.extensions
            .getByType(KotlinMultiplatformExtension::class.java)
        kotlin.jvm(DESKTOP_TARGET)
            .compilations
            .create(/* name = */ "integration")
    }
}

fun makeAndroidLibrarySetup(): (Project) -> Unit {
    return { project ->
        project.pluginManager
            .apply(/* pluginId = */ "com.android.library")
        val android = project.extensions
            .getByType(LibraryExtension::class.java)
        android.namespace = NAMESPACE
        android.compileSdk = COMPILE_SDK
    }
}

fun makeAndroidAppSetup(): (Project) -> Unit {
    return { project ->
        project.pluginManager
            .apply(/* pluginId = */ "com.android.application")
        val android = project.extensions
            .getByType(ApplicationExtension::class.java)
        android.namespace = NAMESPACE
        android.compileSdk = COMPILE_SDK
    }
}

// Слово Test есть в имени типа сборки, но это основной код приложения.
fun makeLoadTestSetup(): (Project) -> Unit {
    return { project ->
        makeAndroidAppSetup()(project)
        project.extensions
            .getByType(ApplicationExtension::class.java)
            .buildTypes
            .create(/* name = */ "loadTest")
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
        library = listOf(MULTIPLATFORM_LIBRARY),
        processor = listOf(
            "kspAndroid",
            "kspAndroidHostTest",
            DESKTOP_PROCESSOR,
            DESKTOP_TEST_PROCESSOR,
        ),
        wideClasspaths = listOf(ANDROID_HOST_TEST_CLASSPATH, DESKTOP_TEST_CLASSPATH),
        notAppTasks = listOf("kspAndroidMain", DESKTOP_PROCESSOR_TASK),
    )
}

internal fun makeDesktopModule(): ConfiguredModule {
    return ConfiguredModule(
        library = listOf(MULTIPLATFORM_LIBRARY),
        processor = listOf(DESKTOP_PROCESSOR, DESKTOP_TEST_PROCESSOR),
        wideClasspaths = listOf(DESKTOP_TEST_CLASSPATH),
        notAppTasks = listOf(DESKTOP_PROCESSOR_TASK),
    )
}

internal fun makeIntegrationModule(): ConfiguredModule {
    return makeDesktopModule().copy(
        processor = listOf(
            DESKTOP_PROCESSOR,
            "kspDesktopIntegration",
            DESKTOP_TEST_PROCESSOR,
        ),
        wideClasspaths = listOf("desktopIntegrationCompileClasspath", DESKTOP_TEST_CLASSPATH),
    )
}

internal fun makeAndroidModule(): ConfiguredModule {
    return ConfiguredModule(
        library = listOf(LIBRARY),
        processor = listOf(
            PROCESSOR,
            "kspAndroidTest",
            TEST_PROCESSOR,
        ),
        wideClasspaths = listOf(DEBUG_ANDROID_TEST_CLASSPATH, DEBUG_UNIT_TEST_CLASSPATH),
        notAppTasks = listOf(DEBUG_PROCESSOR_TASK, RELEASE_PROCESSOR_TASK),
    )
}

internal fun makeLoadTestModule(): ConfiguredModule {
    return makeAndroidModule().copy(
        notAppTasks = listOf(
            DEBUG_PROCESSOR_TASK,
            "kspLoadTestKotlin",
            RELEASE_PROCESSOR_TASK,
        ),
    )
}

internal fun makeJvmModule(): ConfiguredModule {
    return ConfiguredModule(
        library = listOf(LIBRARY),
        processor = listOf(PROCESSOR, TEST_PROCESSOR),
        wideClasspaths = listOf(JVM_TEST_CLASSPATH),
        notAppTasks = listOf(element = "kspKotlin"),
    )
}
