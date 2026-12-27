package io.github.nakulov.strata.sample.dagger.payment.main.feature.unpaid.model

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel

internal sealed interface UnpaidEffect {

    data class Loaded(
        val orders: List<OrderModel>,
    ) : UnpaidEffect

    data class OrderOpened(
        val orderId: Long,
    ) : UnpaidEffect
}
