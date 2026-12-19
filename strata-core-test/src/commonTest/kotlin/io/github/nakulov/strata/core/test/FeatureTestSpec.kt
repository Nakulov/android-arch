package io.github.nakulov.strata.core.test

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.core.accept
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verifySequence
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class FeatureTestSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val newsConsumer = mockk<(List<StepNews>) -> Unit> {
        justRun { this@mockk(any()) }
    }
    val feature = StepFeature(makeStepActor())

    given(name = "сценарий отправил Continue") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(StepAction.Continue)
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(listOf(StepNews(step = STEP_EFFECT))) }
                feature.state
                    .value shouldBe STEP_EFFECT
            }
        }
    }
})
