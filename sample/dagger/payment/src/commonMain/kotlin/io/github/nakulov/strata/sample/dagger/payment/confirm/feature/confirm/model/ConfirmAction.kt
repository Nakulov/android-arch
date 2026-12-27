package io.github.nakulov.strata.sample.dagger.payment.confirm.feature.confirm.model

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Internal
import io.github.nakulov.strata.core.action.Wish

internal sealed interface ConfirmAction : Action {

    data object Observe : ConfirmAction, Wish

    data object Pay : ConfirmAction, Wish

    data object SendPayment : ConfirmAction, Internal

    data object Close : ConfirmAction, Wish
}
