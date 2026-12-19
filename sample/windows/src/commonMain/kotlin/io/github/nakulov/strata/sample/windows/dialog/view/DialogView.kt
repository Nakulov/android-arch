package io.github.nakulov.strata.sample.windows.dialog.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.nakulov.strata.sample.windows.dialog.view.model.DialogViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView

private const val SCREEN_PADDING = 16
private const val CLOSE = "Закрыть"

// Фон свой: DialogPresentation показывает содержимое без подложки.
internal class DialogView : StrataView<DialogViewState, NoEvents, DialogActions>() {

    @Composable
    override fun Content(state: DialogViewState, actions: DialogActions) {
        Column(
            modifier = Modifier.background(Color.White)
                .padding(all = SCREEN_PADDING.dp),
        ) {
            BasicText(text = state.text)
            BasicText(text = CLOSE, modifier = Modifier.clickable { actions.close() })
        }
    }
}
