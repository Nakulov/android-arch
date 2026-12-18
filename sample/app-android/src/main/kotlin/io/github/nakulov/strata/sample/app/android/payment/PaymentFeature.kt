package io.github.nakulov.strata.sample.app.android.payment

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.Reaction

// Состояние — номер заказа из Intent: Intent система хранит сама, сохранять фичу не нужно.
class PaymentFeature(
    orderId: Long,
) : Feature<PaymentAction, Long, PaymentAction, PaymentNavigation>(
    initialState = orderId,
    actor = PaymentActor(),
    reducer = { state, _ -> state },
    postProcessor = { state, effect ->
        when (effect) {
            is PaymentAction.Pay -> listOf(Reaction.Out(PaymentNavigation.Paid(orderId = state)))
            is PaymentAction.Cancel -> listOf(Reaction.Out(PaymentNavigation.Cancelled))
        }
    },
)
