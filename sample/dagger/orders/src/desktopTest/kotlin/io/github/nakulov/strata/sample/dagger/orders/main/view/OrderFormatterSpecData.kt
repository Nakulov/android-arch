package io.github.nakulov.strata.sample.dagger.orders.main.view

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.DeliveryModel
import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel

fun makeKettleOrder(delivery: DeliveryModel): OrderModel {
    return OrderModel(
        productName = "Чайник",
        quantity = 2,
        delivery = delivery,
    )
}
