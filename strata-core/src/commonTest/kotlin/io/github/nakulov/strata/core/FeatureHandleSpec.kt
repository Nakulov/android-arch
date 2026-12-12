package io.github.nakulov.strata.core

import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe

class FeatureHandleSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val handle = RecordingFeatureHandle()

    given(name = "Wish") {
        `when` {
            handle.accept(TestAction.Load(id = FIRST_ID))
            then {
                handle.actions shouldBe listOf(TestAction.Load(id = FIRST_ID))
            }
        }
    }
    shouldThrowWithMessageTest<IllegalArgumentException>(message = AMBIGUOUS_MESSAGE) {
        handle.accept(TestAction.Ambiguous)
    }
})
