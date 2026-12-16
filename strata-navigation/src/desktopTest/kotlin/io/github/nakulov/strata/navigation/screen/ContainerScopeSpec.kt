package io.github.nakulov.strata.navigation.screen

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.runComposeUiTest
import androidx.navigation3.scene.SceneStrategy
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.StrataNavigationTestApi
import io.github.nakulov.strata.navigation.TestRoute
import io.github.nakulov.strata.navigation.holder.createDetachedNavigationHolder
import io.github.nakulov.strata.navigation.host.HOST_HALF_SLIDE_MILLIS
import io.github.nakulov.strata.navigation.host.StrataNavHost
import io.github.nakulov.strata.navigation.host.makeHostSlideTransitions
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.confirmVerified
import io.mockk.mockk

@OptIn(ExperimentalTestApi::class, StrataNavigationTestApi::class)
class ContainerScopeSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val logger = mockk<StrataNavigationLogger>(relaxUnitFun = true)
    val holder = createDetachedNavigationHolder(
        makeScopeScreens(),
        TestRoute.Tabs,
        logger,
    )

    withGivens(
        nameFn = { case -> "показанные маршруты: ${case.arg1}" },
        case(
            arg1 = SCOPE_SHOWN_ITEM,
            arg2 = makeScopePushItem(),
            arg3 = emptyList<SceneStrategy<Route>>(),
            arg4 = SCOPE_ITEM_SCREEN,
        ),
        case(
            arg1 = SCOPE_SHOWN_PAIR,
            arg2 = makeScopePushItem(),
            arg3 = makeScopePairStrategies(),
            arg4 = SCOPE_ITEM_SCREEN,
        ),
        case(
            arg1 = SCOPE_SHOWN_FEED,
            arg2 = makeScopePushDialog(),
            arg3 = makeScopePairStrategies(),
            arg4 = SCOPE_PICKER_SCREEN,
        ),
        case(
            arg1 = SCOPE_SHOWN_FLOW,
            arg2 = makeScopePushFlow(),
            arg3 = emptyList<SceneStrategy<Route>>(),
            arg4 = SCOPE_ITEM_SCREEN,
        ),
        case(
            arg1 = SCOPE_SHOWN_STEP,
            arg2 = makeScopePushFlow(),
            arg3 = emptyList<SceneStrategy<Route>>(),
            arg4 = SCOPE_ITEM_SCREEN,
        ),
    ) { expected, command, strategies, opened ->
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder = holder, sceneStrategies = strategies) }
                holder.execute(command)
                waitForIdle()
                onNodeWithText(opened).assertExists()
                onNodeWithText(expected).assertExists()
            }
            then {
                confirmVerified(logger)
            }
        }
    }
    given(name = "посреди перехода у уходящей и приходящей оболочки — свои показанные маршруты") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder = holder, transitions = makeHostSlideTransitions()) }
                waitForIdle()
                mainClock.autoAdvance = false
                holder.execute(makeScopePushItem())
                mainClock.advanceTimeBy(HOST_HALF_SLIDE_MILLIS)
                onNodeWithText(SCOPE_SHOWN_FEED).assertExists()
                onNodeWithText(SCOPE_SHOWN_ITEM).assertExists()
            }
            then {
                confirmVerified(logger)
            }
        }
    }
})
