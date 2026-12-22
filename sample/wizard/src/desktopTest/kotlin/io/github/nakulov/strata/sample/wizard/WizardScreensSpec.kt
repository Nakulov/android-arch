package io.github.nakulov.strata.sample.wizard

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import androidx.navigationevent.DirectNavigationEventInput
import androidx.navigationevent.NavigationEvent
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.host.StrataNavHost
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.screen.screen
import io.github.nakulov.strata.navigation.test.process.TestProcess
import io.github.nakulov.strata.navigation.test.testNavigationHolder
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
class WizardScreensSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Main нужен StrataView оболочки (события на Dispatchers.Main.immediate) и viewModelScope; на десктопе его нет —
    // подмена до теста, как в StrataScreenSpec.
    Dispatchers.setMain(UnconfinedTestDispatcher())
    afterSpec { Dispatchers.resetMain() }

    // Мок без заглушек: предупреждение держателя роняет тест.
    val logger = mockk<StrataNavigationLogger>()
    val screens = Screens(createWizardScreens() + screen<HostTestRoute> { _ -> ResultTestScreen() })
    val holder = testNavigationHolder(
        screens,
        HostTestRoute,
        logger,
    )

    given(name = "отметка на первом шаге, переход к третьему через шаг-диалог") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                onNodeWithText(OPEN_WIZARD_TEXT).performClick()
                onNodeWithText(FIRST_MARK_TEXT).performClick()
                onNodeWithText(FIRST_NEXT_TEXT).performClick()
                onNodeWithText(SECOND_NEXT_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(THIRD_MARKS_ONE_TEXT).assertExists()
                    onNodeWithText(HEADER_MARKS_ONE_TEXT).assertExists()
                }
            }
        }
    }

    given(name = "отметка в шаге-диалоге") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                onNodeWithText(OPEN_WIZARD_TEXT).performClick()
                onNodeWithText(FIRST_NEXT_TEXT).performClick()
                onNodeWithText(SECOND_MARK_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(SECOND_MARKS_ONE_TEXT).assertExists()
                    onNodeWithText(HEADER_MARKS_ONE_TEXT).assertExists()
                }
            }
        }
    }

    given(name = "«назад» со второго шага и снова «далее»") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                onNodeWithText(OPEN_WIZARD_TEXT).performClick()
                onNodeWithText(FIRST_NEXT_TEXT).performClick()
                onNodeWithText(SECOND_MARK_TEXT).performClick()
                runOnIdle { holder.back() }
                onNodeWithText(SECOND_MARKS_ONE_TEXT).assertDoesNotExist()
                onNodeWithText(FIRST_NEXT_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(SECOND_MARKS_ONE_TEXT).assertExists()
                    onNodeWithText(HEADER_MARKS_ONE_TEXT).assertExists()
                }
            }
        }
    }

    given(name = "мастер завершён, экран под ним забирает результат") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                onNodeWithText(OPEN_WIZARD_TEXT).performClick()
                onNodeWithText(FIRST_MARK_TEXT).performClick()
                onNodeWithText(FIRST_NEXT_TEXT).performClick()
                onNodeWithText(SECOND_NEXT_TEXT).performClick()
                onNodeWithText(THIRD_FINISH_TEXT).performClick()
                onNodeWithText(TAKE_RESULT_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(RESULT_TEXT).assertExists()
                    onNodeWithText(HEADER_MARKS_ONE_TEXT).assertDoesNotExist()
                }
            }
        }
    }

    given(name = "отметка на первом шаге, затем процесс убит и восстановлен") {
        val process = TestProcess()
        `when` {
            runComposeUiTest {
                setProcessHost(process, screens, logger)
                onNodeWithText(OPEN_WIZARD_TEXT).performClick()
                onNodeWithText(FIRST_MARK_TEXT).performClick()
                runOnIdle { process.restart() }
                waitForIdle()
                then {
                    onNodeWithText(FIRST_NEXT_TEXT).assertExists()
                    onNodeWithText(HEADER_MARKS_ONE_TEXT).assertExists()
                }
            }
        }
    }

    given(name = "отметки на двух шагах, затем процесс убит и восстановлен на шаге-диалоге") {
        val process = TestProcess()
        `when` {
            runComposeUiTest {
                setProcessHost(process, screens, logger)
                onNodeWithText(OPEN_WIZARD_TEXT).performClick()
                onNodeWithText(FIRST_MARK_TEXT).performClick()
                onNodeWithText(FIRST_NEXT_TEXT).performClick()
                onNodeWithText(SECOND_MARK_TEXT).performClick()
                runOnIdle { process.restart() }
                waitForIdle()
                then {
                    onNodeWithText(SECOND_MARKS_TWO_TEXT).assertExists()
                    onNodeWithText(HEADER_MARKS_TWO_TEXT).assertExists()
                }
            }
        }
    }

    given(name = "жест «назад» на первом шаге — мастер уходит вниз") {
        val backInput = DirectNavigationEventInput()
        `when` {
            runComposeUiTest {
                setContent {
                    BackInputEffect(backInput)
                    StrataNavHost(holder)
                }
                onNodeWithText(OPEN_WIZARD_TEXT).performClick()
                waitForIdle()
                val settledBounds = onNodeWithText(FIRST_NEXT_TEXT).getUnclippedBoundsInRoot()
                backInput.backStarted(NavigationEvent())
                backInput.backProgressed(NavigationEvent(progress = 0.5f))
                waitForIdle()
                then {
                    val draggedBounds = onNodeWithText(FIRST_NEXT_TEXT).getUnclippedBoundsInRoot()
                    draggedBounds.top shouldBeGreaterThan settledBounds.top
                    onNodeWithText(OPEN_WIZARD_TEXT).assertExists()
                }
            }
        }
    }
})
