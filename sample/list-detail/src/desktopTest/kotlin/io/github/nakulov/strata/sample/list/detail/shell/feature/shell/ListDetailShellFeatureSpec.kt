package io.github.nakulov.strata.sample.list.detail.shell.feature.shell

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.core.test.test
import io.github.nakulov.strata.sample.list.detail.shell.feature.shell.model.ListDetailShellAction
import io.github.nakulov.strata.sample.list.detail.shell.feature.shell.model.ListDetailShellState
import io.github.nakulov.strata.sample.list.detail.shell.feature.shell.model.TabItem
import io.github.nakulov.strata.sample.list.detail.shell.router.ListDetailRoute
import io.github.nakulov.strata.sample.list.detail.shell.router.ListDetailShellNavigation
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
class ListDetailShellFeatureSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val newsConsumer = mockk<(List<ListDetailShellNavigation>) -> Unit> {
        justRun { this@mockk(any()) }
    }
    val tabs = listOf(TabItem(title = "Вкладка", route = ListDetailRoute))
    val feature = ListDetailShellFeature(tabs)

    given(name = "выбрана вкладка") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(ListDetailShellAction.Select(tab = ListDetailRoute))
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(listOf(ListDetailShellNavigation.SelectTab(tab = ListDetailRoute))) }
                feature.state
                    .value shouldBe ListDetailShellState(tabs = tabs)
            }
        }
    }
})
