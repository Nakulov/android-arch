package io.github.nakulov.strata.dagger.gradle

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.dagger.gradle.fixture.configureModule
import io.kotest.core.spec.style.BehaviorSpec

class StrataDaggerAppPluginSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "приложение: ${case.arg1}, плагин Strata первый: ${case.arg2}" },
        case(
            arg1 = "Kotlin Multiplatform",
            arg2 = false,
            arg3 = makeMultiplatformSetup(),
            arg4 = makeMultiplatformApp(),
        ),
        case(
            arg1 = "Android",
            arg2 = false,
            arg3 = makeAndroidAppSetup(),
            arg4 = makeAndroidApp(),
        ),
        case(
            arg1 = "Kotlin JVM",
            arg2 = false,
            arg3 = makeJvmSetup(),
            arg4 = makeJvmApp(),
        ),
        case(
            arg1 = "Kotlin Multiplatform",
            arg2 = true,
            arg3 = makeMultiplatformSetup(),
            arg4 = makeMultiplatformApp(),
        ),
        case(
            arg1 = "Android",
            arg2 = true,
            arg3 = makeAndroidAppSetup(),
            arg4 = makeAndroidApp(),
        ),
        case(
            arg1 = "Kotlin JVM",
            arg2 = true,
            arg3 = makeJvmSetup(),
            arg4 = makeJvmApp(),
        ),
    ) { _, isPluginFirst, setup, expected ->
        shouldReturnTest(expected, options = TestOptions(name = "видит зависимости зависимостей")) {
            configureModule(
                APP_PLUGIN,
                isPluginFirst,
                setup,
            )
        }
    }
})
