package io.github.nakulov.strata.sample.dagger.orders.main.feature.orders

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.sample.dagger.orders.main.feature.orders.model.OrdersAction
import io.github.nakulov.strata.sample.dagger.orders.main.feature.orders.model.OrdersEffect
import io.github.nakulov.strata.sample.dagger.orders.main.feature.orders.model.OrdersState
import io.github.nakulov.strata.screen.news.NoNavigation
import javax.inject.Inject

internal class OrdersFeature
@Inject constructor(
    actor: OrdersActor,
) : Feature<OrdersAction, OrdersState, OrdersEffect, NoNavigation>(
    initialState = OrdersState(orders = emptyList()),
    actor = actor,
    reducer = { state, effect ->
        when (effect) {
            is OrdersEffect.Loaded -> state.copy(orders = effect.orders)
        }
    },
)
