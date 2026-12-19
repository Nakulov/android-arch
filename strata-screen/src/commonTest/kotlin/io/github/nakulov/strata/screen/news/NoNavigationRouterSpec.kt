package io.github.nakulov.strata.screen.news

import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.screen.fixture.feature.ScreenTestNews
import io.github.nakulov.strata.screen.fixture.news.ScreenTestResult
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.view.NoActions
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.mockk
import io.mockk.verifySequence

class NoNavigationRouterSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val logger = mockk<StrataScreenLogger>(relaxUnitFun = true)
    val router = NoNavigationRouter(logger)

    shouldThrowWithMessageTest<IllegalStateException>(message = NO_NAVIGATION_STRAY_NEWS) {
        router.dispatch(ScreenTestNews.Stray(count = NO_NAVIGATION_STRAY_COUNT))
    }
    given(name = "результат экрана сверху") {
        `when` {
            router.onResult(ScreenTestResult(count = NO_NAVIGATION_RESULT_COUNT), NoActions)
            then {
                verifySequence { logger.warn(NO_NAVIGATION_UNHANDLED_RESULT) }
            }
        }
    }
})
