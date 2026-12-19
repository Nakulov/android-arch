package io.github.nakulov.strata.sample.app.android.payment.main.feature.payment

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.Reaction
import io.github.nakulov.strata.sample.app.android.payment.main.feature.payment.model.PaymentAction
import io.github.nakulov.strata.sample.app.android.payment.main.router.PaymentNavigation

// Состояние — номер заказа из Intent: Intent система хранит сама, сохранять фичу не нужно.
internal class PaymentFeature(
    orderId: Long,
) : Feature<PaymentAction, Long, PaymentAction, PaymentNavigation>(
    initialState = orderId,
    actor = PaymentActor(),
    reducer = { state, _ -> state },
    postProcessor = { state, effect ->
        when (effect) {
            is PaymentAction.Pay -> listOf(Reaction.Out(news = PaymentNavigation.Paid(orderId = state)))
            is PaymentAction.Cancel -> listOf(Reaction.Out(news = PaymentNavigation.Cancelled))
        }
    },
)
