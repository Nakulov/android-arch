package io.github.nakulov.strata.sample.dagger.orders.main.view

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel

// Строка заказа: «Чайник × 2».
internal class OrderFormatter(
    private val separator: String,
) {

    fun createLine(order: OrderModel): String {
        return order.productName + separator + order.quantity
    }
}
