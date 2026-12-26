package io.github.nakulov.strata.sample.dagger.orders.main.view

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.DeliveryModel
import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel

private const val DELIVERY_SEPARATOR = ", "
private const val PICKUP = "самовывоз"
private const val COURIER = "курьер"

// Строка заказа: «Чайник × 2, самовывоз».
internal class OrderFormatter(
    private val separator: String,
) {

    fun createLine(order: OrderModel): String {
        val delivery = createDelivery(order.delivery)
        return order.productName + separator + order.quantity + DELIVERY_SEPARATOR + delivery
    }

    private fun createDelivery(delivery: DeliveryModel): String {
        return when (delivery) {
            DeliveryModel.PICKUP -> PICKUP
            DeliveryModel.COURIER -> COURIER
        }
    }
}
