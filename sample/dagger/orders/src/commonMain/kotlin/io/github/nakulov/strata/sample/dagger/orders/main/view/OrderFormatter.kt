package io.github.nakulov.strata.sample.dagger.orders.main.view

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.DeliveryModel
import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel

private const val PART_SEPARATOR = ", "
private const val PICKUP = "самовывоз"
private const val COURIER = "курьер"
private const val PAID = "оплачен"

// Строка заказа: «Чайник × 2, самовывоз», у оплаченного — «Чайник × 2, самовывоз, оплачен».
internal class OrderFormatter(
    private val separator: String,
) {

    fun createLine(order: OrderModel): String {
        val parts = listOf(order.productName + separator + order.quantity, createDelivery(order.delivery))
        val paidParts = if (order.isPaid) parts + PAID else parts
        return paidParts.joinToString(PART_SEPARATOR)
    }

    private fun createDelivery(delivery: DeliveryModel): String {
        return when (delivery) {
            DeliveryModel.PICKUP -> PICKUP
            DeliveryModel.COURIER -> COURIER
        }
    }
}
