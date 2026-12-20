package io.github.nakulov.strata.sample.list.detail.list.feature.list.model

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Wish
import io.github.nakulov.strata.sample.list.detail.api.model.ItemFilter

internal sealed interface ItemListAction : Action {

    data class OpenItem(
        val id: Int,
    ) : ItemListAction,
        Wish

    data object OpenFilter : ItemListAction, Wish

    data class ApplyFilter(
        val filter: ItemFilter,
    ) : ItemListAction,
        Wish
}
