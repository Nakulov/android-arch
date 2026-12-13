package io.github.nakulov.strata.screen.visibility

import android.app.Activity
import android.os.Bundle
import io.github.nakulov.kotestkit.shouldReturnTest
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.mockk

class StartedActivitiesSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val first = mockk<Activity>()
    val second = mockk<Activity>()
    val bundle = mockk<Bundle>()
    val activities = StartedActivities()

    given(name = "поверх запущена другая Activity") {
        activities.onActivityStarted(first)
        activities.onActivityStarted(second)
        shouldReturnTest(expected = true) {
            activities.hasStartedExcept(first)
        }
    }
    given(name = "запущена только эта Activity") {
        activities.onActivityStarted(first)
        shouldReturnTest(expected = false) {
            activities.hasStartedExcept(first)
        }
    }
    given(name = "другая Activity остановлена") {
        activities.onActivityStarted(first)
        activities.onActivityStarted(second)
        activities.onActivityStopped(second)
        shouldReturnTest(expected = false) {
            activities.hasStartedExcept(first)
        }
    }
    given(name = "создание, показ, пауза, сохранение и уничтожение не запускают Activity") {
        activities.onActivityStarted(first)
        activities.onActivityCreated(second, bundle)
        activities.onActivityResumed(second)
        activities.onActivityPaused(second)
        activities.onActivitySaveInstanceState(second, bundle)
        activities.onActivityDestroyed(second)
        shouldReturnTest(expected = false) {
            activities.hasStartedExcept(first)
        }
    }
})
