package io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.model

import io.github.nakulov.strata.sample.dagger.products.api.model.ProductModel

// product = null — товар ещё не загружен.
internal data class ProductState(
    val product: ProductModel? = null,
)
