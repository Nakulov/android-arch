package io.github.nakulov.strata.sample.tabs.page.feature.page

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.core.test.test
import io.github.nakulov.strata.sample.tabs.page.feature.page.model.PageAction
import io.github.nakulov.strata.sample.tabs.page.router.PageNavigation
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
    val feature = PageFeature(title = PAGE_TITLE, depth = PAGE_DEPTH)

    given(name = "плюс один") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(PageAction.Increment)
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(emptyList()) }
                feature.state
                    .value shouldBe makeIncrementedPage()
            }
        }
    }

    given(name = "открыта страница глубже, затем заметка") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(PageAction.OpenDeeper)
                    accept(PageAction.OpenNote)
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(makeDeeperAndNoteNews()) }
                feature.state
                    .value shouldBe makeOpenedPage()
            }
        }
    }
})
