package io.github.nakulov.strata.sample.dagger.orders.main.feature.orders.model

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Wish

internal sealed interface OrdersAction : Action {

    data object Observe : OrdersAction, Wish

    data class OpenPayment(
        val orderId: Long,
    ) : OrdersAction,
        Wish
}
