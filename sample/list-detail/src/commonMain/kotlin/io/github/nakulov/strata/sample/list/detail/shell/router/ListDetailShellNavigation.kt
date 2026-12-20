package io.github.nakulov.strata.sample.list.detail.shell.router

import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.screen.news.NavigationNews

internal sealed interface ListDetailShellNavigation : NavigationNews {

    data class SelectTab(
        val tab: Route,
    ) : ListDetailShellNavigation
}
