package io.github.nakulov.strata.sample.dagger.catalog.product.view.model

import io.github.nakulov.strata.sample.dagger.products.api.model.ProductModel
import io.github.nakulov.strata.screen.view.ViewState

internal data class ProductViewState(
    val product: ProductModel? = null,
) : ViewState
