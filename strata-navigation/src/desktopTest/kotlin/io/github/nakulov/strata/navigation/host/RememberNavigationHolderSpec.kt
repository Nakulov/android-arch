package io.github.nakulov.strata.navigation.host

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.TestRoute
import io.github.nakulov.strata.navigation.command.CommandResult
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.excludeRecords
import io.mockk.mockk
import io.mockk.verifySequence

@OptIn(ExperimentalTestApi::class, InternalComposeUiApi::class)
class RememberNavigationHolderSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val events = mockk<HostEvents>(relaxUnitFun = true)
    val logger = mockk<StrataNavigationLogger>(relaxUnitFun = true)
    val firstWindowEvents = mockk<HostEvents>(relaxUnitFun = true)
    val secondWindowEvents = mockk<HostEvents>(relaxUnitFun = true)

    given(name = "держатель владельца композиции") {
        `when` {
            runComposeUiTest {
                setContent {
                    val holder = rememberNavigationHolder(
                        makeRememberScreens(),
                        TestRoute.Home,
                        logger,
                    )
                    LaunchedEffect(holder) { events.onBack(holder.back()) }
                }
                waitForIdle()
            }
            then {
                verifySequence { events.onBack(CommandResult.NotExecuted) }
            }
        }
    }

    given(name = "два окна: переход в первом, второе закрыто") {
        val firstOwner = createTestWindowOwner()
        val secondOwner = createTestWindowOwner()
        val isSecondOpen = mutableStateOf(value = true)
        excludeRecords {
            firstWindowEvents.equals(any())
            firstWindowEvents.onResult(any())
            firstWindowEvents.onExecuted(any())
            secondWindowEvents.equals(any())
        }
        `when` {
            runComposeUiTest {
                setContent {
                    Column {
                        TestWindow(
                            owner = firstOwner,
                            screens = makeHostScreens(firstWindowEvents, makeOpenItemCommand()),
                            logger = logger,
                            isOpen = true,
                        )
                        TestWindow(
                            owner = secondOwner,
                            screens = makeHostScreens(secondWindowEvents, makeOpenItemCommand()),
                            logger = logger,
                            isOpen = isSecondOpen.value,
                        )
                    }
                }
                onAllNodesWithText(HOST_HOME_LABEL)
                    .onFirst()
                    .performClick()
                waitForIdle()
                isSecondOpen.value = false
                waitForIdle()
                secondOwner.viewModelStore.clear()
                waitForIdle()
            }
            // По verifySequence на окно: порядок показа экранов двух окон в одном кадре — не поведение держателя.
            then {
                verifySequence {
                    firstWindowEvents.onShown(label = HOST_HOME_LABEL, count = HOST_FIRST_SHOW)
                    firstWindowEvents.onShown(label = HOST_ITEM_LABEL, count = HOST_FIRST_SHOW)
                }
                verifySequence {
                    secondWindowEvents.onShown(label = HOST_HOME_LABEL, count = HOST_FIRST_SHOW)
                    secondWindowEvents.onViewModelCleared(HOST_HOME_LABEL)
                }
            }
        }
    }
})
