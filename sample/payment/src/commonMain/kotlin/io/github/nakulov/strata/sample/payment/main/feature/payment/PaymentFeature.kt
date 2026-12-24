package io.github.nakulov.strata.sample.payment.main.feature.payment

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.createReactions
import io.github.nakulov.strata.sample.payment.main.feature.payment.model.PaymentAction
import io.github.nakulov.strata.sample.payment.main.router.PaymentNavigation

// Состояние — номер заказа из Intent: Intent система хранит сама, сохранять фичу не нужно.
internal class PaymentFeature(
    orderId: Long,
) : Feature<PaymentAction, Long, PaymentAction, PaymentNavigation>(
    initialState = orderId,
    actor = PaymentActor(),
    reducer = { state, _ -> state },
    postProcessor = createReactions {
        on<PaymentAction.Pay> { _, state -> out(PaymentNavigation.Paid(orderId = state)) }
        on<PaymentAction.Cancel> { _, _ -> out(PaymentNavigation.Cancelled) }
    },
)
