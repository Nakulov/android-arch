package io.github.nakulov.strata.sample.dagger.catalog.main.feature.catalog.model

import io.github.nakulov.strata.sample.dagger.products.api.model.ProductModel

internal sealed interface CatalogEffect {

    data class Loaded(
        val products: List<ProductModel>,
    ) : CatalogEffect

    data class ProductOpened(
        val id: Long,
    ) : CatalogEffect

    data object OrdersOpened : CatalogEffect
}
