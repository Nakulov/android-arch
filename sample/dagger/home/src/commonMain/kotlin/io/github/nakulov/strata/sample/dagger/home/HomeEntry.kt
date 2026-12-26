package io.github.nakulov.strata.sample.dagger.home

import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createContainerEntry
import io.github.nakulov.strata.sample.dagger.home.main.router.HomeRoute
import io.github.nakulov.strata.sample.dagger.home.main.router.HomeStacks
import io.github.nakulov.strata.sample.dagger.home.main.view.HomeView
import io.github.nakulov.strata.sample.dagger.home.main.viewmodel.HomeViewModel

@ScreenEntry
internal val homeEntry = createContainerEntry<HomeRoute, HomeStacks, HomeView, HomeViewModel>()
