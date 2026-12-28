package io.github.nakulov.strata.sample.dagger.payment.activity.feature.payment

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.PassThroughHandler
import io.github.nakulov.strata.sample.dagger.payment.activity.feature.payment.model.PaymentAction
import javax.inject.Inject

// Без загрузки: Effect — само действие.
internal class PaymentActor
@Inject constructor() : Actor<PaymentAction, Unit, PaymentAction>() {

    init {
        handle<PaymentAction.Close>(PassThroughHandler())
    }
}
