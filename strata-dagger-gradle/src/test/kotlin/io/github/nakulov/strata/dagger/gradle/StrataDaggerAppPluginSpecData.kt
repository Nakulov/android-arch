package io.github.nakulov.strata.dagger.gradle

import io.github.nakulov.strata.dagger.gradle.fixture.ConfiguredModule

// Отличие от модуля экранов — основной код видит зависимости зависимостей, и @StrataApp в нём разрешён.
internal fun makeMultiplatformApp(): ConfiguredModule {
    return makeMultiplatformModule().copy(
        wideClasspaths = listOf(
            "androidCompileClasspath",
            "androidHostTestCompileClasspath",
            "desktopCompileClasspath",
            "desktopTestCompileClasspath",
        ),
        notAppTasks = emptyList(),
    )
}

internal fun makeAndroidApp(): ConfiguredModule {
    return makeAndroidModule().copy(
        wideClasspaths = listOf(
            "debugAndroidTestCompileClasspath",
            "debugCompileClasspath",
            "debugUnitTestCompileClasspath",
            "releaseCompileClasspath",
        ),
        notAppTasks = emptyList(),
    )
}

internal fun makeJvmApp(): ConfiguredModule {
    return makeJvmModule().copy(
        wideClasspaths = listOf("compileClasspath", "testCompileClasspath"),
        notAppTasks = emptyList(),
    )
}
