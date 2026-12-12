package io.github.nakulov.strata.core.test

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.core.accept
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe

private const val STEP_STATE = 3

class FakeFeatureHandleSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val handle = FakeFeatureHandle<StepAction, Int>(initial = 0)

    given(name = "шаг отправил Continue") {
        `when` {
            handle.accept(StepAction.Continue)
            then {
                handle.wishes shouldBe listOf(StepAction.Continue)
            }
        }
    }
    given(name = "снимок wishes до accept") {
        val wishes = handle.wishes
        `when` {
            handle.accept(StepAction.Continue)
            then {
                wishes shouldBe emptyList()
            }
        }
    }
    given(name = "тест задал состояние") {
        `when` {
            handle.setState(STEP_STATE)
            then {
                handle.state
                    .value shouldBe STEP_STATE
            }
        }
    }
})
