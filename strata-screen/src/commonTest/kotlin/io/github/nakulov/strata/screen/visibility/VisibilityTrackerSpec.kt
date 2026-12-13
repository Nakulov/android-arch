package io.github.nakulov.strata.screen.visibility

import androidx.lifecycle.Lifecycle
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.screen.viewmodel.VisibilityReason
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verifySequence

class VisibilityTrackerSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val reasonSource = mockk<HideReasonSource> {
        every { getStopReason() } returns VisibilityReason.AppForeground
        every { getLeaveReason() } returns VisibilityReason.Navigation
    }
    val visibleAction = mockk<() -> Unit>(relaxed = true)
    val hiddenConsumer = mockk<(VisibilityReason) -> Unit>(relaxed = true)
    val tracker = VisibilityTracker(
        reasonSource = reasonSource,
        visibleAction = visibleAction,
        hiddenConsumer = hiddenConsumer,
    )

    given(name = "в композиции, lifecycle ещё не запущен") {
        `when` {
            tracker.enterComposition()
            then {
                confirmVerified(visibleAction, hiddenConsumer)
            }
        }
    }
    given(name = "в композиции, lifecycle запущен и остановлен") {
        `when` {
            tracker.enterComposition()
            tracker.onLifecycleEvent(Lifecycle.Event.ON_START)
            tracker.onLifecycleEvent(Lifecycle.Event.ON_RESUME)
            tracker.onLifecycleEvent(Lifecycle.Event.ON_STOP)
            then {
                verifySequence {
                    visibleAction()
                    hiddenConsumer(VisibilityReason.AppForeground)
                }
            }
        }
    }
    given(name = "уход из композиции видимого экрана") {
        `when` {
            tracker.onLifecycleEvent(Lifecycle.Event.ON_START)
            tracker.enterComposition()
            tracker.leaveComposition()
            then {
                verifySequence {
                    visibleAction()
                    hiddenConsumer(VisibilityReason.Navigation)
                }
            }
        }
    }
    given(name = "уход из композиции после остановки lifecycle") {
        `when` {
            tracker.enterComposition()
            tracker.onLifecycleEvent(Lifecycle.Event.ON_START)
            tracker.onLifecycleEvent(Lifecycle.Event.ON_STOP)
            tracker.leaveComposition()
            then {
                verifySequence {
                    visibleAction()
                    hiddenConsumer(VisibilityReason.AppForeground)
                }
            }
        }
    }
})
