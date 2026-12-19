package io.github.nakulov.strata.sample.windows

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.click
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.host.StrataNavHost
import io.github.nakulov.strata.navigation.host.rememberNavigationHolder
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.test.process.TestProcess
import io.github.nakulov.strata.navigation.test.testNavigationHolder
import io.github.nakulov.strata.sample.windows.main.router.WindowOpener
import io.github.nakulov.strata.sample.windows.main.router.WindowsRoute
import io.github.nakulov.strata.sample.windows.page.router.PageRoute
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.mockk
import io.mockk.verifySequence
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class WindowsScreensSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Main нужен StrataView и viewModelScope; на десктопе его нет — подмена до теста, как в CounterScreenSpec.
    Dispatchers.setMain(UnconfinedTestDispatcher())
    afterSpec { Dispatchers.resetMain() }

    val opener = mockk<WindowOpener>(relaxUnitFun = true)
    val pageLogger = mockk<StrataNavigationLogger>(relaxUnitFun = true)
    // Мок без заглушек: предупреждение держателя роняет тест.
    val holderLogger = mockk<StrataNavigationLogger>()
    val holder = testNavigationHolder(
        Screens(createWindowsScreens(opener, pageLogger)),
        WindowsRoute,
        holderLogger,
    )

    given(name = "новое окно") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                onNodeWithText(OPEN_WINDOW_TEXT).performClick()
                waitForIdle()
            }
            then {
                verifySequence { opener.open(PageRoute(number = FIRST_PAGE)) }
            }
        }
    }

    given(name = "страница и следующая страница в том же окне") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                onNodeWithText(OPEN_PAGE_TEXT).performClick()
                onNodeWithText(NEXT_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(SECOND_PAGE_TEXT).assertExists()
                }
            }
        }
    }

    given(name = "страница закрыта «назад»") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                onNodeWithText(OPEN_PAGE_TEXT).performClick()
                waitForIdle()
                holder.back()
                waitForIdle()
            }
            then {
                verifySequence { pageLogger.warn(FIRST_PAGE_CLEARED_TEXT) }
            }
        }
    }

    given(name = "диалог показан и закрыт касанием вне него") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                onNodeWithText(SHOW_DIALOG_TEXT).performClick()
                waitForIdle()
                onNodeWithText(DIALOG_TEXT).assertExists()
                onAllNodes(isRoot())
                    .onFirst()
                    .performTouchInput { click(position = Offset.Zero) }
                waitForIdle()
                then {
                    onNodeWithText(DIALOG_TEXT).assertDoesNotExist()
                }
            }
        }
    }

    given(name = "диалог закрыт кнопкой") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                onNodeWithText(SHOW_DIALOG_TEXT).performClick()
                onNodeWithText(CLOSE_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(DIALOG_TEXT).assertDoesNotExist()
                    onNodeWithText(SHOW_DIALOG_TEXT).assertExists()
                }
            }
        }
    }

    given(name = "текст в поле ввода") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                onNodeWithText(INPUT_HINT_TEXT).performTextReplacement(TYPED_TEXT)
                waitForIdle()
                then {
                    onNodeWithText(TYPED_TEXT).assertExists()
                }
            }
        }
    }

    given(name = "текст в поле после возврата со страницы") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                onNodeWithText(INPUT_HINT_TEXT).performTextReplacement(TYPED_TEXT)
                onNodeWithText(OPEN_PAGE_TEXT).performClick()
                waitForIdle()
                holder.back()
                waitForIdle()
                then {
                    onNodeWithText(TYPED_TEXT).assertExists()
                }
            }
        }
    }

    given(name = "текст в поле после убийства процесса") {
        val process = TestProcess()
        `when` {
            runComposeUiTest {
                setContent {
                    process.Content {
                        StrataNavHost(
                            rememberNavigationHolder(
                                Screens(createWindowsScreens(opener, pageLogger)),
                                WindowsRoute,
                                holderLogger,
                            ),
                        )
                    }
                }
                onNodeWithText(INPUT_HINT_TEXT).performTextReplacement(TYPED_TEXT)
                runOnIdle { process.restart() }
                waitForIdle()
                then {
                    onNodeWithText(TYPED_TEXT).assertExists()
                }
            }
        }
    }
})
