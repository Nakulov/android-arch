package io.github.nakulov.strata.sample.dagger.payment.main.view.model

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel
import io.github.nakulov.strata.screen.view.ViewState

internal data class UnpaidViewState(
    val sessionId: Long,
    val orders: List<OrderModel>,
) : ViewState
