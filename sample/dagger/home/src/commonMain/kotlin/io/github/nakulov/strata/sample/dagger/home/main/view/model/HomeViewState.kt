package io.github.nakulov.strata.sample.dagger.home.main.view.model

import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.screen.view.ViewState

// Только подписи: стеки и открытый из них View берёт из ContainerScope.
internal data class HomeViewState(
    val titles: Map<Route, String>,
) : ViewState
