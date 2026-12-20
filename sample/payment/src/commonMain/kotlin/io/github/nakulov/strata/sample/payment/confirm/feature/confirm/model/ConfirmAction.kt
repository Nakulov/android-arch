package io.github.nakulov.strata.sample.payment.confirm.feature.confirm.model

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Wish

internal sealed interface ConfirmAction : Action {

    data object ToggleHint : ConfirmAction, Wish
}
