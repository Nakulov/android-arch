package io.github.nakulov.strata.sample.list.detail.list.feature.list

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.createReactions
import io.github.nakulov.strata.sample.list.detail.api.model.ItemFilter
import io.github.nakulov.strata.sample.list.detail.list.feature.list.model.ItemListAction
import io.github.nakulov.strata.sample.list.detail.list.feature.list.model.ItemListState
import io.github.nakulov.strata.sample.list.detail.list.feature.list.saving.ItemListSaver
import io.github.nakulov.strata.sample.list.detail.list.router.ItemListNavigation

private const val ITEM_COUNT = 5

// Фича списка: выбранный фильтр сохраняется, переходы — News в Router. Фильтр меняет только надпись: элементы пример
// не отбирает.
internal class ItemListFeature(
    title: String,
) : Feature<ItemListAction, ItemListState, ItemListAction, ItemListNavigation>(
    initialState = ItemListState(
        title = title,
        items = List(ITEM_COUNT) { index -> index + 1 },
        filter = ItemFilter.All,
    ),
    actor = ItemListActor(),
    reducer = ItemListReducer,
    postProcessor = createReactions {
        on<ItemListAction.OpenItem> { openItem, _ -> out(ItemListNavigation.OpenItem(id = openItem.id)) }
        on<ItemListAction.OpenFilter> { _, _ -> out(ItemListNavigation.OpenFilter) }
    },
    saver = ItemListSaver(),
)
