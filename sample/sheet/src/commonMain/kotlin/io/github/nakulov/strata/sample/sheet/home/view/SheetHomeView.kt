package io.github.nakulov.strata.sample.sheet.home.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.nakulov.strata.sample.sheet.home.view.model.SheetHomeViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView

private const val SCREEN_PADDING = 16
private const val OPEN_SHEET = "Открыть sheet"
private const val RESULT_PREFIX = "Результат: "
private const val NO_RESULT = "нет"

// Экран под sheet: виден, пока sheet открыт.
internal class SheetHomeView : StrataView<SheetHomeViewState, NoEvents, SheetHomeActions>() {

    @Composable
    override fun Content(state: SheetHomeViewState, actions: SheetHomeActions) {
        Column(
            modifier = Modifier.fillMaxSize()
                .background(Color.White)
                .padding(all = SCREEN_PADDING.dp),
        ) {
            BasicText(text = OPEN_SHEET, modifier = Modifier.clickable { actions.openSheet() })
            BasicText(text = RESULT_PREFIX + (state.count ?: NO_RESULT))
        }
    }
}
