package io.github.nakulov.strata.sample.dagger.home.main.viewmodel

import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.sample.dagger.home.main.feature.home.HomeFeature
import io.github.nakulov.strata.sample.dagger.home.main.feature.home.model.HomeAction
import io.github.nakulov.strata.sample.dagger.home.main.router.HomeRouter
import io.github.nakulov.strata.sample.dagger.home.main.view.HomeActions
import io.github.nakulov.strata.sample.dagger.home.main.view.model.HomeViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

internal class HomeViewModel
@Inject constructor(
    private val feature: HomeFeature,
) : StrataViewModel<HomeViewState, NoEvents, HomeActions, HomeRouter>(
    features = listOf(feature),
    eventClass = NoEvents::class,
),
    HomeActions {

    override val viewState: StateFlow<HomeViewState> = viewStateOf(feature) { state ->
        HomeViewState(
            titles = state.sections
                .associate { section -> section.route to section.title },
        )
    }

    override val actions: HomeActions
        get() = this

    override fun selectSection(route: Route) {
        feature.accept(HomeAction.Select(route = route))
    }
}
