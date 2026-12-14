package io.github.nakulov.strata.navigation.host

import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
import io.github.nakulov.strata.navigation.screen.makeSlotScope
import io.kotest.core.spec.style.BehaviorSpec

private const val NO_PANEL_TRANSITION_MESSAGE =
    "Нет перехода панели: containerPanel работает только в оболочке StrataNavHost"

@OptIn(ExperimentalTestApi::class)
class ContainerPanelSpec : BehaviorSpec({
    shouldThrowWithMessageTest<IllegalStateException>(message = NO_PANEL_TRANSITION_MESSAGE) {
        runComposeUiTest {
            setContent { Box(modifier = Modifier.containerPanel(makeSlotScope(shownSlots = mutableSetOf()))) }
            waitForIdle()
        }
    }
})
