package io.github.nakulov.strata.dagger.graph.sections

import io.github.nakulov.strata.dagger.container.ContainerStacks
import io.github.nakulov.strata.dagger.fixture.SearchRoute
import io.github.nakulov.strata.navigation.Route
import javax.inject.Inject

class SectionsStacks
@Inject constructor() : ContainerStacks<SearchRoute.Sections> {

    override fun createStartRoutes(route: SearchRoute.Sections): List<Route> {
        return listOf(SearchRoute.Home)
    }
}
