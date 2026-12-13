package io.github.nakulov.strata.screen.visibility

import android.app.Activity
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.screen.viewmodel.VisibilityReason
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.every
import io.mockk.mockk

class ActivityHideReasonSourceSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val activity = mockk<Activity>()
    val startedActivities = mockk<StartedActivities>()
    val source = ActivityHideReasonSource(activity, startedActivities)

    withGivens(
        nameFn = { case -> "остановка: смена конфигурации ${case.arg1}, другая Activity ${case.arg2}" },
        case(
            arg1 = true,
            arg2 = true,
            arg3 = VisibilityReason.ConfigurationChange,
        ),
        case(
            arg1 = true,
            arg2 = false,
            arg3 = VisibilityReason.ConfigurationChange,
        ),
        case(
            arg1 = false,
            arg2 = true,
            arg3 = VisibilityReason.Navigation,
        ),
        case(
            arg1 = false,
            arg2 = false,
            arg3 = VisibilityReason.AppForeground,
        ),
    ) { isChangingConfigurations, hasOtherStarted, expected ->
        every { activity.isChangingConfigurations } returns isChangingConfigurations
        every { startedActivities.hasStartedExcept(activity) } returns hasOtherStarted
        shouldReturnTest(expected) {
            source.getStopReason()
        }
    }
    withGivens(
        nameFn = { case -> "уход из композиции: смена конфигурации ${case.arg1}" },
        case(arg1 = true, arg2 = VisibilityReason.ConfigurationChange),
        case(arg1 = false, arg2 = VisibilityReason.Navigation),
    ) { isChangingConfigurations, expected ->
        every { activity.isChangingConfigurations } returns isChangingConfigurations
        shouldReturnTest(expected) {
            source.getLeaveReason()
        }
    }
})
