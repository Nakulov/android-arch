package io.github.nakulov.strata.sample.dagger.orders.main.view.model

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel
import io.github.nakulov.strata.screen.view.ViewState

internal data class OrdersViewState(
    val orders: List<OrderModel>,
) : ViewState
