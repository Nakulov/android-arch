package io.github.nakulov.strata.sample.list.detail.detail.feature.detail

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.Reaction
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
    postProcessor = { _, effect ->
        when (effect) {
            is ItemDetailAction.Increment -> emptyList()
            is ItemDetailAction.OpenSettings -> listOf(Reaction.Out(news = ItemDetailNavigation.OpenSettings))
        }
    },
    saver = ItemDetailSaver(),
)
