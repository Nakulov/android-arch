package io.github.nakulov.strata.sample.app.android.payment.main.feature.payment.model

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Wish

internal sealed interface PaymentAction : Action {

    data object Pay : PaymentAction, Wish

    data object Cancel : PaymentAction, Wish
}
