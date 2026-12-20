package io.github.nakulov.strata.sample.list.detail.filter.feature.filter

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.PassThroughHandler
import io.github.nakulov.strata.sample.list.detail.filter.feature.filter.model.ItemFilterAction
import io.github.nakulov.strata.sample.list.detail.filter.feature.filter.model.ItemFilterState

// Пример без загрузки: Effect — само действие.
internal class ItemFilterActor : Actor<ItemFilterAction, ItemFilterState, ItemFilterAction>() {

    init {
        handle<ItemFilterAction.Select>(PassThroughHandler())
    }
}
