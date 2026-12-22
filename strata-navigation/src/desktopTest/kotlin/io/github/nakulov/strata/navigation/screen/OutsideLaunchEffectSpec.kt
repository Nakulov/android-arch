package io.github.nakulov.strata.navigation.screen

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.test.process.TestProcess
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.excludeRecords
import io.mockk.mockk
import io.mockk.verifySequence

@OptIn(ExperimentalTestApi::class)
class OutsideLaunchEffectSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val launchAction = mockk<() -> Unit>(relaxed = true)
    // Действие — значение rememberUpdatedState: Compose сравнивает его equals, это не вызов действия.
    excludeRecords { launchAction.equals(any()) }
    val process = TestProcess()

    given(name = "запись показана") {
        `when` {
            runComposeUiTest {
                setContent { process.Content { OutsideLaunchEffect(launchAction) } }
                waitForIdle()
            }
            then {
                verifySequence { launchAction() }
            }
        }
    }
    given(name = "процесс убит после запуска") {
        `when` {
            runComposeUiTest {
                setContent { process.Content { OutsideLaunchEffect(launchAction) } }
                runOnIdle { process.restart() }
                waitForIdle()
            }
            then {
                // Ответ придёт в восстановленный лаунчер: второго запуска нет.
                verifySequence { launchAction() }
            }
        }
    }
})
