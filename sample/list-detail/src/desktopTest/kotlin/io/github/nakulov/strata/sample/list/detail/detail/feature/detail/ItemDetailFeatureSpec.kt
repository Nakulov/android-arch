package io.github.nakulov.strata.sample.list.detail.detail.feature.detail

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.core.test.test
import io.github.nakulov.strata.sample.list.detail.detail.feature.detail.model.ItemDetailAction
import io.github.nakulov.strata.sample.list.detail.detail.feature.detail.model.ItemDetailState
import io.github.nakulov.strata.sample.list.detail.detail.router.ItemDetailNavigation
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
class ItemDetailFeatureSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val newsConsumer = mockk<(List<ItemDetailNavigation>) -> Unit> {
        justRun { this@mockk(any()) }
    }
    val feature = ItemDetailFeature(id = 2)

    given(name = "плюс один") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(ItemDetailAction.Increment)
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(emptyList()) }
                feature.state
                    .value shouldBe ItemDetailState(id = 2, count = 1)
            }
        }
    }

    given(name = "открыты настройки") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(ItemDetailAction.OpenSettings)
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(listOf(ItemDetailNavigation.OpenSettings)) }
                feature.state
                    .value shouldBe ItemDetailState(id = 2, count = 0)
            }
        }
    }
})
