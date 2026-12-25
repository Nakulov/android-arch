package io.github.nakulov.strata.dagger.graph

import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createCustomScreenEntry
import io.github.nakulov.strata.dagger.fixture.SearchParams
import io.github.nakulov.strata.dagger.fixture.SearchRoute

@ScreenEntry
internal val suggestionsEntry = createCustomScreenEntry<SearchRoute.Suggestions, SearchParams, SuggestionsScreen>(
    paramsFunction = { route -> SearchParams(query = route.query) },
)
