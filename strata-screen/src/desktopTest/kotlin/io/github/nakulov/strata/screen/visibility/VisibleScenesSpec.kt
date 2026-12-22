package io.github.nakulov.strata.screen.visibility

import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.screen.viewmodel.VisibilityReason
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.confirmVerified
import io.mockk.mockk
import io.mockk.verifySequence

class VisibleScenesSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val visibleAction = mockk<() -> Unit>(relaxed = true)
    val hiddenConsumer = mockk<(VisibilityReason) -> Unit>(relaxed = true)
    val scenes = VisibleScenes(visibleAction, hiddenConsumer)

    given(name = "одна сцена показана и скрыта") {
        `when` {
            scenes.show()
            scenes.hide(VisibilityReason.AppForeground)
            then {
                verifySequence {
                    visibleAction()
                    hiddenConsumer(VisibilityReason.AppForeground)
                }
            }
        }
    }
    given(name = "новая сцена показана раньше, чем скрыта старая") {
        `when` {
            scenes.show()
            scenes.show()
            scenes.hide(VisibilityReason.Navigation)
            then {
                verifySequence { visibleAction() }
                confirmVerified(hiddenConsumer)
            }
        }
    }
    given(name = "обе сцены скрыты во время перехода") {
        `when` {
            scenes.show()
            scenes.show()
            scenes.hide(VisibilityReason.Navigation)
            scenes.hide(VisibilityReason.AppForeground)
            then {
                // Причина — последней сцены: экран скрыла она.
                verifySequence {
                    visibleAction()
                    hiddenConsumer(VisibilityReason.AppForeground)
                }
            }
        }
    }
    given(name = "сцена показана снова после скрытия") {
        `when` {
            scenes.show()
            scenes.hide(VisibilityReason.Navigation)
            scenes.show()
            then {
                verifySequence {
                    visibleAction()
                    hiddenConsumer(VisibilityReason.Navigation)
                    visibleAction()
                }
            }
        }
    }
    shouldThrowWithMessageTest<IllegalStateException>(message = "Скрыта сцена, которую не показывали") {
        scenes.hide(VisibilityReason.Navigation)
    }
})
