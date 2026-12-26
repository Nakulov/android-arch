package io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.model

import io.github.nakulov.strata.sample.dagger.products.api.model.ProductModel

internal sealed interface ProductEffect {

    data class Loaded(
        val product: ProductModel,
    ) : ProductEffect

    data object Increased : ProductEffect

    data object Decreased : ProductEffect

    data class CheckoutRequested(
        val productId: Long,
        val quantity: Int,
    ) : ProductEffect

    data object Ordered : ProductEffect

    data object Closed : ProductEffect
}
