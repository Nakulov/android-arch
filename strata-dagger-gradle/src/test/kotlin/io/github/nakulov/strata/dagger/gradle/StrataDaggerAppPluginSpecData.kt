package io.github.nakulov.strata.dagger.gradle

import io.github.nakulov.strata.dagger.gradle.fixture.ConfiguredModule

// Отличие от модуля экранов — основной код видит зависимости зависимостей, и @StrataApp в нём разрешён.
internal fun makeMultiplatformApp(): ConfiguredModule {
    return makeMultiplatformModule().copy(
        wideClasspaths = listOf(
            "androidCompileClasspath",
            ANDROID_HOST_TEST_CLASSPATH,
            "desktopCompileClasspath",
            DESKTOP_TEST_CLASSPATH,
        ),
        notAppTasks = emptyList(),
    )
}

internal fun makeAndroidApp(): ConfiguredModule {
    return makeAndroidModule().copy(
        wideClasspaths = listOf(
            DEBUG_ANDROID_TEST_CLASSPATH,
            "debugCompileClasspath",
            DEBUG_UNIT_TEST_CLASSPATH,
            "releaseCompileClasspath",
        ),
        notAppTasks = emptyList(),
    )
}

internal fun makeJvmApp(): ConfiguredModule {
    return makeJvmModule().copy(
        wideClasspaths = listOf("compileClasspath", JVM_TEST_CLASSPATH),
        notAppTasks = emptyList(),
    )
}
