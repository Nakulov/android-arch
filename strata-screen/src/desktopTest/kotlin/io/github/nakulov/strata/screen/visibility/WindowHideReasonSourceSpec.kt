package io.github.nakulov.strata.screen.visibility

import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.screen.viewmodel.VisibilityReason
import io.kotest.core.spec.style.BehaviorSpec

class WindowHideReasonSourceSpec : BehaviorSpec({
    shouldReturnTest(expected = VisibilityReason.AppForeground) {
        WindowHideReasonSource.getStopReason()
    }
    shouldReturnTest(expected = VisibilityReason.Navigation) {
        WindowHideReasonSource.getLeaveReason()
    }
})
