package io.github.nakulov.strata.sample.list.detail.filter.viewmodel

import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.sample.list.detail.api.model.ItemFilter
import io.github.nakulov.strata.sample.list.detail.filter.feature.filter.ItemFilterFeature
import io.github.nakulov.strata.sample.list.detail.filter.feature.filter.model.ItemFilterAction
import io.github.nakulov.strata.sample.list.detail.filter.router.ItemFilterRouter
import io.github.nakulov.strata.sample.list.detail.filter.view.ItemFilterActions
import io.github.nakulov.strata.sample.list.detail.filter.view.model.ItemFilterViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow

internal class ItemFilterViewModel(
    private val feature: ItemFilterFeature,
) : StrataViewModel<ItemFilterViewState, NoEvents, ItemFilterActions, ItemFilterRouter>(
    features = listOf(feature),
    eventClass = NoEvents::class,
),
    ItemFilterActions {

    override val viewState: StateFlow<ItemFilterViewState> = viewStateOf(feature) { state ->
        ItemFilterViewState(filters = state.filters)
    }

    override val actions: ItemFilterActions
        get() = this

    override fun select(filter: ItemFilter) {
        feature.accept(ItemFilterAction.Select(filter = filter))
    }
}
