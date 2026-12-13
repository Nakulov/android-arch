package io.github.nakulov.strata.screen.visibility

import android.app.Application
import android.content.Context
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verifySequence

class StartedActivitiesInitializerSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val application = mockk<Application> {
        justRun { registerActivityLifecycleCallbacks(any()) }
    }
    val context = mockk<Context> {
        every { applicationContext } returns application
    }
    val initializer = StartedActivitiesInitializer()

    given(name = "запуск процесса") {
        `when` {
            val activities = initializer.create(context)
            then {
                verifySequence { application.registerActivityLifecycleCallbacks(activities) }
            }
        }
    }
    shouldReturnTest(expected = emptyList()) {
        initializer.dependencies()
    }
})
