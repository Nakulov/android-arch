package io.github.nakulov.strata.sample.dagger.payment.confirm.feature.confirm

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.Strategy
import io.github.nakulov.strata.sample.dagger.order.storage.api.OrderStorage
import io.github.nakulov.strata.sample.dagger.payment.confirm.feature.confirm.model.ConfirmAction
import io.github.nakulov.strata.sample.dagger.payment.confirm.feature.confirm.model.ConfirmEffect
import io.github.nakulov.strata.sample.dagger.payment.confirm.feature.confirm.model.ConfirmParams
import io.github.nakulov.strata.sample.dagger.payment.confirm.feature.confirm.model.ConfirmState
import io.github.nakulov.strata.sample.dagger.payment.session.PaymentSession
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import javax.inject.Inject

internal class ConfirmActor
@Inject constructor(
    private val params: ConfirmParams,
    private val storage: OrderStorage,
    private val session: PaymentSession,
) : Actor<ConfirmAction, ConfirmState, ConfirmEffect>() {

    init {
        // Данные в памяти, а сервис ненастоящий: ошибка здесь — ошибка в коде, приложение падает.
        // Подписка, а не разовая загрузка: заказ могли оплатить в другой кассе.
        on<ConfirmAction.Observe>(Strategy.Latest, errorFunction = { _ -> null }) { _, _ ->
            storage.observeOrders()
                .map { orders -> ConfirmEffect.Loaded(order = orders.find { order -> order.id == params.orderId }) }
        }
        // Состояние здесь — на момент приёма действия, второе нажатие по нему не отличить: повтор отсекает фича.
        on<ConfirmAction.Pay>(Strategy.Sequential, errorFunction = { _ -> null }) { _, _ ->
            flowOf(ConfirmEffect.PaymentRequested)
        }
        on<ConfirmAction.SendPayment>(Strategy.Sequential, errorFunction = { _ -> null }) { _, _ ->
            session.pay(params.orderId)
            storage.markPaid(params.orderId)
            flowOf(ConfirmEffect.Paid)
        }
        on<ConfirmAction.Close>(Strategy.Sequential, errorFunction = { _ -> null }) { _, _ ->
            flowOf(ConfirmEffect.Closed)
        }
    }
}
