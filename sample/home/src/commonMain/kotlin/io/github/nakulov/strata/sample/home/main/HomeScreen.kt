package io.github.nakulov.strata.sample.home.main

import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.home.main.feature.home.HomeFeature
import io.github.nakulov.strata.sample.home.main.feature.home.model.HomeItem
import io.github.nakulov.strata.sample.home.main.router.HomeRouter
import io.github.nakulov.strata.sample.home.main.view.HomeActions
import io.github.nakulov.strata.sample.home.main.view.HomeView
import io.github.nakulov.strata.sample.home.main.view.model.HomeViewState
import io.github.nakulov.strata.sample.home.main.viewmodel.HomeViewModel
import io.github.nakulov.strata.sample.home.main.viewmodel.mapper.HomeViewStateMapper
import io.github.nakulov.strata.screen.host.StrataScreen
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView

internal class HomeScreen(
    private val items: List<HomeItem>,
) : StrataScreen<HomeViewState, NoEvents, HomeActions, HomeRouter, HomeViewModel>(
    viewModelClass = HomeViewModel::class,
) {

    override val view: StrataView<HomeViewState, NoEvents, HomeActions> = HomeView()

    override fun createViewModel(): HomeViewModel {
        return HomeViewModel(HomeFeature(items), HomeViewStateMapper())
    }

    override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): HomeRouter {
        return HomeRouter(navigator, logger)
    }
}
