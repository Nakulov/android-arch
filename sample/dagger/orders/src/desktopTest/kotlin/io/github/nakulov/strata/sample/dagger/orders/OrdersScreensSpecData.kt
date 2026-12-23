package io.github.nakulov.strata.sample.dagger.orders

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel

const val KETTLE_ORDER_TEXT = "Чайник × 3"
const val MUG_ORDER_TEXT = "Кружка × 1"
const val NO_ORDERS_TEXT = "Заказов пока нет"

fun makeTwoOrders(): List<OrderModel> {
    return listOf(
        OrderModel(productName = "Чайник", quantity = 3),
        OrderModel(productName = "Кружка", quantity = 1),
    )
}
