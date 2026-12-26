package io.github.nakulov.strata.dagger.graph.overview

import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createContainerEntry
import io.github.nakulov.strata.dagger.fixture.SearchRoute

@ScreenEntry
internal val overviewEntry =
    createContainerEntry<SearchRoute.Overview, OverviewStacks, OverviewView, OverviewViewModel>()
