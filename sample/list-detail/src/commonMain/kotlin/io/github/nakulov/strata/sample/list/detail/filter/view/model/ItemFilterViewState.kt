package io.github.nakulov.strata.sample.list.detail.filter.view.model

import io.github.nakulov.strata.sample.list.detail.api.model.ItemFilter
import io.github.nakulov.strata.screen.view.ViewState

internal data class ItemFilterViewState(
    val filters: List<ItemFilter>,
) : ViewState
