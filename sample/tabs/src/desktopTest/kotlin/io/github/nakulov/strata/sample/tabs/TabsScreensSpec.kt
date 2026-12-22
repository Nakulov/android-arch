package io.github.nakulov.strata.sample.tabs

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import androidx.navigationevent.DirectNavigationEventInput
import androidx.navigationevent.NavigationEvent
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.host.StrataNavHost
import io.github.nakulov.strata.navigation.host.rememberNavigationHolder
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.test.process.TestProcess
import io.github.nakulov.strata.navigation.test.testNavigationHolder
import io.github.nakulov.strata.sample.tabs.shell.router.TabsRoute
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.comparables.shouldBeGreaterThan
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class TabsScreensSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Main нужен StrataView и viewModelScope; на десктопе его нет — подмена до теста, как в WizardScreensSpec.
    Dispatchers.setMain(UnconfinedTestDispatcher())
    afterSpec { Dispatchers.resetMain() }

    // Мок без заглушек: предупреждение держателя роняет тест.
    val logger = mockk<StrataNavigationLogger>()
    val holder = testNavigationHolder(
        Screens(createTabsScreens()),
        TabsRoute,
        logger,
    )

    given(name = "счёт в первой вкладке, переход во вторую и обратно") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                onNodeWithText(INCREMENT_TEXT).performClick()
                onNodeWithText(SECOND_TAB_TEXT).performClick()
                onNodeWithText(FIRST_TAB_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(FIRST_ROOT_TEXT).assertExists()
                    onNodeWithText(COUNT_ONE_TEXT).assertExists()
                }
            }
        }
    }

    given(name = "переход вглубь и повторный тап по активной вкладке") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                onNodeWithText(DEEPER_TEXT).performClick()
                onNodeWithText(FIRST_TAB_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(FIRST_ROOT_TEXT).assertExists()
                    onNodeWithText(FIRST_DEEPER_TEXT).assertDoesNotExist()
                }
            }
        }
    }

    given(name = "переход вглубь в двух вкладках") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                onNodeWithText(DEEPER_TEXT).performClick()
                onNodeWithText(SECOND_TAB_TEXT).performClick()
                onNodeWithText(SECOND_ROOT_TEXT).assertExists()
                onNodeWithText(DEEPER_TEXT).performClick()
                onNodeWithText(FIRST_TAB_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(FIRST_DEEPER_TEXT).assertExists()
                    onNodeWithText(SECOND_DEEPER_TEXT).assertDoesNotExist()
                }
            }
        }
    }

    given(name = "«назад» на корне нестартовой вкладки") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                onNodeWithText(SECOND_TAB_TEXT).performClick()
                runOnIdle { holder.back() }
                waitForIdle()
                then {
                    onNodeWithText(FIRST_ROOT_TEXT).assertExists()
                    onNodeWithText(SECOND_ROOT_TEXT).assertDoesNotExist()
                    onNodeWithText(FIRST_TAB_TEXT).assertIsSelected()
                    onNodeWithText(SECOND_TAB_TEXT).assertIsNotSelected()
                }
            }
        }
    }

    given(name = "счёт на второй вкладке, затем процесс убит и восстановлен") {
        val process = TestProcess()
        `when` {
            runComposeUiTest {
                setContent {
                    process.Content {
                        StrataNavHost(
                            rememberNavigationHolder(
                                Screens(createTabsScreens()),
                                TabsRoute,
                                logger,
                            ),
                        )
                    }
                }
                onNodeWithText(SECOND_TAB_TEXT).performClick()
                onNodeWithText(INCREMENT_TEXT).performClick()
                runOnIdle { process.restart() }
                waitForIdle()
                then {
                    onNodeWithText(SECOND_ROOT_TEXT).assertExists()
                    onNodeWithText(COUNT_ONE_TEXT).assertExists()
                    onNodeWithText(SECOND_TAB_TEXT).assertIsSelected()
                    onNodeWithText(FIRST_TAB_TEXT).assertIsNotSelected()
                }
            }
        }
    }

    given(name = "заметка из вкладки") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                onNodeWithText(OPEN_NOTE_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(NOTE_TEXT).assertExists()
                    onNodeWithText(FIRST_ROOT_TEXT).assertExists()
                    onNodeWithText(SECOND_TAB_TEXT).assertExists()
                }
            }
        }
    }

    given(name = "заметка закрыта") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                onNodeWithText(OPEN_NOTE_TEXT).performClick()
                onNodeWithText(CLOSE_NOTE_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(NOTE_TEXT).assertDoesNotExist()
                    onNodeWithText(FIRST_ROOT_TEXT).assertExists()
                }
            }
        }
    }

    given(name = "жест «назад» на глубине — страница уходит вбок") {
        val backInput = DirectNavigationEventInput()
        `when` {
            runComposeUiTest {
                setContent {
                    BackInputEffect(backInput)
                    StrataNavHost(holder)
                }
                onNodeWithText(DEEPER_TEXT).performClick()
                waitForIdle()
                val settledBounds = onNodeWithText(FIRST_DEEPER_TEXT).getUnclippedBoundsInRoot()
                backInput.backStarted(NavigationEvent())
                backInput.backProgressed(NavigationEvent(progress = 0.5f))
                waitForIdle()
                then {
                    val draggedBounds = onNodeWithText(FIRST_DEEPER_TEXT).getUnclippedBoundsInRoot()
                    draggedBounds.left shouldBeGreaterThan settledBounds.left
                    onNodeWithText(FIRST_ROOT_TEXT).assertExists()
                }
            }
        }
    }

    given(name = "«назад» на глубине — страница закрыта") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                onNodeWithText(DEEPER_TEXT).performClick()
                runOnIdle { holder.back() }
                waitForIdle()
                then {
                    onNodeWithText(FIRST_ROOT_TEXT).assertExists()
                    onNodeWithText(FIRST_DEEPER_TEXT).assertDoesNotExist()
                }
            }
        }
    }
})
