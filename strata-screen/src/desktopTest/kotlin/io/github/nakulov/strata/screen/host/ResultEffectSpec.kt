package io.github.nakulov.strata.screen.host

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.NavigationResult
import io.github.nakulov.strata.navigation.holder.NavigationResultReceiver
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.excludeRecords
import io.mockk.mockk
import io.mockk.verify
import io.mockk.verifySequence
import kotlinx.coroutines.flow.flowOf

@OptIn(ExperimentalTestApi::class)
class ResultEffectSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val result = mockk<NavigationResult>()
    val receiver = mockk<NavigationResultReceiver> {
        every { hasPendingResult } returns flowOf(value = true)
        every { takeResult() } returns result
    }
    val resultConsumer = mockk<(NavigationResult) -> Unit>(relaxed = true)
    // Потребитель — значение rememberUpdatedState: Compose сравнивает его equals, это не вызов потребителя.
    excludeRecords { resultConsumer.equals(any()) }

    given(name = "экран виден, результат ждёт") {
        `when` {
            runComposeUiTest {
                setContent {
                    ResultEffect(isVisible = true, receiver = receiver, resultConsumer = resultConsumer)
                }
                waitForIdle()
            }
            then {
                verifySequence { resultConsumer(result) }
            }
        }
    }
    given(name = "экран скрыт, результат ждёт") {
        `when` {
            runComposeUiTest {
                setContent {
                    ResultEffect(isVisible = false, receiver = receiver, resultConsumer = resultConsumer)
                }
                waitForIdle()
            }
            then {
                // Результат остаётся в приёмнике: его заберёт показ экрана.
                verify(exactly = 0) { receiver.takeResult() }
                confirmVerified(resultConsumer)
            }
        }
    }
})
