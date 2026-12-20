package io.github.nakulov.strata.sample.list.detail.filter.feature.filter

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.Reaction
import io.github.nakulov.strata.sample.list.detail.api.model.ItemFilter
import io.github.nakulov.strata.sample.list.detail.filter.feature.filter.model.ItemFilterAction
import io.github.nakulov.strata.sample.list.detail.filter.feature.filter.model.ItemFilterState
import io.github.nakulov.strata.sample.list.detail.filter.router.ItemFilterNavigation

// Фича фильтра: выбор — News в Router. О том, что экран показан в sheet, фича не знает.
internal class ItemFilterFeature :
    Feature<ItemFilterAction, ItemFilterState, ItemFilterAction, ItemFilterNavigation>(
        initialState = ItemFilterState(filters = ItemFilter.entries),
        actor = ItemFilterActor(),
        reducer = { state, _ -> state },
        postProcessor = { _, effect ->
            when (effect) {
                is ItemFilterAction.Select -> listOf(
                    Reaction.Out(news = ItemFilterNavigation.Selected(filter = effect.filter)),
                )
            }
        },
    )
