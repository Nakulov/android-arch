package io.github.nakulov.strata.sample.dagger.payment.confirm.feature.confirm

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.DeliveryModel
import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel

const val KETTLE_ORDER_ID = 2L

fun makeKettleOrder(): OrderModel {
    return OrderModel(
        id = KETTLE_ORDER_ID,
        productName = "Чайник",
        quantity = 3,
        delivery = DeliveryModel.COURIER,
        isPaid = false,
    )
}

fun makePaidMugOrder(): OrderModel {
    return OrderModel(
        id = 1,
        productName = "Кружка",
        quantity = 1,
        delivery = DeliveryModel.PICKUP,
        isPaid = true,
    )
}
