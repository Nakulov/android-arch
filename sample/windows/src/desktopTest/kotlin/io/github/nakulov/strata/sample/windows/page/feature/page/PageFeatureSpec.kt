package io.github.nakulov.strata.sample.windows.page.feature.page

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.core.test.test
import io.github.nakulov.strata.sample.windows.page.feature.page.model.PageAction
import io.github.nakulov.strata.sample.windows.page.feature.page.model.PageState
import io.github.nakulov.strata.sample.windows.page.router.PageNavigation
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
class PageFeatureSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val newsConsumer = mockk<(List<PageNavigation>) -> Unit> {
        justRun { this@mockk(any()) }
    }
    val feature = PageFeature(number = 2)

    given(name = "открыта следующая страница") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(PageAction.OpenNext)
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(listOf(PageNavigation.OpenPage(number = 3))) }
                feature.state
                    .value shouldBe PageState(number = 2)
            }
        }
    }
})
