package io.github.nakulov.strata.sample.list.detail.filter

import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.list.detail.filter.feature.filter.ItemFilterFeature
import io.github.nakulov.strata.sample.list.detail.filter.router.ItemFilterRouter
import io.github.nakulov.strata.sample.list.detail.filter.view.ItemFilterActions
import io.github.nakulov.strata.sample.list.detail.filter.view.ItemFilterView
import io.github.nakulov.strata.sample.list.detail.filter.view.model.ItemFilterViewState
import io.github.nakulov.strata.sample.list.detail.filter.viewmodel.ItemFilterViewModel
import io.github.nakulov.strata.screen.host.StrataScreen
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView

internal class ItemFilterScreen :
    StrataScreen<ItemFilterViewState, NoEvents, ItemFilterActions, ItemFilterRouter, ItemFilterViewModel>(
        viewModelClass = ItemFilterViewModel::class,
    ) {

    override val view: StrataView<ItemFilterViewState, NoEvents, ItemFilterActions> = ItemFilterView()

    override fun createViewModel(): ItemFilterViewModel {
        return ItemFilterViewModel(ItemFilterFeature())
    }

    override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): ItemFilterRouter {
        return ItemFilterRouter(navigator, logger)
    }
}
