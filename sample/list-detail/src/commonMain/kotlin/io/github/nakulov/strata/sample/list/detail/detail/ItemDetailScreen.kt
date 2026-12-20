package io.github.nakulov.strata.sample.list.detail.detail

import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.list.detail.detail.feature.detail.ItemDetailFeature
import io.github.nakulov.strata.sample.list.detail.detail.router.ItemDetailRoute
import io.github.nakulov.strata.sample.list.detail.detail.router.ItemDetailRouter
import io.github.nakulov.strata.sample.list.detail.detail.view.ItemDetailActions
import io.github.nakulov.strata.sample.list.detail.detail.view.ItemDetailView
import io.github.nakulov.strata.sample.list.detail.detail.view.model.ItemDetailViewState
import io.github.nakulov.strata.sample.list.detail.detail.viewmodel.ItemDetailViewModel
import io.github.nakulov.strata.screen.host.StrataScreen
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView

internal class ItemDetailScreen(
    private val route: ItemDetailRoute,
) : StrataScreen<ItemDetailViewState, NoEvents, ItemDetailActions, ItemDetailRouter, ItemDetailViewModel>(
    viewModelClass = ItemDetailViewModel::class,
) {

    override val view: StrataView<ItemDetailViewState, NoEvents, ItemDetailActions> = ItemDetailView()

    override fun createViewModel(): ItemDetailViewModel {
        return ItemDetailViewModel(ItemDetailFeature(route.id))
    }

    override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): ItemDetailRouter {
        return ItemDetailRouter(navigator, logger)
    }
}
