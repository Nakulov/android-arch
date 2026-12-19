package io.github.nakulov.strata.sample.wizard.shell

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import io.github.nakulov.strata.navigation.host.containerPanel
import io.github.nakulov.strata.navigation.screen.ContainerScope

// Оболочка мастера: заголовок — экран оболочки, панель на месте при переходах шагов; под ним — шаг. Заголовок
// рисуется раньше шага: ViewModel оболочки создана до того, как шаг её достаёт.
@Composable
internal fun WizardShell(scope: ContainerScope) {
    val shellScreen = remember { WizardShellScreen() }
    Column(
        modifier = Modifier.fillMaxSize()
            .background(Color.White),
    ) {
        Box(modifier = Modifier.containerPanel(scope)) {
            shellScreen.Content()
        }
        Box(modifier = Modifier.weight(weight = 1f)) {
            scope.Content()
        }
    }
}
