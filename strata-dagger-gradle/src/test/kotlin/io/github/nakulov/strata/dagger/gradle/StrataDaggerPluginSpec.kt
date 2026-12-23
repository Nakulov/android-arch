package io.github.nakulov.strata.dagger.gradle

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.dagger.gradle.fixture.configureModule
import io.github.nakulov.strata.dagger.gradle.fixture.findConfigurationError
import io.kotest.core.spec.style.BehaviorSpec

class StrataDaggerPluginSpec : BehaviorSpec({
    shouldReturnTest(
        expected = makeJvmModule(),
        options = TestOptions(name = "Kotlin JVM: подключает библиотеку и процессор"),
    ) {
        configureModule(MODULE_PLUGIN, makeJvmSetup())
    }

    shouldReturnTest(expected = NO_KOTLIN_MESSAGE, options = TestOptions(name = "модуль без Kotlin — ошибка")) {
        findConfigurationError(MODULE_PLUGIN, makeNoKotlinSetup())
    }
})
