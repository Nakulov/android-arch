package io.github.nakulov.strata.sample.dagger.catalog

import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.screenEntry
import io.github.nakulov.strata.sample.dagger.catalog.main.router.CatalogRoute
import io.github.nakulov.strata.sample.dagger.catalog.main.view.CatalogView
import io.github.nakulov.strata.sample.dagger.catalog.main.viewmodel.CatalogViewModel

@ScreenEntry
internal val catalogEntry = screenEntry<CatalogRoute, CatalogView, CatalogViewModel>()
