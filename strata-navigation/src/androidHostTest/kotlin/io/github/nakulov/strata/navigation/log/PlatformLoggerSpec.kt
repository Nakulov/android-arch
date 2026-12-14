package io.github.nakulov.strata.navigation.log

import io.github.nakulov.kotestkit.shouldReturnTest
import io.kotest.core.spec.style.BehaviorSpec

class PlatformLoggerSpec : BehaviorSpec({
    shouldReturnTest(expected = AndroidLogger::class) {
        createPlatformLogger()::class
    }
})
