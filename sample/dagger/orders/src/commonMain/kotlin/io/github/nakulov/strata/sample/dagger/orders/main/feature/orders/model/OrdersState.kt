package io.github.nakulov.strata.sample.dagger.orders.main.feature.orders.model

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel

internal data class OrdersState(
    val orders: List<OrderModel>,
)
