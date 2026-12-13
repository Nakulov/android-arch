package io.github.nakulov.strata.screen.visibility

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.screen.viewmodel.VisibilityReason
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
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
})
