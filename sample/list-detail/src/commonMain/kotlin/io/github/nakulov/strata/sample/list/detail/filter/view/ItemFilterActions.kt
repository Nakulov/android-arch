package io.github.nakulov.strata.sample.list.detail.filter.view

import io.github.nakulov.strata.sample.list.detail.api.model.ItemFilter
import io.github.nakulov.strata.screen.view.ViewActions

internal interface ItemFilterActions : ViewActions {

    fun select(filter: ItemFilter)
}
