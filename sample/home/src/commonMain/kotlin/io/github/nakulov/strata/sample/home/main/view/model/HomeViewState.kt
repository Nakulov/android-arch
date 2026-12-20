package io.github.nakulov.strata.sample.home.main.view.model

import io.github.nakulov.strata.screen.view.ViewState

internal data class HomeViewState(
    val items: List<HomeItemViewState>,
) : ViewState
