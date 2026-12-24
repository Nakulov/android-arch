package io.github.nakulov.strata.sample.list.detail.detail.feature.detail

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.createReactions
import io.github.nakulov.strata.sample.list.detail.detail.feature.detail.model.ItemDetailAction
import io.github.nakulov.strata.sample.list.detail.detail.feature.detail.model.ItemDetailState
import io.github.nakulov.strata.sample.list.detail.detail.feature.detail.saving.ItemDetailSaver
import io.github.nakulov.strata.sample.list.detail.detail.router.ItemDetailNavigation

// Фича элемента: счёт сохраняется, открытие настроек — News в Router.
internal class ItemDetailFeature(
    id: Int,
) : Feature<ItemDetailAction, ItemDetailState, ItemDetailAction, ItemDetailNavigation>(
    initialState = ItemDetailState(id = id, count = 0),
    actor = ItemDetailActor(),
    reducer = ItemDetailReducer,
    postProcessor = createReactions {
        on<ItemDetailAction.OpenSettings> { _, _ -> out(ItemDetailNavigation.OpenSettings) }
    },
    saver = ItemDetailSaver(),
)
