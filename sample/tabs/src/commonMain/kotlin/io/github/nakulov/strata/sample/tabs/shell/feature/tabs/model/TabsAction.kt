package io.github.nakulov.strata.sample.tabs.shell.feature.tabs.model

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Wish
import io.github.nakulov.strata.navigation.Route

internal sealed interface TabsAction : Action {

    data class Select(
        val tab: Route,
    ) : TabsAction,
        Wish
}
