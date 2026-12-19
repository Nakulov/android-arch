package io.github.nakulov.strata.sample.palette.main.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.nakulov.strata.sample.palette.main.view.model.PaletteViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView

private const val SCREEN_PADDING = 16
private const val COLOR_PREFIX = "Выбран цвет: "
private const val NOTHING_SELECTED = "нет"
private const val OPEN_PICKER = "Выбрать цвет"

// Палитра: выбранный цвет и открытие выбора — экрана другого модуля.
internal class PaletteView : StrataView<PaletteViewState, NoEvents, PaletteActions>() {

    @Composable
    override fun Content(state: PaletteViewState, actions: PaletteActions) {
        Column(
            modifier = Modifier.background(Color.White)
                .padding(all = SCREEN_PADDING.dp),
        ) {
            BasicText(text = COLOR_PREFIX + (state.color ?: NOTHING_SELECTED))
            BasicText(text = OPEN_PICKER, modifier = Modifier.clickable { actions.openPicker() })
        }
    }
}
