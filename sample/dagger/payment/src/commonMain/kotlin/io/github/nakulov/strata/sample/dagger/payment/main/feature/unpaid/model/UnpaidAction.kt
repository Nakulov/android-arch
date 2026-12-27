package io.github.nakulov.strata.sample.dagger.payment.main.feature.unpaid.model

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Wish

internal sealed interface UnpaidAction : Action {

    data object Observe : UnpaidAction, Wish

    data class OpenOrder(
        val orderId: Long,
    ) : UnpaidAction,
        Wish
}
