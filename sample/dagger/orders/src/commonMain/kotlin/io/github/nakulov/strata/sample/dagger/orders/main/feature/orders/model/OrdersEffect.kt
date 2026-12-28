package io.github.nakulov.strata.sample.dagger.orders.main.feature.orders.model

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel

internal sealed interface OrdersEffect {

    data class Loaded(
        val orders: List<OrderModel>,
    ) : OrdersEffect

    data class PaymentOpened(
        val orderId: Long,
    ) : OrdersEffect
}
