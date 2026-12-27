package io.github.nakulov.strata.dagger.graph.home

import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createScreenEntry
import io.github.nakulov.strata.dagger.fixture.SearchRoute
import io.github.nakulov.strata.dagger.graph.PlainTextView

@ScreenEntry
internal val homeEntry = createScreenEntry<SearchRoute.Home, PlainTextView, HomeViewModel>()
