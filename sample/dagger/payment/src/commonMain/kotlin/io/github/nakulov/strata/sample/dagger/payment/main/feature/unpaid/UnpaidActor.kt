package io.github.nakulov.strata.sample.dagger.payment.main.feature.unpaid

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.Strategy
import io.github.nakulov.strata.sample.dagger.order.storage.api.OrderStorage
import io.github.nakulov.strata.sample.dagger.payment.main.feature.unpaid.model.UnpaidAction
import io.github.nakulov.strata.sample.dagger.payment.main.feature.unpaid.model.UnpaidEffect
import io.github.nakulov.strata.sample.dagger.payment.main.feature.unpaid.model.UnpaidState
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import javax.inject.Inject

internal class UnpaidActor
@Inject constructor(
    private val storage: OrderStorage,
) : Actor<UnpaidAction, UnpaidState, UnpaidEffect>() {

    init {
        // Данные в памяти: ошибка здесь — ошибка в коде, приложение падает.
        on<UnpaidAction.Observe>(Strategy.Latest, errorFunction = { _ -> null }) { _, _ ->
            storage.observeOrders()
                .map { orders -> UnpaidEffect.Loaded(orders = orders.filterNot { order -> order.isPaid }) }
        }
        on<UnpaidAction.OpenOrder>(Strategy.Sequential, errorFunction = { _ -> null }) { open, _ ->
            flowOf(UnpaidEffect.OrderOpened(orderId = open.orderId))
        }
    }
}
