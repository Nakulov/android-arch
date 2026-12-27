package io.github.nakulov.strata.sample.dagger.payment.main.feature.unpaid.model

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel

internal data class UnpaidState(
    val orders: List<OrderModel>,
)
