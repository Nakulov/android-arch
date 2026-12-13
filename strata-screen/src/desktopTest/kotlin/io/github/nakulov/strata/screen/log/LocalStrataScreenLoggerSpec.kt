package io.github.nakulov.strata.screen.log

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.kotest.core.spec.style.BehaviorSpec

@OptIn(ExperimentalTestApi::class)
class LocalStrataScreenLoggerSpec : BehaviorSpec({
    given(name = "приложение не задало лог") {
        `when` {
            then {
                runComposeUiTest {
                    setContent { LoggerName() }
                    onNodeWithText(STDERR_LOGGER_NAME).assertExists()
                }
            }
        }
    }
})
