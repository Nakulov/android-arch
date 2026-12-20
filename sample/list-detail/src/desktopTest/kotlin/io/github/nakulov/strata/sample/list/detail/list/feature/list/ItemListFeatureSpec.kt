package io.github.nakulov.strata.sample.list.detail.list.feature.list

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.core.test.test
import io.github.nakulov.strata.sample.list.detail.api.model.ItemFilter
import io.github.nakulov.strata.sample.list.detail.list.feature.list.model.ItemListAction
import io.github.nakulov.strata.sample.list.detail.list.router.ItemListNavigation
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
class ItemListFeatureSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val newsConsumer = mockk<(List<ItemListNavigation>) -> Unit> {
        justRun { this@mockk(any()) }
    }
    val feature = ItemListFeature(title = LIST_TITLE)

    given(name = "применён фильтр") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(ItemListAction.ApplyFilter(filter = ItemFilter.Even))
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(emptyList()) }
                feature.state
                    .value shouldBe makeEvenList()
            }
        }
    }

    given(name = "открыт элемент, затем фильтр") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(ItemListAction.OpenItem(id = 2))
                    accept(ItemListAction.OpenFilter)
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence {
                    newsConsumer(listOf(ItemListNavigation.OpenItem(id = 2), ItemListNavigation.OpenFilter))
                }
                feature.state
                    .value shouldBe makeNewList()
            }
        }
    }
})
