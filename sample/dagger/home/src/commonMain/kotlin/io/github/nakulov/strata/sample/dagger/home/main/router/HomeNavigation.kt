package io.github.nakulov.strata.sample.dagger.home.main.router

import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.screen.news.NavigationNews

internal sealed interface HomeNavigation : NavigationNews {

    data class SelectSection(
        val route: Route,
    ) : HomeNavigation
}
