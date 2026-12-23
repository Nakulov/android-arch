package io.github.nakulov.strata.sample.dagger.catalog.main.feature.catalog.model

import io.github.nakulov.strata.sample.dagger.products.api.model.ProductModel

internal data class CatalogState(
    val products: List<ProductModel>,
)
