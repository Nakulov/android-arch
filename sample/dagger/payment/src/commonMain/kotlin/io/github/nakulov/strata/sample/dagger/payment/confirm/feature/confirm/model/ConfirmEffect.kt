package io.github.nakulov.strata.sample.dagger.payment.confirm.feature.confirm.model

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel

internal sealed interface ConfirmEffect {

    data class Loaded(
        val order: OrderModel? = null,
    ) : ConfirmEffect

    data object PaymentRequested : ConfirmEffect

    data object Paid : ConfirmEffect

    data object Closed : ConfirmEffect
}
