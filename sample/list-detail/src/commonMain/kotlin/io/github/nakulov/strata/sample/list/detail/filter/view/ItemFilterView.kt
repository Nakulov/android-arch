package io.github.nakulov.strata.sample.list.detail.filter.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.nakulov.strata.sample.list.detail.filter.view.model.ItemFilterViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView

private const val SCREEN_PADDING = 16
private const val TITLE = "Фильтр списка"

internal class ItemFilterView : StrataView<ItemFilterViewState, NoEvents, ItemFilterActions>() {

    @Composable
    override fun Content(state: ItemFilterViewState, actions: ItemFilterActions) {
        Column(
            modifier = Modifier.fillMaxWidth()
                .background(Color.White)
                .padding(all = SCREEN_PADDING.dp),
        ) {
            BasicText(text = TITLE)
            state.filters
                .forEach { filter ->
                    BasicText(
                        text = getFilterTitle(filter),
                        modifier = Modifier.clickable { actions.select(filter) },
                    )
                }
        }
    }
}
