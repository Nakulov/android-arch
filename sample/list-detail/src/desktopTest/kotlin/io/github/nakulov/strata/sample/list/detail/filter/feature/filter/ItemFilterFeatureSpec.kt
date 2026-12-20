package io.github.nakulov.strata.sample.list.detail.filter.feature.filter

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.core.test.test
import io.github.nakulov.strata.sample.list.detail.api.model.ItemFilter
import io.github.nakulov.strata.sample.list.detail.filter.feature.filter.model.ItemFilterAction
import io.github.nakulov.strata.sample.list.detail.filter.feature.filter.model.ItemFilterState
import io.github.nakulov.strata.sample.list.detail.filter.router.ItemFilterNavigation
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
class ItemFilterFeatureSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val newsConsumer = mockk<(List<ItemFilterNavigation>) -> Unit> {
        justRun { this@mockk(any()) }
    }
    val feature = ItemFilterFeature()

    given(name = "выбраны чётные") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(ItemFilterAction.Select(filter = ItemFilter.Even))
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(listOf(ItemFilterNavigation.Selected(filter = ItemFilter.Even))) }
                feature.state
                    .value shouldBe ItemFilterState(
                    filters = listOf(
                        ItemFilter.All,
                        ItemFilter.Even,
                        ItemFilter.Odd,
                    ),
                )
            }
        }
    }
})
