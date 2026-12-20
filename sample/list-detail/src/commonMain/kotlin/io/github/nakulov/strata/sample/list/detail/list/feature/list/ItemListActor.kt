package io.github.nakulov.strata.sample.list.detail.list.feature.list

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.PassThroughHandler
import io.github.nakulov.strata.sample.list.detail.list.feature.list.model.ItemListAction
import io.github.nakulov.strata.sample.list.detail.list.feature.list.model.ItemListState

// Пример без загрузки: Effect — само действие.
internal class ItemListActor : Actor<ItemListAction, ItemListState, ItemListAction>() {

    init {
        handle<ItemListAction.OpenItem>(PassThroughHandler())
        handle<ItemListAction.OpenFilter>(PassThroughHandler())
        handle<ItemListAction.ApplyFilter>(PassThroughHandler())
    }
}
