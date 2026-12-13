package io.github.nakulov.strata.navigation

import android.util.Log
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.every
import io.mockk.mockkStatic
import io.mockk.verifySequence

private const val TAG = "Strata"
private const val WARNING = "предупреждение"

class PlatformLoggerSpec : BehaviorSpec({
    given(name = "лог Android") {
        mockkStatic(Log::class) {
            every { Log.w(TAG, WARNING) } returns 0
            `when` {
                StrataNavigation.logger
                    .warn(WARNING)
                then {
                    verifySequence { Log.w(TAG, WARNING) }
                }
            }
        }
    }
})
