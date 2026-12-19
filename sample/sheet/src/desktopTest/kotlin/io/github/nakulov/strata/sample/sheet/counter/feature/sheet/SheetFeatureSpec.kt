package io.github.nakulov.strata.sample.sheet.counter.feature.sheet

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.core.test.test
import io.github.nakulov.strata.sample.sheet.counter.feature.sheet.model.SheetAction
import io.github.nakulov.strata.sample.sheet.counter.feature.sheet.model.SheetState
import io.github.nakulov.strata.sample.sheet.counter.router.SheetNavigation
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
class SheetFeatureSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val newsConsumer = mockk<(List<SheetNavigation>) -> Unit> {
        justRun { this@mockk(any()) }
    }
    val feature = SheetFeature()

    given(name = "плюс один и готово") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(SheetAction.Increment)
                    accept(SheetAction.Finish)
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(listOf(SheetNavigation.Finished(count = 1))) }
                feature.state
                    .value shouldBe SheetState(count = 1)
            }
        }
    }
})
