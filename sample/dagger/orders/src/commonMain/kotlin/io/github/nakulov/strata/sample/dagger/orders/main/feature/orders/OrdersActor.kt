package io.github.nakulov.strata.sample.dagger.orders.main.feature.orders

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.Strategy
import io.github.nakulov.strata.sample.dagger.order.storage.api.OrderStorage
import io.github.nakulov.strata.sample.dagger.orders.main.feature.orders.model.OrdersAction
import io.github.nakulov.strata.sample.dagger.orders.main.feature.orders.model.OrdersEffect
import io.github.nakulov.strata.sample.dagger.orders.main.feature.orders.model.OrdersState
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import javax.inject.Inject

// Хранилище — зависимость приложения: Dagger передаёт её сразу сюда, минуя ViewModel и экран.
internal class OrdersActor
@Inject constructor(
    private val storage: OrderStorage,
) : Actor<OrdersAction, OrdersState, OrdersEffect>() {

    init {
        // Данные в памяти: ошибка здесь — ошибка в коде, приложение падает.
        on<OrdersAction.Observe>(Strategy.Latest, errorFunction = { _ -> null }) { _, _ ->
            storage.observeOrders()
                .map { orders -> OrdersEffect.Loaded(orders = orders) }
        }
        on<OrdersAction.OpenPayment>(Strategy.Sequential, errorFunction = { _ -> null }) { open, _ ->
            flowOf(OrdersEffect.PaymentOpened(orderId = open.orderId))
        }
    }
}
