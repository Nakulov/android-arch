package io.github.nakulov.strata.dagger.graph.overview

import io.github.nakulov.strata.dagger.container.ContainerStacks
import io.github.nakulov.strata.dagger.fixture.SearchRoute
import io.github.nakulov.strata.dagger.graph.QUERY
import io.github.nakulov.strata.navigation.Route
import javax.inject.Inject

class OverviewStacks
@Inject constructor(
    private val results: ResultsContract,
) : ContainerStacks<SearchRoute.Overview> {

    override fun createStartRoutes(route: SearchRoute.Overview): List<Route> {
        return listOf(SearchRoute.Home, results.createRoute(QUERY))
    }
}
