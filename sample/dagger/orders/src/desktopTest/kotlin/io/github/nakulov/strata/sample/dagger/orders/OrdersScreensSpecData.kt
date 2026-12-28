package io.github.nakulov.strata.sample.dagger.orders

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.DeliveryModel
import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel

const val KETTLE_ORDER_TEXT = "Чайник × 3, курьер"
const val MUG_ORDER_TEXT = "Кружка × 1, самовывоз, оплачен"
const val NO_ORDERS_TEXT = "Заказов пока нет"
const val PAY_TEXT = "Оплатить"
const val KETTLE_ORDER_ID = 1L

fun makeTwoOrders(): List<OrderModel> {
    return listOf(
        OrderModel(
            id = KETTLE_ORDER_ID,
            productName = "Чайник",
            quantity = 3,
            delivery = DeliveryModel.COURIER,
            isPaid = false,
        ),
        OrderModel(
            id = 2,
            productName = "Кружка",
            quantity = 1,
            delivery = DeliveryModel.PICKUP,
            isPaid = true,
        ),
    )
}
