package io.github.nakulov.strata.sample.tabs.shell.router

import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.screen.news.NavigationNews

internal sealed interface TabsNavigation : NavigationNews {

    data class SelectTab(
        val tab: Route,
    ) : TabsNavigation
}
