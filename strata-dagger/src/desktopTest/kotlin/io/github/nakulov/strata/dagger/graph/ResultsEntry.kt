package io.github.nakulov.strata.dagger.graph

import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createScreenEntry
import io.github.nakulov.strata.dagger.fixture.SearchParams
import io.github.nakulov.strata.dagger.fixture.SearchRoute

@ScreenEntry
internal val resultsEntry = createScreenEntry<SearchRoute.Results, SearchParams, ResultsView, ResultsViewModel>(
    paramsFunction = { route -> SearchParams(query = route.query) },
)
