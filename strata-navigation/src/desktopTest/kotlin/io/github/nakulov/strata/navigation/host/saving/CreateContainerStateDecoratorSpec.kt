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

// rememberSaveable оболочки. Смена вкладки — новая сцена: оболочка собирается заново, прежняя доигрывает анимацию.
@OptIn(ExperimentalTestApi::class, StrataNavigationTestApi::class)
class CreateContainerStateDecoratorSpec : BehaviorSpec({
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

    given(name = "вкладка сменилась") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(tabsHolder) }
                onNodeWithText(OUTER_SAVEABLE_ZERO).performClick()
                runOnIdle { tabsHolder.execute(makeSelectProfileCommand()) }
                waitForIdle()
                then {
                    onNodeWithText(OUTER_SAVEABLE_ONE).assertExists()
                }
            }
        }
    }
    given(name = "процесс убит") {
        `when` {
            runComposeUiTest {
                setContent { process.Content { StrataNavHost(tabsHolder) } }
                onNodeWithText(OUTER_SAVEABLE_ZERO).performClick()
                runOnIdle { process.restart() }
                waitForIdle()
                then {
                    onNodeWithText(OUTER_SAVEABLE_ONE).assertExists()
                }
            }
        }
    }
    given(name = "процесс убит сразу после смены вкладки") {
        `when` {
            runComposeUiTest {
                setContent { process.Content { StrataNavHost(tabsHolder) } }
                onNodeWithText(OUTER_SAVEABLE_ZERO).performClick()
                runOnIdle { tabsHolder.execute(makeSelectProfileCommand()) }
                runOnIdle { process.restart() }
                waitForIdle()
                then {
                    onNodeWithText(OUTER_SAVEABLE_ONE).assertExists()
                }
            }
        }
    }
    given(name = "контейнер закрыт экраном на всё окно, процесс убит, экран закрыт") {
        `when` {
            runComposeUiTest {
                setContent { process.Content { StrataNavHost(tabsHolder) } }
                onNodeWithText(OUTER_SAVEABLE_ZERO).performClick()
                runOnIdle { tabsHolder.execute(makeCoverCommand()) }
                onNodeWithText(OUTER_SAVEABLE_ONE).assertDoesNotExist()
                runOnIdle { process.restart() }
                waitForIdle()
                runOnIdle { tabsHolder.execute(NavigationCommand.Pop()) }
                waitForIdle()
                then {
                    onNodeWithText(OUTER_SAVEABLE_ONE).assertExists()
                }
            }
        }
    }
    given(name = "вложенный контейнер ушёл на фоновую вкладку и вернулся") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(tabsHolder) }
                runOnIdle { tabsHolder.execute(makeOpenInnerInTabCommand()) }
                onNodeWithText(INNER_SAVEABLE_ZERO).performClick()
                runOnIdle { tabsHolder.execute(makeSelectProfileCommand()) }
                onNodeWithText(INNER_SAVEABLE_ONE).assertDoesNotExist()
                runOnIdle { tabsHolder.execute(makeSelectFeedCommand()) }
                waitForIdle()
                then {
                    onNodeWithText(INNER_SAVEABLE_ONE).assertExists()
                    onNodeWithText(OUTER_SAVEABLE_ZERO).assertExists()
                }
            }
        }
    }
    given(name = "контейнер закрыт и открыт заново") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(homeHolder) }
                runOnIdle { homeHolder.execute(makeOpenInnerCommand()) }
                onNodeWithText(INNER_SAVEABLE_ZERO).performClick()
                runOnIdle { homeHolder.execute(NavigationCommand.Pop()) }
                onNodeWithText(INNER_SAVEABLE_ONE).assertDoesNotExist()
                runOnIdle { homeHolder.execute(makeOpenInnerCommand()) }
                waitForIdle()
                then {
                    onNodeWithText(INNER_SAVEABLE_ZERO).assertExists()
                }
            }
        }
    }
    given(name = "состояние раскладки в слоте при смене вкладки в оболочку не попадает") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(tabsHolder, sceneStrategies = listOf(CountSceneStrategy())) }
                onNodeWithText(LAYOUT_ZERO).performClick()
                onNodeWithText(LAYOUT_ONE).assertExists()
                runOnIdle { tabsHolder.execute(makeSelectProfileCommand()) }
                waitForIdle()
                then {
                    onNodeWithText(LAYOUT_ZERO).assertExists()
                }
            }
        }
    }
})
