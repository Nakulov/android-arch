package io.github.nakulov.strata.sample.dagger.payment.activity.feature.payment.model

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Wish

internal sealed interface PaymentAction : Action {

    data object Close : PaymentAction, Wish
}
