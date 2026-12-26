package io.github.nakulov.strata.dagger.graph.overview

import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createNestedScreenEntry
import io.github.nakulov.strata.dagger.fixture.SearchParams
import io.github.nakulov.strata.dagger.fixture.SearchRoute
import io.github.nakulov.strata.dagger.graph.ResultsView
import io.github.nakulov.strata.dagger.graph.ResultsViewModel

// Экран показывает то, что взял у ViewModel контейнера.
@ScreenEntry
internal val summaryEntry =
    createNestedScreenEntry<SearchRoute.Summary, OverviewViewModel, SearchParams, ResultsView, ResultsViewModel>(
        paramsFunction = { _, overview -> SearchParams(query = overview.summary) },
    )
