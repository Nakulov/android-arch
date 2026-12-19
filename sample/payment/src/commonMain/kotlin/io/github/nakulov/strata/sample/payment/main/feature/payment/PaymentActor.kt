package io.github.nakulov.strata.sample.payment.main.feature.payment

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.PassThroughHandler
import io.github.nakulov.strata.sample.payment.main.feature.payment.model.PaymentAction

// Демо без оплаты: Effect — само действие.
internal class PaymentActor : Actor<PaymentAction, Long, PaymentAction>() {

    init {
        handle<PaymentAction.Pay>(PassThroughHandler())
        handle<PaymentAction.Cancel>(PassThroughHandler())
    }
}
