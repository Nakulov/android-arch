package io.github.nakulov.strata.navigation.log

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.excludeRecords
import io.mockk.mockk
import io.mockk.verifySequence
import java.io.PrintStream

private const val WARNING = "предупреждение"

// Единственный тест с подменой System.err: дальше код и тесты работают с StrataNavigationLogger.
class StderrLoggerSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Gradle сбрасывает System.err в начале теста — flush не запись лога.
    val stream = mockk<PrintStream>(relaxUnitFun = true) {
        excludeRecords { this@mockk.flush() }
    }

    given(name = "лог в System.err") {
        val systemErr = System.err
        System.setErr(stream)
        `when` {
            StderrLogger()
                .warn(WARNING)
            System.setErr(systemErr)
            then {
                verifySequence { stream.println(WARNING) }
            }
        }
    }
})
