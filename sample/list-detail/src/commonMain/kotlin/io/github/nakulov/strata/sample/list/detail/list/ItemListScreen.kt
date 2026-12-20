package io.github.nakulov.strata.sample.list.detail.list

import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.list.detail.list.feature.list.ItemListFeature
import io.github.nakulov.strata.sample.list.detail.list.router.ItemListRoute
import io.github.nakulov.strata.sample.list.detail.list.router.ItemListRouter
import io.github.nakulov.strata.sample.list.detail.list.view.ItemListActions
import io.github.nakulov.strata.sample.list.detail.list.view.ItemListView
import io.github.nakulov.strata.sample.list.detail.list.view.model.ItemListViewState
import io.github.nakulov.strata.sample.list.detail.list.viewmodel.ItemListViewModel
import io.github.nakulov.strata.screen.host.StrataScreen
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView

internal class ItemListScreen(
    private val route: ItemListRoute,
) : StrataScreen<ItemListViewState, NoEvents, ItemListActions, ItemListRouter, ItemListViewModel>(
    viewModelClass = ItemListViewModel::class,
) {

    override val view: StrataView<ItemListViewState, NoEvents, ItemListActions> = ItemListView()

    override fun createViewModel(): ItemListViewModel {
        return ItemListViewModel(ItemListFeature(route.title))
    }

    override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): ItemListRouter {
        return ItemListRouter(navigator, logger)
    }
}
