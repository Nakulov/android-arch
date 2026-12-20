package io.github.nakulov.strata.sample.list.detail.shell.feature.shell.model

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Wish
import io.github.nakulov.strata.navigation.Route

internal sealed interface ListDetailShellAction : Action {

    data class Select(
        val tab: Route,
    ) : ListDetailShellAction,
        Wish
}
