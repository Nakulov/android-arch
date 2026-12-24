package io.github.nakulov.strata.sample.dagger.order.storage

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel

fun makeKettleOrder(): OrderModel {
    return OrderModel(productName = "Чайник", quantity = 3)
}

fun makeMugOrder(): OrderModel {
    return OrderModel(productName = "Кружка", quantity = 1)
}

fun makeThreeOrders(): List<OrderModel> {
    return listOf(
        makeKettleOrder(),
        makeKettleOrder(),
        makeMugOrder(),
    )
}
