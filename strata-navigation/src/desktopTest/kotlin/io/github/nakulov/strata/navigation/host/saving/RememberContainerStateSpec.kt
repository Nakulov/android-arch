package io.github.nakulov.strata.navigation.host.saving

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.saveable.LocalSaveableStateRegistry
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldThrowTest
import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
import io.github.nakulov.strata.navigation.host.StrataNavHost
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.mockk

@OptIn(ExperimentalTestApi::class)
class RememberContainerStateSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Мок без заглушек: предупреждение держателя роняет тест.
    val logger = mockk<StrataNavigationLogger>()

    shouldThrowTest<IllegalArgumentException>(options = TestOptions(name = "несохраняемое значение в оболочке")) {
        runComposeUiTest {
            setContent {
                CompositionLocalProvider(LocalSaveableStateRegistry provides makeRejectingRegistry()) {
                    StrataNavHost(makeUnsavableHolder(logger))
                }
            }
            waitForIdle()
        }
    }
    shouldThrowWithMessageTest<IllegalStateException>(message = NO_REGISTRY_MESSAGE) {
        runComposeUiTest {
            setContent {
                CompositionLocalProvider(LocalSaveableStateRegistry provides null) {
                    rememberContainerState()
                }
            }
            waitForIdle()
        }
    }
})
