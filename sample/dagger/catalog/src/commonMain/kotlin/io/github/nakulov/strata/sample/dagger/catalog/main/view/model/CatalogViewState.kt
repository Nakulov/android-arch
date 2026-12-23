package io.github.nakulov.strata.sample.dagger.catalog.main.view.model

import io.github.nakulov.strata.sample.dagger.products.api.model.ProductModel
import io.github.nakulov.strata.screen.view.ViewState

internal data class CatalogViewState(
    val products: List<ProductModel>,
) : ViewState
