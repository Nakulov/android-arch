package io.github.nakulov.strata.sample.dagger.order.storage

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.DeliveryModel
import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel

fun makeKettleOrder(): OrderModel {
    return OrderModel(
        productName = "Чайник",
        quantity = 3,
        delivery = DeliveryModel.COURIER,
    )
}

fun makeMugOrder(): OrderModel {
    return OrderModel(
        productName = "Кружка",
        quantity = 1,
        delivery = DeliveryModel.PICKUP,
    )
}

fun makeReceivedOrders(): List<List<OrderModel>> {
    return listOf(
        emptyList(),
        listOf(makeKettleOrder()),
        listOf(makeKettleOrder(), makeKettleOrder()),
        makeThreeOrders(),
    )
}

private fun makeThreeOrders(): List<OrderModel> {
    return listOf(
        makeKettleOrder(),
        makeKettleOrder(),
        makeMugOrder(),
    )
}
