package io.github.nakulov.strata.sample.dagger.payment.activity.feature.payment

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.createReactions
import io.github.nakulov.strata.sample.dagger.payment.activity.feature.payment.model.PaymentAction
import io.github.nakulov.strata.sample.dagger.payment.activity.router.PaymentNavigation
import javax.inject.Inject

// Состояния у панели нет: номер заказа не меняется, а оплачивает его экран под ней.
internal class PaymentFeature
@Inject constructor(
    actor: PaymentActor,
) : Feature<PaymentAction, Unit, PaymentAction, PaymentNavigation>(
    initialState = Unit,
    actor = actor,
    reducer = { state, _ -> state },
    preProcessor = createReactions {
        on<PaymentAction.Close> { _, _ -> out(PaymentNavigation.Closed) }
    },
)
