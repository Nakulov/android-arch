package io.github.nakulov.strata.sample.dagger.catalog

import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createScreenEntry
import io.github.nakulov.strata.sample.dagger.catalog.main.router.CatalogRoute
import io.github.nakulov.strata.sample.dagger.catalog.main.view.CatalogView
import io.github.nakulov.strata.sample.dagger.catalog.main.viewmodel.CatalogViewModel
import io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.model.ProductParams
import io.github.nakulov.strata.sample.dagger.catalog.product.router.ProductRoute
import io.github.nakulov.strata.sample.dagger.catalog.product.view.ProductView
import io.github.nakulov.strata.sample.dagger.catalog.product.viewmodel.ProductViewModel

@ScreenEntry
internal val catalogEntry = createScreenEntry<CatalogRoute, CatalogView, CatalogViewModel>()

@ScreenEntry
internal val productEntry = createScreenEntry<ProductRoute, ProductParams, ProductView, ProductViewModel>(
    paramsFunction = { route -> ProductParams(id = route.id) },
)
