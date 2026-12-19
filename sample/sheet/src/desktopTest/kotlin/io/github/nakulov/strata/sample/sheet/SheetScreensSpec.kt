package io.github.nakulov.strata.sample.sheet

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.host.StrataNavHost
import io.github.nakulov.strata.navigation.host.rememberNavigationHolder
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.material3.scene.rememberBottomSheetStrategy
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.test.process.TestProcess
import io.github.nakulov.strata.navigation.test.testNavigationHolder
import io.github.nakulov.strata.sample.sheet.home.router.SheetHomeRoute
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class SheetScreensSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Main нужен StrataView и viewModelScope; на десктопе его нет — подмена до теста, как в WizardScreensSpec.
    Dispatchers.setMain(UnconfinedTestDispatcher())
    afterSpec { Dispatchers.resetMain() }

    // Мок без заглушек: предупреждение держателя роняет тест.
    val logger = mockk<StrataNavigationLogger>()
    val holder = testNavigationHolder(
        Screens(createSheetScreens()),
        SheetHomeRoute,
        logger,
    )

    given(name = "sheet открыт, счёт изменён") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder, sceneStrategies = listOf(rememberBottomSheetStrategy())) }
                onNodeWithText(OPEN_SHEET_TEXT).performClick()
                onNodeWithText(INCREMENT_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(COUNT_ONE_TEXT).assertExists()
                    onNodeWithText(NO_RESULT_TEXT).assertExists()
                }
            }
        }
    }

    given(name = "sheet завершён — экран под ним показывает результат") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder, sceneStrategies = listOf(rememberBottomSheetStrategy())) }
                onNodeWithText(OPEN_SHEET_TEXT).performClick()
                onNodeWithText(INCREMENT_TEXT).performClick()
                onNodeWithText(FINISH_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(COUNT_ONE_TEXT).assertDoesNotExist()
                    onNodeWithText(RESULT_ONE_TEXT).assertExists()
                }
            }
        }
    }

    given(name = "sheet завершён, затем процесс убит и восстановлен") {
        val process = TestProcess()
        `when` {
            runComposeUiTest {
                setContent {
                    process.Content {
                        StrataNavHost(
                            rememberNavigationHolder(
                                Screens(createSheetScreens()),
                                SheetHomeRoute,
                                logger,
                            ),
                            sceneStrategies = listOf(rememberBottomSheetStrategy()),
                        )
                    }
                }
                onNodeWithText(OPEN_SHEET_TEXT).performClick()
                onNodeWithText(INCREMENT_TEXT).performClick()
                onNodeWithText(FINISH_TEXT).performClick()
                runOnIdle { process.restart() }
                waitForIdle()
                then {
                    onNodeWithText(RESULT_ONE_TEXT).assertExists()
                }
            }
        }
    }
})
