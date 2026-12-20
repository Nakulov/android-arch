package io.github.nakulov.strata.sample.list.detail.detail.view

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
import io.github.nakulov.strata.sample.list.detail.detail.view.model.ItemDetailViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView

private const val SCREEN_PADDING = 16
private const val TITLE = "Элемент "
private const val COUNT_PREFIX = "Счёт: "
private const val INCREMENT = "Плюс один"
private const val OPEN_SETTINGS = "Настройки элемента"

internal class ItemDetailView : StrataView<ItemDetailViewState, NoEvents, ItemDetailActions>() {

    @Composable
    override fun Content(state: ItemDetailViewState, actions: ItemDetailActions) {
        Column(
            modifier = Modifier.fillMaxSize()
                .background(Color.White)
                .padding(all = SCREEN_PADDING.dp),
        ) {
            BasicText(text = TITLE + state.id)
            BasicText(text = COUNT_PREFIX + state.count)
            BasicText(text = INCREMENT, modifier = Modifier.clickable { actions.increment() })
            BasicText(text = OPEN_SETTINGS, modifier = Modifier.clickable { actions.openSettings() })
        }
    }
}
