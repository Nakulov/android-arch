package io.github.nakulov.strata.sample.sheet.home.feature.home

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.core.test.test
import io.github.nakulov.strata.sample.sheet.home.feature.home.model.SheetHomeAction
import io.github.nakulov.strata.sample.sheet.home.feature.home.model.SheetHomeState
import io.github.nakulov.strata.sample.sheet.home.router.SheetHomeNavigation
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
class SheetHomeFeatureSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val newsConsumer = mockk<(List<SheetHomeNavigation>) -> Unit> {
        justRun { this@mockk(any()) }
    }
    val feature = SheetHomeFeature()

    given(name = "открыт sheet") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(SheetHomeAction.OpenSheet)
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(listOf(SheetHomeNavigation.OpenSheet)) }
                feature.state
                    .value shouldBe SheetHomeState(count = null)
            }
        }
    }

    given(name = "второй результат заменяет первый") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(SheetHomeAction.ShowResult(count = 1))
                    accept(SheetHomeAction.ShowResult(count = 2))
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(emptyList()) }
                feature.state
                    .value shouldBe SheetHomeState(count = 2)
            }
        }
    }
})
