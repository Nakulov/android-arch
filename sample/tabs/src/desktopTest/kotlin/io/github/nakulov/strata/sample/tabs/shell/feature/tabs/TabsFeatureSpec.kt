package io.github.nakulov.strata.sample.tabs.shell.feature.tabs

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.core.test.test
import io.github.nakulov.strata.sample.tabs.shell.feature.tabs.model.TabItem
import io.github.nakulov.strata.sample.tabs.shell.feature.tabs.model.TabsAction
import io.github.nakulov.strata.sample.tabs.shell.feature.tabs.model.TabsState
import io.github.nakulov.strata.sample.tabs.shell.router.TabsNavigation
import io.github.nakulov.strata.sample.tabs.shell.router.TabsRoute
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
class TabsFeatureSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val newsConsumer = mockk<(List<TabsNavigation>) -> Unit> {
        justRun { this@mockk(any()) }
    }
    val tabs = listOf(TabItem(title = "Вкладка", route = TabsRoute))
    val feature = TabsFeature(tabs)

    given(name = "выбрана вкладка") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(TabsAction.Select(tab = TabsRoute))
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(listOf(TabsNavigation.SelectTab(tab = TabsRoute))) }
                feature.state
                    .value shouldBe TabsState(tabs = tabs)
            }
        }
    }
})
