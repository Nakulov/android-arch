package io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.model

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.DeliveryModel
import io.github.nakulov.strata.sample.dagger.products.api.model.ProductModel

// product = null — товар ещё не загружен. isOrdered — заказ уже сохранён: второе нажатие не сохранит его ещё раз.
internal data class CheckoutState(
    val quantity: Int,
    val delivery: DeliveryModel = DeliveryModel.PICKUP,
    val isOrdered: Boolean = false,
    val product: ProductModel? = null,
)
