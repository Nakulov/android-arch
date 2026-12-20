package io.github.nakulov.strata.sample.session.main.feature.session.model

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Wish

sealed interface SessionAction : Action {

    data object SignIn : SessionAction, Wish

    data object SignOut : SessionAction, Wish

    data class ShowError(
        val message: String,
    ) : SessionAction,
        Wish

    data object DismissError : SessionAction, Wish

    data class Record(
        val entry: String,
    ) : SessionAction,
        Wish

    data class Pay(
        val orderId: Long,
    ) : SessionAction,
        Wish
}
