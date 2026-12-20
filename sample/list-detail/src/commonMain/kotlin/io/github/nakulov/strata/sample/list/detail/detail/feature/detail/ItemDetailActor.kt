package io.github.nakulov.strata.sample.list.detail.detail.feature.detail

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.PassThroughHandler
import io.github.nakulov.strata.sample.list.detail.detail.feature.detail.model.ItemDetailAction
import io.github.nakulov.strata.sample.list.detail.detail.feature.detail.model.ItemDetailState

// Пример без загрузки: Effect — само действие.
internal class ItemDetailActor : Actor<ItemDetailAction, ItemDetailState, ItemDetailAction>() {

    init {
        handle<ItemDetailAction.Increment>(PassThroughHandler())
        handle<ItemDetailAction.OpenSettings>(PassThroughHandler())
    }
}
