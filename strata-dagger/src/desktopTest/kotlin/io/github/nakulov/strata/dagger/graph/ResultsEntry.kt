package io.github.nakulov.strata.dagger.graph

import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.screenEntry
import io.github.nakulov.strata.dagger.fixture.SearchParams
import io.github.nakulov.strata.dagger.fixture.SearchRoute

@ScreenEntry
internal val resultsEntry = screenEntry<SearchRoute.Results, SearchParams, ResultsView, ResultsViewModel>(
    params = { route -> SearchParams(query = route.query) },
)
