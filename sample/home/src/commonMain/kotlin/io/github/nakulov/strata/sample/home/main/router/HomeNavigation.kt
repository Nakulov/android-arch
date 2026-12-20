package io.github.nakulov.strata.sample.home.main.router

import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.screen.news.NavigationNews

internal sealed interface HomeNavigation : NavigationNews {

    data class OpenRoute(
        val route: Route,
    ) : HomeNavigation
}
