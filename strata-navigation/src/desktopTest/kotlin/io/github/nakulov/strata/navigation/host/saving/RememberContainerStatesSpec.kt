package io.github.nakulov.strata.navigation.host.saving

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.StrataNavigationTestApi
import io.github.nakulov.strata.navigation.TestRoute
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.createDetachedNavigationHolder
import io.github.nakulov.strata.navigation.host.StrataNavHost
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.test.process.TestProcess
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.mockk

// Держатель живёт дольше процесса: дерево и id записей те же, заново создаётся только сохранённое состояние.
@OptIn(ExperimentalTestApi::class, StrataNavigationTestApi::class)
class RememberContainerStatesSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Мок без заглушек: предупреждение держателя роняет тест.
    val logger = mockk<StrataNavigationLogger>()
    val tabsHolder = createDetachedNavigationHolder(
        makeSavingScreens(),
        TestRoute.Tabs,
        logger,
    )
    val homeHolder = createDetachedNavigationHolder(
        makeSavingScreens(),
        TestRoute.Home,
        logger,
    )
    val process = TestProcess()

    given(name = "процесс убит, контейнер на экране") {
        `when` {
            runComposeUiTest {
                setContent { process.Content { StrataNavHost(tabsHolder) } }
                onNodeWithText(OUTER_HANDLE_ZERO).performClick()
                runOnIdle { process.restart() }
                waitForIdle()
                then {
                    onNodeWithText(OUTER_HANDLE_ONE).assertExists()
                }
            }
        }
    }
    given(name = "процесс убит, вложенный контейнер — на фоновой вкладке") {
        `when` {
            runComposeUiTest {
                setContent { process.Content { StrataNavHost(tabsHolder) } }
                runOnIdle { tabsHolder.execute(makeOpenInnerInTabCommand()) }
                onNodeWithText(INNER_HANDLE_ZERO).performClick()
                runOnIdle { tabsHolder.execute(makeSelectProfileCommand()) }
                onNodeWithText(INNER_HANDLE_ONE).assertDoesNotExist()
                runOnIdle { process.restart() }
                waitForIdle()
                runOnIdle { tabsHolder.execute(makeSelectFeedCommand()) }
                waitForIdle()
                then {
                    onNodeWithText(INNER_HANDLE_ONE).assertExists()
                    onNodeWithText(OUTER_HANDLE_ZERO).assertExists()
                }
            }
        }
    }
    given(name = "процесс убит, два контейнера с равным маршрутом") {
        `when` {
            runComposeUiTest {
                setContent { process.Content { StrataNavHost(homeHolder) } }
                runOnIdle { homeHolder.execute(makeOpenInnerCommand()) }
                onNodeWithText(INNER_HANDLE_ZERO).performClick()
                runOnIdle { homeHolder.execute(makeOpenInnerCommand()) }
                onNodeWithText(INNER_HANDLE_ZERO).performClick()
                onNodeWithText(INNER_HANDLE_ONE).performClick()
                runOnIdle { process.restart() }
                waitForIdle()
                onNodeWithText(INNER_HANDLE_TWO).assertExists()
                runOnIdle { homeHolder.execute(NavigationCommand.Pop()) }
                waitForIdle()
                then {
                    onNodeWithText(INNER_HANDLE_ONE).assertExists()
                }
            }
        }
    }
    given(name = "контейнер закрыт и открыт заново") {
        `when` {
            runComposeUiTest {
                setContent { process.Content { StrataNavHost(homeHolder) } }
                runOnIdle { homeHolder.execute(makeOpenInnerCommand()) }
                onNodeWithText(INNER_HANDLE_ZERO).performClick()
                runOnIdle { homeHolder.execute(NavigationCommand.Pop()) }
                onNodeWithText(INNER_HANDLE_ONE).assertDoesNotExist()
                runOnIdle { process.restart() }
                waitForIdle()
                runOnIdle { homeHolder.execute(makeOpenInnerCommand()) }
                waitForIdle()
                then {
                    onNodeWithText(INNER_HANDLE_ZERO).assertExists()
                }
            }
        }
    }
})
