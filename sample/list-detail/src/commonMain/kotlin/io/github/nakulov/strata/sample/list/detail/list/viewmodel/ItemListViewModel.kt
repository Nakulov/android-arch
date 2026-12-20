package io.github.nakulov.strata.sample.list.detail.list.viewmodel

import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.sample.list.detail.api.model.ItemFilter
import io.github.nakulov.strata.sample.list.detail.list.feature.list.ItemListFeature
import io.github.nakulov.strata.sample.list.detail.list.feature.list.model.ItemListAction
import io.github.nakulov.strata.sample.list.detail.list.router.ItemListRouter
import io.github.nakulov.strata.sample.list.detail.list.view.ItemListActions
import io.github.nakulov.strata.sample.list.detail.list.view.model.ItemListViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow

internal class ItemListViewModel(
    private val feature: ItemListFeature,
) : StrataViewModel<ItemListViewState, NoEvents, ItemListActions, ItemListRouter>(
    features = listOf(feature),
    eventClass = NoEvents::class,
),
    ItemListActions {

    override val viewState: StateFlow<ItemListViewState> = viewStateOf(feature) { state ->
        ItemListViewState(
            title = state.title,
            items = state.items,
            filter = state.filter,
        )
    }

    override val actions: ItemListActions
        get() = this

    override fun openItem(id: Int) {
        feature.accept(ItemListAction.OpenItem(id = id))
    }

    override fun openFilter() {
        feature.accept(ItemListAction.OpenFilter)
    }

    override fun applyFilter(filter: ItemFilter) {
        feature.accept(ItemListAction.ApplyFilter(filter = filter))
    }
}
