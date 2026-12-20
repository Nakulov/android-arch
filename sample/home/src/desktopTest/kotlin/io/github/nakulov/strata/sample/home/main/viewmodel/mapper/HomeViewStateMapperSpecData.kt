package io.github.nakulov.strata.sample.home.main.viewmodel.mapper

import io.github.nakulov.strata.sample.home.HomeTestRoute
import io.github.nakulov.strata.sample.home.main.feature.home.model.HomeItem
import io.github.nakulov.strata.sample.home.main.feature.home.model.HomeState
import io.github.nakulov.strata.sample.home.main.view.model.HomeItemViewState
import io.github.nakulov.strata.sample.home.main.view.model.HomeViewState

private const val FIRST_ID = "first"
private const val FIRST_TITLE = "Первый"
private const val SECOND_ID = "second"
private const val SECOND_TITLE = "Второй"

internal fun makeTwoItemsState(): HomeState {
    return HomeState(
        items = listOf(
            HomeItem(
                id = FIRST_ID,
                title = FIRST_TITLE,
                route = HomeTestRoute(number = 1),
            ),
            HomeItem(
                id = SECOND_ID,
                title = SECOND_TITLE,
                route = HomeTestRoute(number = 2),
            ),
        ),
    )
}

internal fun makeEmptyState(): HomeState {
    return HomeState(items = emptyList())
}

internal fun makeEmptyViewState(): HomeViewState {
    return HomeViewState(items = emptyList())
}

internal fun makeTwoItemsViewState(): HomeViewState {
    return HomeViewState(
        items = listOf(
            HomeItemViewState(id = FIRST_ID, title = FIRST_TITLE),
            HomeItemViewState(id = SECOND_ID, title = SECOND_TITLE),
        ),
    )
}
