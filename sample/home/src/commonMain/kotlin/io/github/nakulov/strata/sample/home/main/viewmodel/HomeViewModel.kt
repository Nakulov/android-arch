package io.github.nakulov.strata.sample.home.main.viewmodel

import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.sample.home.main.feature.home.HomeFeature
import io.github.nakulov.strata.sample.home.main.feature.home.model.HomeAction
import io.github.nakulov.strata.sample.home.main.router.HomeRouter
import io.github.nakulov.strata.sample.home.main.view.HomeActions
import io.github.nakulov.strata.sample.home.main.view.model.HomeViewState
import io.github.nakulov.strata.sample.home.main.viewmodel.mapper.HomeViewStateMapper
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow

internal class HomeViewModel(
    private val feature: HomeFeature,
    mapper: HomeViewStateMapper,
) : StrataViewModel<HomeViewState, NoEvents, HomeActions, HomeRouter>(
    features = listOf(feature),
    eventClass = NoEvents::class,
),
    HomeActions {

    override val viewState: StateFlow<HomeViewState> = viewStateOf(feature) { state -> mapper.map(state) }

    override val actions: HomeActions
        get() = this

    override fun openItem(id: String) {
        feature.accept(HomeAction.OpenItem(id = id))
    }
}
