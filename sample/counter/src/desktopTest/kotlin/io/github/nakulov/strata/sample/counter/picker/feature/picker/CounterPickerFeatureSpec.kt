package io.github.nakulov.strata.sample.counter.picker.feature.picker

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.core.test.test
import io.github.nakulov.strata.sample.counter.picker.feature.picker.model.CounterPickerAction
import io.github.nakulov.strata.sample.counter.picker.feature.picker.model.CounterPickerState
import io.github.nakulov.strata.sample.counter.picker.router.CounterPickerNavigation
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
class CounterPickerFeatureSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val newsConsumer = mockk<(List<CounterPickerNavigation>) -> Unit> {
        justRun { this@mockk(any()) }
    }
    val feature = CounterPickerFeature()

    given(name = "число выбрано") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(CounterPickerAction.Pick)
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(listOf(CounterPickerNavigation.Picked(id = 42L))) }
                feature.state
                    .value shouldBe CounterPickerState(id = 42L)
            }
        }
    }
})
