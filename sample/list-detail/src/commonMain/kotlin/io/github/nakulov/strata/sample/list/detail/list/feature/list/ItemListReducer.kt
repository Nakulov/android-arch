package io.github.nakulov.strata.sample.list.detail.list.feature.list

import io.github.nakulov.strata.core.Reducer
import io.github.nakulov.strata.sample.list.detail.list.feature.list.model.ItemListAction
import io.github.nakulov.strata.sample.list.detail.list.feature.list.model.ItemListState

internal object ItemListReducer : Reducer<ItemListState, ItemListAction> {

    override fun reduce(state: ItemListState, effect: ItemListAction): ItemListState {
        return when (effect) {
            is ItemListAction.ApplyFilter -> state.copy(filter = effect.filter)
            is ItemListAction.OpenItem -> state
            is ItemListAction.OpenFilter -> state
        }
    }
}
