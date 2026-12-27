package io.github.nakulov.strata.dagger.graph.suggestions

import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createScreenEntry
import io.github.nakulov.strata.dagger.fixture.SearchRoute
import io.github.nakulov.strata.dagger.graph.PlainTextView
import io.github.nakulov.strata.dagger.graph.SuggestionsStack

@ScreenEntry(stack = SuggestionsStack::class)
internal val suggestionsEntry =
    createScreenEntry<SearchRoute.Suggestions, PlainTextView, SuggestionsViewModel>()
