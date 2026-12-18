package io.github.nakulov.strata.screen.host

import android.app.Activity
import android.content.Intent
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verifySequence

class ActivityCloserSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val activity = mockk<Activity> {
        justRun { setResult(any()) }
        justRun { setResult(any(), any()) }
        justRun { finish() }
    }
    val resultIntent = mockk<Intent>()
    val closer = ActivityCloser(activity)

    given(name = "закрытие без результата") {
        `when` {
            closer.close()
            then {
                verifySequence {
                    activity.setResult(Activity.RESULT_CANCELED)
                    activity.finish()
                }
            }
        }
    }
    given(name = "закрытие с результатом") {
        `when` {
            closer.close(resultIntent)
            then {
                verifySequence {
                    activity.setResult(Activity.RESULT_OK, resultIntent)
                    activity.finish()
                }
            }
        }
    }
})
