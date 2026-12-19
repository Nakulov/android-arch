package io.github.nakulov.strata.sample.app.desktop

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.confirmVerified
import io.mockk.mockk
import io.mockk.verifySequence

@OptIn(ExperimentalTestApi::class)
class WindowContentSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val rootBackAction = mockk<() -> Unit>(relaxed = true)
    val screens = makeWindowTestScreens()
    val backInput = AppBackInput()

    given(name = "«назад» на корне окна") {
        `when` {
            runComposeUiTest {
                setContent {
                    AppBackInputEffect(backInput)
                    WindowContent(
                        screens,
                        WindowTestRoute(number = 1),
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
                        WindowTestRoute(number = 1),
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
