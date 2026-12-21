package io.github.nakulov.strata.sample.list.detail.list.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.nakulov.strata.navigation.host.LocalRoutesAbove
import io.github.nakulov.strata.sample.list.detail.detail.router.ItemDetailRoute
import io.github.nakulov.strata.sample.list.detail.filter.view.getFilterTitle
import io.github.nakulov.strata.sample.list.detail.list.view.model.ItemListViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView

private const val FILTER_PREFIX = "Фильтр: "
private const val OPEN_FILTER = "Выбрать фильтр"

// Подсветка — из дерева: верна после «назад» и когда над элементом открыты настройки.
internal class ItemListView : StrataView<ItemListViewState, NoEvents, ItemListActions>() {

    companion object {

        internal const val ITEM_PADDING = 16
    }

    @Composable
    override fun Content(state: ItemListViewState, actions: ItemListActions) {
        val openItem = LocalRoutesAbove.current
            .filterIsInstance<ItemDetailRoute>()
            .firstOrNull()
        Column(
            modifier = Modifier.fillMaxSize()
                .background(Color.White)
                .verticalScroll(rememberScrollState()),
        ) {
            BasicText(text = state.title, modifier = Modifier.padding(all = ITEM_PADDING.dp))
            BasicText(
                text = FILTER_PREFIX + getFilterTitle(state.filter),
                modifier = Modifier.padding(all = ITEM_PADDING.dp),
            )
            BasicText(
                text = OPEN_FILTER,
                modifier = Modifier.clickable { actions.openFilter() }
                    .padding(all = ITEM_PADDING.dp),
            )
            ItemRows(
                items = state.items,
                openItemId = openItem?.id,
                itemConsumer = { id -> actions.openItem(id) },
            )
        }
    }
}
