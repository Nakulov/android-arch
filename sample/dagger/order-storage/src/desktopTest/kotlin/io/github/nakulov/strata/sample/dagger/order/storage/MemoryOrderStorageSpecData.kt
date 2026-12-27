package io.github.nakulov.strata.sample.dagger.order.storage

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.DeliveryModel
import io.github.nakulov.strata.sample.dagger.order.storage.api.model.NewOrderModel
import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel

private const val KETTLE = "Чайник"
private const val MUG = "Кружка"

fun makeNewKettle(): NewOrderModel {
    return NewOrderModel(
        productName = KETTLE,
        quantity = 3,
        delivery = DeliveryModel.COURIER,
    )
}

fun makeNewMug(): NewOrderModel {
    return NewOrderModel(
        productName = MUG,
        quantity = 1,
        delivery = DeliveryModel.PICKUP,
    )
}

fun makeReceivedOrders(): List<List<OrderModel>> {
    return listOf(
        emptyList(),
        listOf(makeKettleOrder(id = 1)),
        listOf(makeKettleOrder(id = 1), makeKettleOrder(id = 2)),
        makeThreeOrders(),
    )
}

fun makeSecondPaid(): List<OrderModel> {
    return listOf(makeKettleOrder(id = 1), makeKettleOrder(id = 2, isPaid = true))
}

fun makeNonePaid(): List<OrderModel> {
    return listOf(makeKettleOrder(id = 1), makeKettleOrder(id = 2))
}

private fun makeThreeOrders(): List<OrderModel> {
    return listOf(
        makeKettleOrder(id = 1),
        makeKettleOrder(id = 2),
        OrderModel(
            id = 3,
            productName = MUG,
            quantity = 1,
            delivery = DeliveryModel.PICKUP,
            isPaid = false,
        ),
    )
}

private fun makeKettleOrder(id: Long, isPaid: Boolean = false): OrderModel {
    return OrderModel(
        id = id,
        productName = KETTLE,
        quantity = 3,
        delivery = DeliveryModel.COURIER,
        isPaid = isPaid,
    )
}
