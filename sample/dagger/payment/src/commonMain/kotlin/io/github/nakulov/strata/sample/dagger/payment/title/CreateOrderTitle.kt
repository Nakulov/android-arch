package io.github.nakulov.strata.sample.dagger.payment.title

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel

private const val QUANTITY_SEPARATOR = " × "

// Что выбрали в списке, то и увидят перед оплатой.
internal fun createOrderTitle(order: OrderModel): String {
    return order.productName + QUANTITY_SEPARATOR + order.quantity
}
