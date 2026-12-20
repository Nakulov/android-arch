package io.github.nakulov.strata.sample.home.main.feature.home

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.core.test.test
import io.github.nakulov.strata.sample.home.HomeTestRoute
import io.github.nakulov.strata.sample.home.main.feature.home.model.HomeAction
import io.github.nakulov.strata.sample.home.main.feature.home.model.HomeState
import io.github.nakulov.strata.sample.home.main.router.HomeNavigation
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
class HomeFeatureSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val newsConsumer = mockk<(List<HomeNavigation>) -> Unit> {
        justRun { this@mockk(any()) }
    }
    val feature = HomeFeature(makeFeatureItems())

    given(name = "нажат второй пункт") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(HomeAction.OpenItem(id = SECOND_ITEM_ID))
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence {
                    newsConsumer(listOf(HomeNavigation.OpenRoute(route = HomeTestRoute(number = 2))))
                }
                feature.state
                    .value shouldBe HomeState(items = makeFeatureItems())
            }
        }
    }
})
