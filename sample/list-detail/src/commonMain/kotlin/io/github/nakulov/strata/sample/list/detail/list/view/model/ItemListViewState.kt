package io.github.nakulov.strata.sample.list.detail.list.view.model

import io.github.nakulov.strata.sample.list.detail.api.model.ItemFilter
import io.github.nakulov.strata.screen.view.ViewState

internal data class ItemListViewState(
    val title: String,
    val items: List<Int>,
    val filter: ItemFilter,
) : ViewState
