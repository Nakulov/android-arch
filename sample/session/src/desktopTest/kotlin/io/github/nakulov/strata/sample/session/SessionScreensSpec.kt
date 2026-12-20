package io.github.nakulov.strata.sample.session

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.host.StrataNavHost
import io.github.nakulov.strata.navigation.host.rememberNavigationHolder
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.test.process.TestProcess
import io.github.nakulov.strata.navigation.test.testNavigationHolder
import io.github.nakulov.strata.sample.session.login.router.LoginRoute
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class SessionScreensSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Main нужен StrataView и viewModelScope; на десктопе его нет — подмена до теста, как в CounterScreenSpec.
    Dispatchers.setMain(UnconfinedTestDispatcher())
    afterSpec { Dispatchers.resetMain() }

    // Мок без заглушек: предупреждение держателя роняет тест.
    val logger = mockk<StrataNavigationLogger>()
    val holder = testNavigationHolder(
        Screens(createSessionScreens()),
        LoginRoute,
        logger,
    )

    given(name = "пояснение раскрыто") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                onNodeWithText(HINT_TEXT).assertDoesNotExist()
                onNodeWithText(SHOW_HINT_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(LOGIN_TITLE_TEXT).assertExists()
                    onNodeWithText(HINT_TEXT).assertExists()
                    onNodeWithText(SHOW_HINT_TEXT).assertDoesNotExist()
                }
            }
        }
    }

    given(name = "пояснение раскрыто и спрятано") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                onNodeWithText(SHOW_HINT_TEXT).performClick()
                waitForIdle()
                onNodeWithText(HIDE_HINT_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(HINT_TEXT).assertDoesNotExist()
                    onNodeWithText(SHOW_HINT_TEXT).assertExists()
                }
            }
        }
    }

    given(name = "раскрытое пояснение после убийства процесса") {
        val process = TestProcess()
        `when` {
            runComposeUiTest {
                setContent {
                    process.Content {
                        StrataNavHost(
                            rememberNavigationHolder(
                                Screens(createSessionScreens()),
                                LoginRoute,
                                logger,
                            ),
                        )
                    }
                }
                onNodeWithText(SHOW_HINT_TEXT).performClick()
                runOnIdle { process.restart() }
                waitForIdle()
                then {
                    onNodeWithText(HINT_TEXT).assertExists()
                }
            }
        }
    }
})
