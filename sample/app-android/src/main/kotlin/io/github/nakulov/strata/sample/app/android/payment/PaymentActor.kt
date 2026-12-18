package io.github.nakulov.strata.sample.app.android.payment

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.Strategy
import kotlinx.coroutines.flow.flowOf

// Демо без оплаты: Effect — само действие.
class PaymentActor : Actor<PaymentAction, Long, PaymentAction>() {

    init {
        on<PaymentAction.Pay>(
            strategy = Strategy.Sequential,
            errorFunction = { _ -> null },
        ) { action, _ -> flowOf(action) }
        on<PaymentAction.Cancel>(
            strategy = Strategy.Sequential,
            errorFunction = { _ -> null },
        ) { action, _ -> flowOf(action) }
    }
}
