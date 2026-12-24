package io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.model

import io.github.nakulov.strata.sample.dagger.products.api.model.ProductModel

private const val MIN_QUANTITY = 1

// product = null — товар ещё не загружен.
internal data class ProductState(
    val quantity: Int = MIN_QUANTITY,
    val product: ProductModel? = null,
) {

    val canDecrease: Boolean
        get() = quantity > MIN_QUANTITY
}
