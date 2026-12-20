package io.github.nakulov.strata.sample.list.detail.detail.feature.detail

import io.github.nakulov.strata.core.Reducer
import io.github.nakulov.strata.sample.list.detail.detail.feature.detail.model.ItemDetailAction
import io.github.nakulov.strata.sample.list.detail.detail.feature.detail.model.ItemDetailState

internal object ItemDetailReducer : Reducer<ItemDetailState, ItemDetailAction> {

    override fun reduce(state: ItemDetailState, effect: ItemDetailAction): ItemDetailState {
        return when (effect) {
            is ItemDetailAction.Increment -> state.copy(count = state.count + 1)
            is ItemDetailAction.OpenSettings -> state
        }
    }
}
