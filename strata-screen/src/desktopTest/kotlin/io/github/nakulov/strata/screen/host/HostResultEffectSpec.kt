package io.github.nakulov.strata.screen.host

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.runComposeUiTest
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.compose.LocalLifecycleOwner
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
class HostResultEffectSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val result = mockk<NavigationResult>()
    val receiver = mockk<NavigationResultReceiver> {
        every { hasPendingResult } returns flowOf(value = true)
        every { takeResult() } returns result
    }
    val resultConsumer = mockk<(NavigationResult) -> Unit>(relaxed = true)
    // Потребитель — значение rememberUpdatedState: Compose сравнивает его equals, это не вызов потребителя.
    excludeRecords { resultConsumer.equals(any()) }
    val hostOwner = mockk<LifecycleOwner>()
    val hostLifecycle = LifecycleRegistry.createUnsafe(hostOwner)

    given(name = "Activity видна, результат ждёт") {
        every { hostOwner.lifecycle } returns hostLifecycle
        hostLifecycle.currentState = Lifecycle.State.STARTED
        `when` {
            runComposeUiTest {
                setContent {
                    CompositionLocalProvider(LocalLifecycleOwner provides hostOwner) {
                        HostResultEffect(receiver = receiver, resultConsumer = resultConsumer)
                    }
                }
                waitForIdle()
            }
            then {
                verifySequence { resultConsumer(result) }
            }
        }
    }
    given(name = "Activity в фоне, результат ждёт") {
        every { hostOwner.lifecycle } returns hostLifecycle
        hostLifecycle.currentState = Lifecycle.State.CREATED
        `when` {
            runComposeUiTest {
                setContent {
                    CompositionLocalProvider(LocalLifecycleOwner provides hostOwner) {
                        HostResultEffect(receiver = receiver, resultConsumer = resultConsumer)
                    }
                }
                waitForIdle()
            }
            then {
                // Результат остаётся в дереве: его заберёт возврат Activity.
                verify(exactly = 0) { receiver.takeResult() }
                confirmVerified(resultConsumer)
            }
        }
    }
    given(name = "Activity вернулась из фона, результат ждёт") {
        every { hostOwner.lifecycle } returns hostLifecycle
        hostLifecycle.currentState = Lifecycle.State.CREATED
        `when` {
            runComposeUiTest {
                setContent {
                    CompositionLocalProvider(LocalLifecycleOwner provides hostOwner) {
                        HostResultEffect(receiver = receiver, resultConsumer = resultConsumer)
                    }
                }
                waitForIdle()
                runOnIdle { hostLifecycle.currentState = Lifecycle.State.STARTED }
                waitForIdle()
            }
            then {
                verifySequence { resultConsumer(result) }
            }
        }
    }
})
