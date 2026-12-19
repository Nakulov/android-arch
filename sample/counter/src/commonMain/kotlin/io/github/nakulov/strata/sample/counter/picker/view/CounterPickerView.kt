package io.github.nakulov.strata.sample.counter.picker.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.nakulov.strata.sample.counter.picker.view.model.CounterPickerViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView

private const val SCREEN_PADDING = 16
private const val TITLE = "Выбор"
private const val PICK_PREFIX = "Выбрать "

// Фон свой: DialogPresentation показывает содержимое без подложки.
internal class CounterPickerView : StrataView<CounterPickerViewState, NoEvents, CounterPickerActions>() {

    @Composable
    override fun Content(state: CounterPickerViewState, actions: CounterPickerActions) {
        Column(
            modifier = Modifier.background(Color.White)
                .padding(all = SCREEN_PADDING.dp),
        ) {
            BasicText(text = TITLE)
            BasicText(text = PICK_PREFIX + state.id, modifier = Modifier.clickable { actions.pick() })
        }
    }
}
