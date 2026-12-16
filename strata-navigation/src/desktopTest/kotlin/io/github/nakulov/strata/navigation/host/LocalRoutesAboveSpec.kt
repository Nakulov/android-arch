package io.github.nakulov.strata.navigation.host

import androidx.compose.foundation.text.BasicText
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.navigation.StrataNavigationTestApi
import io.github.nakulov.strata.navigation.TestRoute
import io.github.nakulov.strata.navigation.holder.createDetachedNavigationHolder
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.confirmVerified
import io.mockk.mockk

@OptIn(ExperimentalTestApi::class, StrataNavigationTestApi::class)
class LocalRoutesAboveSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val logger = mockk<StrataNavigationLogger>(relaxUnitFun = true)
    val holder = createDetachedNavigationHolder(
        makeAboveScreens(),
        TestRoute.Tabs,
        logger,
    )
    val strategies = listOf(PairSceneStrategy())

    withGivens(
        nameFn = { case -> case.arg1 },
        case(
            arg1 = "над списком деталь",
            arg2 = makeAbovePushFirstItem(),
            arg3 = ABOVE_FIRST_ITEM,
        ),
        case(
            arg1 = "над деталью ещё один экран",
            arg2 = makeAbovePushItemAndDialog(),
            arg3 = ABOVE_ITEM_AND_DIALOG,
        ),
        case(
            arg1 = "экран другого стека не входит",
            arg2 = makeAbovePushRootDialog(),
            arg3 = ABOVE_NOTHING,
        ),
    ) { _, command, expected ->
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder = holder, sceneStrategies = strategies) }
                waitForIdle()
                holder.execute(command)
                waitForIdle()
                onNodeWithText(expected).assertExists()
            }
            then {
                confirmVerified(logger)
            }
        }
    }
    given(name = "«назад» снял деталь — над списком пусто") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder = holder, sceneStrategies = strategies) }
                holder.execute(makeAbovePushFirstItem())
                waitForIdle()
                holder.back()
                waitForIdle()
                onNodeWithText(ABOVE_NOTHING).assertExists()
            }
            then {
                confirmVerified(logger)
            }
        }
    }
    given(name = "список рядом с деталью меняет её через OnSelf") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder = holder, sceneStrategies = strategies) }
                holder.execute(makeAbovePushFirstItem())
                waitForIdle()
                onNodeWithText(ABOVE_FIRST_ITEM).performClick()
                waitForIdle()
                onNodeWithText(ABOVE_SECOND_ITEM).assertExists()
            }
            then {
                confirmVerified(logger)
            }
        }
    }
    given(name = "вне хоста — пустой список") {
        `when` {
            runComposeUiTest {
                setContent { BasicText(text = "Над списком: ${LocalRoutesAbove.current}") }
                onNodeWithText(ABOVE_NOTHING).assertExists()
            }
            then {
                confirmVerified(logger)
            }
        }
    }
})
