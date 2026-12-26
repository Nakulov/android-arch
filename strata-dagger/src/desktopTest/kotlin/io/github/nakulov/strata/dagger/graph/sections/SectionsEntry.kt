package io.github.nakulov.strata.dagger.graph.sections

import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createCustomContainerEntry
import io.github.nakulov.strata.dagger.fixture.SearchRoute

@ScreenEntry
internal val sectionsEntry = createCustomContainerEntry<SearchRoute.Sections, SectionsStacks, SectionsScreen>()
