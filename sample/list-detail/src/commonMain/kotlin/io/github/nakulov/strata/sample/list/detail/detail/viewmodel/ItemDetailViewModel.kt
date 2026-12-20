package io.github.nakulov.strata.sample.list.detail.detail.viewmodel

import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.sample.list.detail.detail.feature.detail.ItemDetailFeature
import io.github.nakulov.strata.sample.list.detail.detail.feature.detail.model.ItemDetailAction
import io.github.nakulov.strata.sample.list.detail.detail.router.ItemDetailRouter
import io.github.nakulov.strata.sample.list.detail.detail.view.ItemDetailActions
import io.github.nakulov.strata.sample.list.detail.detail.view.model.ItemDetailViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow

internal class ItemDetailViewModel(
    private val feature: ItemDetailFeature,
) : StrataViewModel<ItemDetailViewState, NoEvents, ItemDetailActions, ItemDetailRouter>(
    features = listOf(feature),
    eventClass = NoEvents::class,
),
    ItemDetailActions {

    override val viewState: StateFlow<ItemDetailViewState> = viewStateOf(feature) { state ->
        ItemDetailViewState(id = state.id, count = state.count)
    }

    override val actions: ItemDetailActions
        get() = this

    override fun increment() {
        feature.accept(ItemDetailAction.Increment)
    }

    override fun openSettings() {
        feature.accept(ItemDetailAction.OpenSettings)
    }
}
