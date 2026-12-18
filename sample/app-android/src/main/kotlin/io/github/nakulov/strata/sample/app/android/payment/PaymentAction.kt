package io.github.nakulov.strata.sample.app.android.payment

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Wish

sealed interface PaymentAction : Action {

    data object Pay : PaymentAction, Wish

    data object Cancel : PaymentAction, Wish
}
