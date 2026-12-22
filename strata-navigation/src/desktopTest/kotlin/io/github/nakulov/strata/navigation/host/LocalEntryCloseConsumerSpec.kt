package io.github.nakulov.strata.navigation.host

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.StrataNavigationTestApi
import io.github.nakulov.strata.navigation.TestRoute
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.createDetachedNavigationHolder
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.screen.LocalEntryCloseConsumer
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.mockk

@OptIn(ExperimentalTestApi::class, StrataNavigationTestApi::class)
class LocalEntryCloseConsumerSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Мок без заглушек: предупреждение держателя роняет тест.
    val logger = mockk<StrataNavigationLogger>()
    val holder = createDetachedNavigationHolder(
        makeCloseScreens(),
        TestRoute.Home,
        logger,
    )

    given(name = "запись закрыта ответом из своей композиции") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                runOnIdle { holder.execute(NavigationCommand.Push(route = TestRoute.Picker)) }
                onNodeWithText(CLOSE_PICKER_TEXT).performClick()
                waitForIdle()
            }
            then {
                // id записи главного выдаёт держатель: проверяется, что выбор снят, а ответ ждёт хоста.
                val state = holder.state
                    .value
                state shouldBe makeCloseAnsweredState(
                    state.root
                        .first()
                        .id,
                )
            }
        }
    }
    shouldThrowWithMessageTest<IllegalStateException>(message = NO_CLOSE_CONSUMER_MESSAGE) {
        runComposeUiTest {
            setContent { LocalEntryCloseConsumer.current }
        }
    }
})
