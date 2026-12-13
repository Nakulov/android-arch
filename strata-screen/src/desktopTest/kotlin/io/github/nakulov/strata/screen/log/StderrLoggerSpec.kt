package io.github.nakulov.strata.screen.log

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.excludeRecords
import io.mockk.mockk
import io.mockk.verifySequence
import java.io.PrintStream

// Единственный тест с подменой System.err: дальше код и тесты работают с StrataScreenLogger.
class StderrLoggerSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Gradle сбрасывает System.err в начале теста — flush не запись лога.
    val stream = mockk<PrintStream>(relaxUnitFun = true) {
        excludeRecords { this@mockk.flush() }
    }

    // Восстановление в afterSpec: упавший warn не оставит подмену System.err другим спекам процесса.
    val systemErr = System.err
    afterSpec { System.setErr(systemErr) }

    given(name = "лог в System.err") {
        System.setErr(stream)
        `when` {
            StderrLogger()
                .warn(STDERR_WARNING)
            then {
                verifySequence { stream.println(STDERR_WARNING) }
            }
        }
    }
})
