package io.github.nakulov.strata.sample.app.desktop

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.sample.windows.WindowOpener
import io.github.nakulov.strata.sample.windows.WindowsRoute
import io.github.nakulov.strata.sample.windows.createWindowsScreens
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.confirmVerified
import io.mockk.mockk
import io.mockk.verifySequence

@OptIn(ExperimentalTestApi::class)
class WindowContentSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val rootBackAction = mockk<() -> Unit>(relaxed = true)
    val opener = mockk<WindowOpener>()
    val pageLogger = mockk<StrataNavigationLogger>(relaxUnitFun = true)
    val screens = Screens(createWindowsScreens(opener, pageLogger))
    val backInput = AppBackInput()

    given(name = "«назад» на корне окна") {
        `when` {
            runComposeUiTest {
                setContent {
                    AppBackInputEffect(backInput)
                    WindowContent(
                        screens,
                        WindowsRoute.Page(number = 1),
                        rootBackAction,
                    )
                }
                waitForIdle()
                backInput.back()
                waitForIdle()
            }
            then {
                verifySequence { rootBackAction() }
            }
        }
    }

    given(name = "«назад» над второй страницей окна") {
        `when` {
            runComposeUiTest {
                setContent {
                    AppBackInputEffect(backInput)
                    WindowContent(
                        screens,
                        WindowsRoute.Page(number = 1),
                        rootBackAction,
                    )
                }
                onNodeWithText(PAGE_NEXT).performClick()
                waitForIdle()
                backInput.back()
                waitForIdle()
                then {
                    onNodeWithText(FIRST_PAGE_TITLE).assertExists()
                    onNodeWithText(SECOND_PAGE_TITLE).assertDoesNotExist()
                    confirmVerified(rootBackAction)
                }
            }
        }
    }
})
