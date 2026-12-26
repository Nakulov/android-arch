package io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.model

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.DeliveryModel
import io.github.nakulov.strata.sample.dagger.products.api.model.ProductModel

internal sealed interface CheckoutEffect {

    data class Loaded(
        val product: ProductModel,
    ) : CheckoutEffect

    data class DeliverySelected(
        val delivery: DeliveryModel,
    ) : CheckoutEffect

    data object ReviewOpened : CheckoutEffect

    data object DeliveryReturned : CheckoutEffect

    data object OrderRequested : CheckoutEffect

    data object Ordered : CheckoutEffect

    data object Closed : CheckoutEffect
}
