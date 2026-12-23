package io.github.nakulov.strata.dagger.gradle

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.dagger.gradle.fixture.configureModule
import io.github.nakulov.strata.dagger.gradle.fixture.findConfigurationError
import io.kotest.core.spec.style.BehaviorSpec

class StrataDaggerPluginSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "модуль экранов: ${case.arg1}" },
        case(
            arg1 = "Kotlin Multiplatform",
            arg2 = makeMultiplatformSetup(),
            arg3 = makeMultiplatformModule(),
        ),
        case(
            arg1 = "Kotlin Multiplatform без Android и с JS",
            arg2 = makeDesktopAndJsSetup(),
            arg3 = makeDesktopModule(),
        ),
        case(
            arg1 = "библиотека Android",
            arg2 = makeAndroidLibrarySetup(),
            arg3 = makeAndroidModule(),
        ),
        case(
            arg1 = "приложение Android",
            arg2 = makeAndroidAppSetup(),
            arg3 = makeAndroidModule(),
        ),
        case(
            arg1 = "Kotlin JVM",
            arg2 = makeJvmSetup(),
            arg3 = makeJvmModule(),
        ),
    ) { _, setup, expected ->
        shouldReturnTest(expected, options = TestOptions(name = "подключает библиотеку и процессор")) {
            configureModule(MODULE_PLUGIN, setup)
        }
    }

    shouldReturnTest(expected = NO_KOTLIN_MESSAGE, options = TestOptions(name = "модуль без Kotlin — ошибка")) {
        findConfigurationError(MODULE_PLUGIN, makeNoKotlinSetup())
    }
})
