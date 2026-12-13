package io.github.nakulov.strata.screen.log

import android.util.Log
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.every
import io.mockk.mockkStatic
import io.mockk.verifySequence

// Единственный тест с подменой android.util.Log: дальше код и тесты работают с StrataScreenLogger.
class AndroidLoggerSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    given(name = "лог Android") {
        mockkStatic(Log::class) {
            every { Log.w(ANDROID_LOG_TAG, ANDROID_LOG_WARNING) } returns 0
            `when` {
                AndroidLogger()
                    .warn(ANDROID_LOG_WARNING)
                then {
                    verifySequence { Log.w(ANDROID_LOG_TAG, ANDROID_LOG_WARNING) }
                }
            }
        }
    }
})
