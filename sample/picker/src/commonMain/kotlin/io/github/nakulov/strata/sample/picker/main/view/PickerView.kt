package io.github.nakulov.strata.sample.picker.main.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.nakulov.strata.sample.picker.main.view.model.PickerViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView

private const val SCREEN_PADDING = 16
private const val TITLE_PREFIX = "Выбор цвета · сейчас: "
private const val NOTHING_SELECTED = "нет"
private const val PICK_PREFIX = "Выбрать: "
private const val CLEAR = "Сбросить"

// Фон свой: DialogPresentation показывает содержимое без подложки.
internal class PickerView : StrataView<PickerViewState, NoEvents, PickerActions>() {

    @Composable
    override fun Content(state: PickerViewState, actions: PickerActions) {
        Column(
            modifier = Modifier.background(Color.White)
                .padding(all = SCREEN_PADDING.dp),
        ) {
            BasicText(text = TITLE_PREFIX + (state.selected ?: NOTHING_SELECTED))
            state.colors.forEach { color ->
                BasicText(text = PICK_PREFIX + color, modifier = Modifier.clickable { actions.pick(color) })
            }
            BasicText(text = CLEAR, modifier = Modifier.clickable { actions.clear() })
        }
    }
}
