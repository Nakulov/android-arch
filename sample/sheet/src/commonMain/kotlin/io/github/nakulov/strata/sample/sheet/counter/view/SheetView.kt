package io.github.nakulov.strata.sample.sheet.counter.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.nakulov.strata.sample.sheet.counter.view.model.SheetViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView

private const val SCREEN_PADDING = 16
private const val COUNT_PREFIX = "Счёт: "
private const val INCREMENT = "Плюс один"
private const val FINISH = "Готово"

// Фона нет: его даёт sheet из стратегии приложения.
internal class SheetView : StrataView<SheetViewState, NoEvents, SheetActions>() {

    @Composable
    override fun Content(state: SheetViewState, actions: SheetActions) {
        Column(modifier = Modifier.padding(all = SCREEN_PADDING.dp)) {
            BasicText(text = COUNT_PREFIX + state.count)
            BasicText(text = INCREMENT, modifier = Modifier.clickable { actions.increment() })
            BasicText(text = FINISH, modifier = Modifier.clickable { actions.finish() })
        }
    }
}
