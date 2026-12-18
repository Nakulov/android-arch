package io.github.nakulov.strata.screen.news

import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.command.CommandResult
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.screen.fixture.feature.ScreenTestNews
import io.github.nakulov.strata.screen.fixture.news.NoActionsRouter
import io.github.nakulov.strata.screen.fixture.news.ScreenTestForeignResult
import io.github.nakulov.strata.screen.fixture.news.ScreenTestResult
import io.github.nakulov.strata.screen.fixture.news.TestRouter
import io.github.nakulov.strata.screen.fixture.viewmodel.ScreenTestActions
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.view.NoActions
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verifySequence

class RouterSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val navigator = mockk<Navigator> {
        every { execute(NavigationCommand.Pop()) } returns CommandResult.Executed
    }
    val logger = mockk<StrataScreenLogger>(relaxUnitFun = true)
    val actions = mockk<ScreenTestActions>()
    val router = TestRouter(navigator, logger)

    given(name = "News навигации экрана") {
        `when` {
            router.dispatch(ScreenTestNews.Opened(command = NavigationCommand.Pop()))
            then {
                verifySequence { navigator.execute(NavigationCommand.Pop()) }
            }
        }
    }
    shouldThrowWithMessageTest<IllegalStateException>(message = ROUTER_STRAY_NAVIGATION) {
        router.dispatch(ScreenTestNews.Stray(count = ROUTER_STRAY_COUNT))
    }
    given(name = "результат экрана, известный Router") {
        justRun { actions.emit(ScreenTestNews.Shown(count = ROUTER_RESULT_COUNT)) }
        `when` {
            router.onResult(ScreenTestResult(count = ROUTER_RESULT_COUNT), actions)
            then {
                verifySequence { actions.emit(ScreenTestNews.Shown(count = ROUTER_RESULT_COUNT)) }
                confirmVerified(logger)
            }
        }
    }
    given(name = "Router не обработал результат") {
        `when` {
            router.onResult(ScreenTestForeignResult(count = ROUTER_RESULT_COUNT), actions)
            then {
                verifySequence { logger.warn(ROUTER_UNHANDLED_RESULT) }
                confirmVerified(actions)
            }
        }
    }
    given(name = "результат экрану без действий") {
        val noActionsRouter = NoActionsRouter(navigator, logger)
        `when` {
            noActionsRouter.onResult(ScreenTestResult(count = ROUTER_RESULT_COUNT), NoActions)
            then {
                verifySequence { logger.warn(ROUTER_NO_ACTIONS_RESULT) }
            }
        }
    }
})
