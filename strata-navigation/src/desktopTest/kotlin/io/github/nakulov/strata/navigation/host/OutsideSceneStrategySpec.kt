package io.github.nakulov.strata.navigation.host

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.TestRoute
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.mockk

@OptIn(ExperimentalTestApi::class)
class OutsideSceneStrategySpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Мок без заглушек: предупреждение держателя роняет тест.
    val logger = mockk<StrataNavigationLogger>()

    given(name = "запись чужой Activity над экраном") {
        val holder = makeOutsideHolder(TestRoute.Home, logger)
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                runOnIdle { holder.execute(NavigationCommand.Push(route = TestRoute.Picker)) }
                waitForIdle()
                then {
                    // Открывший остаётся на экране: на всё окно он ушёл бы после перехода.
                    onNodeWithText(OUTSIDE_HOME_TEXT).assertExists()
                    onNodeWithText(OUTSIDE_TEXT).assertExists()
                }
            }
        }
    }
    given(name = "запись чужой Activity одна в стеке") {
        val holder = makeOutsideHolder(TestRoute.Picker, logger)
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                waitForIdle()
                then {
                    onNodeWithText(OUTSIDE_TEXT).assertExists()
                }
            }
        }
    }
})
