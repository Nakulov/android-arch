package io.github.nakulov.strata.dagger.graph.overview

import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createNestedScreenEntry
import io.github.nakulov.strata.dagger.fixture.SearchParams
import io.github.nakulov.strata.dagger.fixture.SearchRoute
import io.github.nakulov.strata.dagger.graph.QUERY
import io.github.nakulov.strata.dagger.graph.ResultsView
import io.github.nakulov.strata.dagger.graph.ResultsViewModel

// ResultsViewModel — ViewModel обычного экрана: ни в одном контейнере её нет.
@ScreenEntry
internal val lostEntry =
    createNestedScreenEntry<SearchRoute.Lost, ResultsViewModel, SearchParams, ResultsView, ResultsViewModel>(
        paramsFunction = { _, _ -> SearchParams(query = QUERY) },
    )
