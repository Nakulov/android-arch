package io.github.nakulov.strata.sample.list.detail.list.feature.list

import io.github.nakulov.strata.sample.list.detail.api.model.ItemFilter
import io.github.nakulov.strata.sample.list.detail.list.feature.list.model.ItemListState

const val LIST_TITLE = "Первый список"
const val THIRD_ITEM = 3
const val FOURTH_ITEM = 4
const val FIFTH_ITEM = 5

internal fun makeNewList(): ItemListState {
    return makeList(ItemFilter.All)
}

internal fun makeEvenList(): ItemListState {
    return makeList(ItemFilter.Even)
}

private fun makeList(filter: ItemFilter): ItemListState {
    return ItemListState(
        title = LIST_TITLE,
        items = listOf(
            1,
            2,
            THIRD_ITEM,
            FOURTH_ITEM,
            FIFTH_ITEM,
        ),
        filter = filter,
    )
}
