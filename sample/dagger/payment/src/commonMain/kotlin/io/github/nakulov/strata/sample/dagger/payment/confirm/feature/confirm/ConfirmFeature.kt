package io.github.nakulov.strata.sample.dagger.payment.confirm.feature.confirm

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.createReactions
import io.github.nakulov.strata.core.processor.next
import io.github.nakulov.strata.sample.dagger.payment.confirm.feature.confirm.model.ConfirmAction
import io.github.nakulov.strata.sample.dagger.payment.confirm.feature.confirm.model.ConfirmEffect
import io.github.nakulov.strata.sample.dagger.payment.confirm.feature.confirm.model.ConfirmState
import io.github.nakulov.strata.sample.dagger.payment.confirm.router.ConfirmNavigation
import javax.inject.Inject

internal class ConfirmFeature
@Inject constructor(
    actor: ConfirmActor,
) : Feature<ConfirmAction, ConfirmState, ConfirmEffect, ConfirmNavigation>(
    initialState = ConfirmState(),
    actor = actor,
    reducer = { state, effect ->
        when (effect) {
            is ConfirmEffect.Loaded -> state.copy(order = effect.order)
            is ConfirmEffect.PaymentRequested -> state.copy(isPaymentSent = true)
            is ConfirmEffect.Paid -> state
            is ConfirmEffect.Closed -> state
        }
    },
    preProcessor = createReactions {
        on<ConfirmEffect.PaymentRequested> { _, state ->
            if (!state.isPaymentSent) {
                next(ConfirmAction.SendPayment)
            }
        }
        on<ConfirmEffect.Closed> { _, _ -> out(ConfirmNavigation.Closed) }
    },
)
