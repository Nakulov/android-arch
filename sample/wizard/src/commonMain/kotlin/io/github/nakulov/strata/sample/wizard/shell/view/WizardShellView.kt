package io.github.nakulov.strata.sample.wizard.shell.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.nakulov.strata.navigation.host.containerPanel
import io.github.nakulov.strata.navigation.screen.ContainerScope
import io.github.nakulov.strata.sample.wizard.shell.view.model.WizardViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.view.StrataContainerView

private const val HEADER_PADDING = 16
private const val MARKS_PREFIX = "Мастер · отметок: "

// Оболочка мастера: заголовок со счётом общей фичи стоит на месте при переходах шагов, под ним — шаг.
internal class WizardShellView : StrataContainerView<WizardViewState, NoEvents, NoActions>() {

    @Composable
    override fun Content(
        scope: ContainerScope,
        state: WizardViewState,
        actions: NoActions,
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
                .background(Color.White),
        ) {
            BasicText(
                text = MARKS_PREFIX + state.marks,
                modifier = Modifier.containerPanel(scope)
                    .fillMaxWidth()
                    .background(Color.LightGray)
                    .padding(all = HEADER_PADDING.dp),
            )
            Box(modifier = Modifier.weight(weight = 1f)) {
                scope.Content()
            }
        }
    }
}
