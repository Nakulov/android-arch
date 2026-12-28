package io.github.nakulov.strata.sample.dagger.orders.main.feature.orders

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.createReactions
import io.github.nakulov.strata.sample.dagger.orders.main.feature.orders.model.OrdersAction
import io.github.nakulov.strata.sample.dagger.orders.main.feature.orders.model.OrdersEffect
import io.github.nakulov.strata.sample.dagger.orders.main.feature.orders.model.OrdersState
import io.github.nakulov.strata.sample.dagger.orders.main.router.OrdersNavigation
import javax.inject.Inject

internal class OrdersFeature
@Inject constructor(
    actor: OrdersActor,
) : Feature<OrdersAction, OrdersState, OrdersEffect, OrdersNavigation>(
    initialState = OrdersState(orders = emptyList()),
    actor = actor,
    reducer = { state, effect ->
        when (effect) {
            is OrdersEffect.Loaded -> state.copy(orders = effect.orders)
            is OrdersEffect.PaymentOpened -> state
        }
    },
    preProcessor = createReactions {
        on<OrdersEffect.PaymentOpened> { effect, _ -> out(OrdersNavigation.OpenPayment(orderId = effect.orderId)) }
    },
)
