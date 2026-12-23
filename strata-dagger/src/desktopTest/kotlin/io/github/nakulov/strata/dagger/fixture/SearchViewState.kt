package io.github.nakulov.strata.dagger.fixture

import io.github.nakulov.strata.screen.view.ViewState

data class SearchViewState(
    val query: String,
) : ViewState
