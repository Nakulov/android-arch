package io.github.nakulov.strata.navigation.host

import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.StrataNavigationTestApi
import io.github.nakulov.strata.navigation.TestRoute
import io.github.nakulov.strata.navigation.holder.createDetachedNavigationHolder
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.screen.makeSlotScope
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.confirmVerified
import io.mockk.mockk

private const val NO_PANEL_TRANSITION_MESSAGE =
    "Нет перехода панели: containerPanel работает только в оболочке StrataNavHost"

@OptIn(ExperimentalTestApi::class, StrataNavigationTestApi::class)
class ContainerPanelSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val logger = mockk<StrataNavigationLogger>(relaxUnitFun = true)
    val holder = createDetachedNavigationHolder(
        makePanelScreens(),
        TestRoute.Tabs,
        logger,
    )

    shouldThrowWithMessageTest<IllegalStateException>(message = NO_PANEL_TRANSITION_MESSAGE) {
        runComposeUiTest {
            setContent { Box(modifier = Modifier.containerPanel(makeSlotScope(shownSlots = mutableSetOf()))) }
            waitForIdle()
        }
    }
    given(name = "панели нет в приходящей сцене — панель уезжает вместе со своим экраном") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder = holder, transitions = makeHostSlideTransitions()) }
                waitForIdle()
                mainClock.autoAdvance = false
                holder.execute(makePanelPushItem())
                mainClock.advanceTimeBy(HOST_HALF_SLIDE_MILLIS)
                val panelBounds = onNodeWithTag(PANEL_TAG).getUnclippedBoundsInRoot()
                val screenBounds = onNodeWithTag(PANEL_FEED_TAG).getUnclippedBoundsInRoot()
                panelBounds.left shouldBe screenBounds.left
            }
            then {
                confirmVerified(logger)
            }
        }
    }
    given(name = "панели нет в уходящей сцене — панель приезжает вместе со своим экраном") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder = holder, transitions = makeHostSlideTransitions()) }
                holder.execute(makePanelPushItem())
                waitForIdle()
                mainClock.autoAdvance = false
                holder.execute(makePanelPopItem())
                mainClock.advanceTimeBy(HOST_HALF_SLIDE_MILLIS)
                val panelBounds = onNodeWithTag(PANEL_TAG).getUnclippedBoundsInRoot()
                val screenBounds = onNodeWithTag(PANEL_FEED_TAG).getUnclippedBoundsInRoot()
                panelBounds.left shouldBe screenBounds.left
            }
            then {
                confirmVerified(logger)
            }
        }
    }
})
