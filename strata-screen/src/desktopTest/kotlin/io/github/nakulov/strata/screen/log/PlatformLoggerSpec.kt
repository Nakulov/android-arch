package io.github.nakulov.strata.screen.log

import io.github.nakulov.kotestkit.shouldReturnTest
import io.kotest.core.spec.style.BehaviorSpec

class PlatformLoggerSpec : BehaviorSpec({
    shouldReturnTest(expected = StderrLogger::class) {
        createPlatformLogger()::class
    }
})
