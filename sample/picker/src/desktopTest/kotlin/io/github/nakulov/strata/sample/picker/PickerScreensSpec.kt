package io.github.nakulov.strata.sample.picker

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.host.StrataNavHost
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.test.testNavigationHolder
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class PickerScreensSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Main нужен StrataView и viewModelScope; на десктопе его нет — подмена до теста, как в WizardScreensSpec.
    Dispatchers.setMain(UnconfinedTestDispatcher())
    afterSpec { Dispatchers.resetMain() }

    // Мок без заглушек: предупреждение держателя роняет тест.
    val logger = mockk<StrataNavigationLogger>()
    val holder = testNavigationHolder(
        Screens(makePickerHostScreens()),
        PickerHostTestRoute,
        logger,
    )

    given(name = "выбор открыт через контракт с текущим цветом") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                onNodeWithText(OPEN_PICKER_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(SELECTED_TITLE_TEXT).assertExists()
                }
            }
        }
    }

    given(name = "выбран цвет") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                onNodeWithText(OPEN_PICKER_TEXT).performClick()
                onNodeWithText(PICK_GREEN_TEXT).performClick()
                onNodeWithText(TAKE_RESULT_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(PICKED_RESULT_TEXT).assertExists()
                }
            }
        }
    }

    given(name = "цвет сброшен") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                onNodeWithText(OPEN_PICKER_TEXT).performClick()
                onNodeWithText(CLEAR_TEXT).performClick()
                onNodeWithText(TAKE_RESULT_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(CLEARED_RESULT_TEXT).assertExists()
                }
            }
        }
    }
})
