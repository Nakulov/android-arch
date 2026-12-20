package io.github.nakulov.strata.sample.home.main.feature.home

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldThrowTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.kotestkit.withGivens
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

    withGivens(
        nameFn = { case -> "нажат пункт: ${case.arg1}" },
        case(arg1 = FIRST_ITEM_ID, arg2 = HomeTestRoute(number = 1)),
        case(arg1 = SECOND_ITEM_ID, arg2 = HomeTestRoute(number = 2)),
    ) { id, route ->
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(HomeAction.OpenItem(id))
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence {
                    newsConsumer(listOf(HomeNavigation.OpenRoute(route)))
                }
                feature.state
                    .value shouldBe HomeState(items = makeFeatureItems())
            }
        }
    }

    // Id не из списка — ошибка в коде: first бросает исключение, переход не выполняется.
    shouldThrowTest<NoSuchElementException> {
        runTest {
            feature.test(this) { _ ->
                accept(HomeAction.OpenItem(id = UNKNOWN_ITEM_ID))
                advanceUntilIdle()
            }
        }
    }
})
