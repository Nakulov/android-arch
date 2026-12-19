package io.github.nakulov.strata.sample.wizard.shell.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.nakulov.strata.sample.wizard.shell.view.model.WizardViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.view.StrataView

private const val HEADER_PADDING = 16
private const val MARKS_PREFIX = "Мастер · отметок: "

// Заголовок мастера: счёт общей фичи — шаги меняют его, оболочка показывает.
internal class WizardShellView : StrataView<WizardViewState, NoEvents, NoActions>() {

    @Composable
    override fun Content(state: WizardViewState, actions: NoActions) {
        BasicText(
            text = MARKS_PREFIX + state.marks,
            modifier = Modifier.fillMaxWidth()
                .background(Color.LightGray)
                .padding(all = HEADER_PADDING.dp),
        )
    }
}
