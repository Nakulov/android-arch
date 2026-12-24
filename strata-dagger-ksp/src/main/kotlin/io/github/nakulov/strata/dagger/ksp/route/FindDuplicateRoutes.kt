package io.github.nakulov.strata.dagger.ksp.route

// Маршруты сравниваются по полному имени: классы с одним коротким именем в разных пакетах — разные маршруты.
internal fun findDuplicateRoutes(routeEntries: List<RouteEntry>): List<DuplicateRoute> {
    return routeEntries.groupBy { routeEntry ->
        val route = routeEntry.route
        route.canonicalName
    }
        .filterValues { sameRoute -> sameRoute.size > 1 }
        .map { (route, sameRoute) ->
            DuplicateRoute(route = route, entries = sameRoute.map { routeEntry -> routeEntry.entry })
        }
}
