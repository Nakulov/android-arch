package io.github.nakulov.strata.sample.payment.confirm.feature.confirm

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.core.test.test
import io.github.nakulov.strata.sample.payment.confirm.feature.confirm.model.ConfirmAction
import io.github.nakulov.strata.sample.payment.confirm.feature.confirm.model.ConfirmState
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class ConfirmFeatureSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val feature = ConfirmFeature()

    given(name = "пояснение раскрыто") {
        `when` {
            runTest {
                feature.test(this) { _ ->
                    accept(ConfirmAction.ToggleHint)
                    advanceUntilIdle()
                }
            }
            then {
                feature.state
                    .value shouldBe ConfirmState(isHintShown = true)
            }
        }
    }

    given(name = "пояснение раскрыто и спрятано") {
        `when` {
            runTest {
                feature.test(this) { _ ->
                    accept(ConfirmAction.ToggleHint)
                    accept(ConfirmAction.ToggleHint)
                    advanceUntilIdle()
                }
            }
            then {
                feature.state
                    .value shouldBe ConfirmState(isHintShown = false)
            }
        }
    }
})
