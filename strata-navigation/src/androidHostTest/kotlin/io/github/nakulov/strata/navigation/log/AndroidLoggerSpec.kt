package io.github.nakulov.strata.navigation.log

import android.util.Log
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.every
import io.mockk.mockkStatic
import io.mockk.verifySequence

private const val TAG = "Strata"
private const val WARNING = "предупреждение"

// Единственный тест с подменой android.util.Log: дальше код и тесты работают с StrataNavigationLogger.
class AndroidLoggerSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    given(name = "лог Android") {
        mockkStatic(Log::class) {
            every { Log.w(TAG, WARNING) } returns 0
            `when` {
                AndroidLogger()
                    .warn(WARNING)
                then {
                    verifySequence { Log.w(TAG, WARNING) }
                }
            }
        }
    }
})
