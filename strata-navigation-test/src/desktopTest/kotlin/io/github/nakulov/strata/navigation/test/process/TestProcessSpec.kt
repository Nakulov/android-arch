package io.github.nakulov.strata.navigation.test.process

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.host.StrataNavHost
import io.github.nakulov.strata.navigation.host.rememberNavigationHolder
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.test.SampleRoute
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.mockk

@OptIn(ExperimentalTestApi::class)
class TestProcessSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Мок без заглушек: предупреждение держателя роняет тест.
    val logger = mockk<StrataNavigationLogger>()
    val process = TestProcess()

    given(name = "процесс работает без перезапуска") {
        `when` {
            runComposeUiTest {
                setContent { process.Content { ProcessProbe() } }
                onNodeWithText(INCREMENT_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(SAVEABLE_ONE_TEXT).assertExists()
                    onNodeWithText(REMEMBERED_ONE_TEXT).assertExists()
                    onNodeWithText(VIEW_MODEL_ONE_TEXT).assertExists()
                }
            }
        }
    }

    given(name = "процесс перезапущен — осталось только сохранённое") {
        `when` {
            runComposeUiTest {
                setContent { process.Content { ProcessProbe() } }
                onNodeWithText(INCREMENT_TEXT).performClick()
                runOnIdle { process.restart() }
                waitForIdle()
                then {
                    onNodeWithText(SAVEABLE_ONE_TEXT).assertExists()
                    onNodeWithText(REMEMBERED_ZERO_TEXT).assertExists()
                    onNodeWithText(VIEW_MODEL_ZERO_TEXT).assertExists()
                }
            }
        }
    }

    given(name = "процесс перезапущен дважды подряд") {
        `when` {
            runComposeUiTest {
                setContent { process.Content { ProcessProbe() } }
                onNodeWithText(INCREMENT_TEXT).performClick()
                runOnIdle { process.restart() }
                onNodeWithText(INCREMENT_TEXT).performClick()
                runOnIdle { process.restart() }
                waitForIdle()
                then {
                    onNodeWithText(SAVEABLE_TWO_TEXT).assertExists()
                    onNodeWithText(REMEMBERED_ZERO_TEXT).assertExists()
                    onNodeWithText(VIEW_MODEL_ZERO_TEXT).assertExists()
                }
            }
        }
    }

    given(name = "открыт второй экран, процесс перезапущен") {
        `when` {
            runComposeUiTest {
                setContent {
                    process.Content {
                        StrataNavHost(
                            rememberNavigationHolder(
                                makeStackScreens(),
                                SampleRoute.First,
                                logger,
                            ),
                        )
                    }
                }
                onNodeWithText(OPEN_SECOND_TEXT).performClick()
                runOnIdle { process.restart() }
                waitForIdle()
                then {
                    onNodeWithText(SECOND_TEXT).assertExists()
                    onNodeWithText(OPEN_SECOND_TEXT).assertDoesNotExist()
                }
            }
        }
    }

    shouldThrowWithMessageTest<IllegalStateException>(message = RESTART_IN_PROGRESS_TEXT) {
        process.restart()
        process.restart()
    }
})
