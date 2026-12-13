package io.github.nakulov.strata.screen.visibility

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.runComposeUiTest
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.compose.LocalLifecycleOwner
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.host.LocalNavHostLifecycleOwner
import io.github.nakulov.strata.screen.viewmodel.VisibilityReason
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.every
import io.mockk.excludeRecords
import io.mockk.mockk
import io.mockk.verifySequence

@OptIn(ExperimentalTestApi::class)
class VisibilityEffectSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val visibleAction = mockk<() -> Unit>(relaxed = true)
    val hiddenConsumer = mockk<(VisibilityReason) -> Unit>(relaxed = true)
    excludeRecords {
        visibleAction.equals(any())
        hiddenConsumer.equals(any())
    }
    val isShown = mutableStateOf(value = true)
    val hostLifecycle = mockk<Lifecycle> {
        every { currentState } returns Lifecycle.State.RESUMED
    }
    val hostOwner = mockk<LifecycleOwner> {
        every { lifecycle } returns hostLifecycle
    }
    val screenOwner = mockk<LifecycleOwner>()
    val screenLifecycle = LifecycleRegistry.createUnsafe(screenOwner)

    given(name = "экран показан и снят из композиции") {
        `when` {
            runComposeUiTest {
                setContent {
                    VisibilityHost(
                        isShown = isShown.value,
                        visibleAction = visibleAction,
                        hiddenConsumer = hiddenConsumer,
                    )
                }
                waitForIdle()
                isShown.value = false
                waitForIdle()
            }
            then {
                verifySequence {
                    visibleAction()
                    hiddenConsumer(VisibilityReason.Navigation)
                }
            }
        }
    }
    given(name = "в хосте навигации lifecycle экрана остановлен, хост работает") {
        every { screenOwner.lifecycle } returns screenLifecycle
        screenLifecycle.currentState = Lifecycle.State.RESUMED
        `when` {
            runComposeUiTest {
                setContent {
                    CompositionLocalProvider(
                        LocalNavHostLifecycleOwner provides hostOwner,
                        LocalLifecycleOwner provides screenOwner,
                    ) {
                        VisibilityHost(
                            isShown = isShown.value,
                            visibleAction = visibleAction,
                            hiddenConsumer = hiddenConsumer,
                        )
                    }
                }
                waitForIdle()
                runOnIdle { screenLifecycle.currentState = Lifecycle.State.CREATED }
                waitForIdle()
            }
            then {
                verifySequence {
                    visibleAction()
                    hiddenConsumer(VisibilityReason.Navigation)
                }
            }
        }
    }
    given(name = "вне хоста навигации lifecycle экрана остановлен") {
        every { screenOwner.lifecycle } returns screenLifecycle
        screenLifecycle.currentState = Lifecycle.State.RESUMED
        `when` {
            runComposeUiTest {
                setContent {
                    CompositionLocalProvider(LocalLifecycleOwner provides screenOwner) {
                        VisibilityHost(
                            isShown = isShown.value,
                            visibleAction = visibleAction,
                            hiddenConsumer = hiddenConsumer,
                        )
                    }
                }
                waitForIdle()
                runOnIdle { screenLifecycle.currentState = Lifecycle.State.CREATED }
                waitForIdle()
            }
            then {
                verifySequence {
                    visibleAction()
                    hiddenConsumer(VisibilityReason.AppForeground)
                }
            }
        }
    }
})
