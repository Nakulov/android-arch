package io.github.nakulov.strata.dagger.gradle

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.dagger.gradle.fixture.configureModule
import io.kotest.core.spec.style.BehaviorSpec

class StrataDaggerAppPluginSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "приложение: ${case.arg1}" },
        case(
            arg1 = "Kotlin Multiplatform",
            arg2 = makeMultiplatformSetup(),
            arg3 = makeMultiplatformApp(),
        ),
        case(
            arg1 = "Android",
            arg2 = makeAndroidAppSetup(),
            arg3 = makeAndroidApp(),
        ),
        case(
            arg1 = "Kotlin JVM",
            arg2 = makeJvmSetup(),
            arg3 = makeJvmApp(),
        ),
    ) { _, setup, expected ->
        shouldReturnTest(expected, options = TestOptions(name = "видит зависимости зависимостей")) {
            configureModule(APP_PLUGIN, setup)
        }
    }
})
