package io.github.nakulov.strata.sample.counter.main.feature.counter

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.core.test.test
import io.github.nakulov.strata.sample.counter.main.feature.counter.model.CounterAction
import io.github.nakulov.strata.sample.counter.main.feature.counter.model.CounterState
import io.github.nakulov.strata.sample.counter.main.router.CounterNavigation
import io.github.nakulov.strata.sample.counter.main.view.model.CounterEvent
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
class CounterFeatureSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val newsConsumer = mockk<(List<Any>) -> Unit> {
        justRun { this@mockk(any()) }
    }
    val feature = CounterFeature()

    given(name = "плюс один и показ счёта") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(CounterAction.Increment)
                    accept(CounterAction.Save)
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(listOf(CounterEvent.Saved(count = 1))) }
                feature.state
                    .value shouldBe CounterState(count = 1, visibilityLog = emptyList())
            }
        }
    }

    given(name = "открыт выбор") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(CounterAction.OpenPicker)
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(listOf(CounterNavigation.OpenPicker)) }
            }
        }
    }

    given(name = "выбрано число, записана видимость") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(CounterAction.Pick(count = 42))
                    accept(CounterAction.Record(entry = CREATED_ENTRY))
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(emptyList()) }
                feature.state
                    .value shouldBe CounterState(count = 42, visibilityLog = listOf(CREATED_ENTRY))
            }
        }
    }
})
