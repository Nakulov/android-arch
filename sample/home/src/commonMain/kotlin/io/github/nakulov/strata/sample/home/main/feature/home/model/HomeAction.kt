package io.github.nakulov.strata.sample.home.main.feature.home.model

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Wish

internal sealed interface HomeAction : Action {

    data class OpenItem(
        val id: String,
    ) : HomeAction,
        Wish
}
