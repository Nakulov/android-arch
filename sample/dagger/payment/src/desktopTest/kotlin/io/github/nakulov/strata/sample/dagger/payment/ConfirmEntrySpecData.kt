package io.github.nakulov.strata.sample.dagger.payment

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.DeliveryModel
import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel

const val SESSION_TEXT = "Сеанс 7"
const val KETTLE_TEXT = "Чайник × 3"
const val MUG_TEXT = "Кружка × 1"
const val PAY_TEXT = "Оплатить"
const val PAID_TEXT = "Оплачено"
const val BACK_TEXT = "Назад"
const val KETTLE_ORDER_ID = 2L
const val MUG_ORDER_ID = 1L

fun makeKettleOrder(isPaid: Boolean = false): OrderModel {
    return OrderModel(
        id = KETTLE_ORDER_ID,
        productName = "Чайник",
        quantity = 3,
        delivery = DeliveryModel.COURIER,
        isPaid = isPaid,
    )
}

fun makePaidMugOrder(): OrderModel {
    return OrderModel(
        id = MUG_ORDER_ID,
        productName = "Кружка",
        quantity = 1,
        delivery = DeliveryModel.PICKUP,
        isPaid = true,
    )
}
