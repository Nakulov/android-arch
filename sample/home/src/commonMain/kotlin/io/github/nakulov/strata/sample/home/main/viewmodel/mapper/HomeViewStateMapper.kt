package io.github.nakulov.strata.sample.home.main.viewmodel.mapper

import io.github.nakulov.strata.sample.home.main.feature.home.model.HomeState
import io.github.nakulov.strata.sample.home.main.view.model.HomeItemViewState
import io.github.nakulov.strata.sample.home.main.view.model.HomeViewState

internal class HomeViewStateMapper {

    fun map(state: HomeState): HomeViewState {
        val items = state.items
            .map { item -> HomeItemViewState(id = item.id, title = item.title) }
        return HomeViewState(items = items)
    }
}
