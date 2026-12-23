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
        nameFn = { case -> "модуль экранов: ${case.arg1}, плагин Strata первый: ${case.arg2}" },
        case(
            arg1 = "Kotlin Multiplatform",
            arg2 = false,
            arg3 = makeMultiplatformSetup(),
            arg4 = makeMultiplatformModule(),
        ),
        case(
            arg1 = "Kotlin Multiplatform без Android и с JS",
            arg2 = false,
            arg3 = makeDesktopAndJsSetup(),
            arg4 = makeDesktopModule(),
        ),
        case(
            arg1 = "Kotlin Multiplatform со своей компиляцией тестов",
            arg2 = false,
            arg3 = makeIntegrationSetup(),
            arg4 = makeIntegrationModule(),
        ),
        case(
            arg1 = "библиотека Android",
            arg2 = false,
            arg3 = makeAndroidLibrarySetup(),
            arg4 = makeAndroidModule(),
        ),
        case(
            arg1 = "приложение Android",
            arg2 = false,
            arg3 = makeAndroidAppSetup(),
            arg4 = makeAndroidModule(),
        ),
        case(
            arg1 = "приложение Android с типом сборки loadTest",
            arg2 = false,
            arg3 = makeLoadTestSetup(),
            arg4 = makeLoadTestModule(),
        ),
        case(
            arg1 = "Kotlin JVM",
            arg2 = false,
            arg3 = makeJvmSetup(),
            arg4 = makeJvmModule(),
        ),
        case(
            arg1 = "Kotlin Multiplatform",
            arg2 = true,
            arg3 = makeMultiplatformSetup(),
            arg4 = makeMultiplatformModule(),
        ),
        case(
            arg1 = "приложение Android",
            arg2 = true,
            arg3 = makeAndroidAppSetup(),
            arg4 = makeAndroidModule(),
        ),
        case(
            arg1 = "Kotlin JVM",
            arg2 = true,
            arg3 = makeJvmSetup(),
            arg4 = makeJvmModule(),
        ),
    ) { _, isPluginFirst, setup, expected ->
        shouldReturnTest(expected, options = TestOptions(name = "подключает библиотеку и процессор")) {
            configureModule(
                MODULE_PLUGIN,
                isPluginFirst,
                setup,
            )
        }
    }

    shouldReturnTest(expected = NO_KOTLIN_MESSAGE, options = TestOptions(name = "модуль без Kotlin — ошибка")) {
        findConfigurationError(MODULE_PLUGIN, makeNoKotlinSetup())
    }
})
