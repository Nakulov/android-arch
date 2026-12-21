package io.github.nakulov.strata.sample.list.detail.list.view

import io.github.nakulov.strata.sample.list.detail.api.model.ItemFilter
import io.github.nakulov.strata.sample.list.detail.list.view.model.ItemListViewState

// Размер низкого окна из бага: шапка и пять элементов в него не помещаются.
const val LOW_WINDOW_WIDTH = 614
const val LOW_WINDOW_HEIGHT = 280
const val LAST_ITEM_TEXT = "Открыть элемент 5"
const val SECOND_ROW_TEXT = "Открыть элемент 2"
const val SECOND_ITEM = 2
const val THIRD_ITEM = 3
const val FOURTH_ITEM = 4
const val FIFTH_ITEM = 5

internal fun makeFiveItemsViewState(): ItemListViewState {
    return ItemListViewState(
        title = "Первый список",
        items = listOf(
            1,
            SECOND_ITEM,
            THIRD_ITEM,
            FOURTH_ITEM,
            FIFTH_ITEM,
        ),
        filter = ItemFilter.All,
    )
}
