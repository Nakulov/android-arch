package io.github.nakulov.strata.sample.dagger.orders.main.feature.orders

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.DeliveryModel
import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel

fun makeKettleOrders(): List<OrderModel> {
    return listOf(
        OrderModel(
            id = 1,
            productName = "Чайник",
            quantity = 3,
            delivery = DeliveryModel.PICKUP,
            isPaid = false,
        ),
    )
}
