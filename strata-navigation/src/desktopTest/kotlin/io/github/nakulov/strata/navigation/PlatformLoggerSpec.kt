package io.github.nakulov.strata.navigation

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.excludeRecords
import io.mockk.mockk
import io.mockk.verifySequence
import java.io.PrintStream

private const val WARNING = "предупреждение"

class PlatformLoggerSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Gradle сбрасывает System.err в начале теста — flush не запись лога.
    val stream = mockk<PrintStream>(relaxUnitFun = true) {
        excludeRecords { this@mockk.flush() }
    }

    given(name = "лог потока") {
        `when` {
            createStreamLogger(stream).warn(WARNING)
            then {
                verifySequence { stream.println(WARNING) }
            }
        }
    }
    given(name = "лог платформы") {
        val systemErr = System.err
        System.setErr(stream)
        `when` {
            createPlatformLogger().warn(WARNING)
            System.setErr(systemErr)
            then {
                verifySequence { stream.println(WARNING) }
            }
        }
    }
})
