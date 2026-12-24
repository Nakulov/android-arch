package io.github.nakulov.strata.sample.dagger.catalog.main.router

import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.strata.navigation.Route
import io.kotest.core.spec.style.BehaviorSpec

class CatalogRouteSpec : BehaviorSpec({
    // Маршрут лежит в сохранённом дереве: смена имени сбросила бы стек пользователя.
    withJson(json = makeCatalogRouteJson()) {
        shouldDecodeTest<Route>(resource = CATALOG_ROUTE_RESOURCE, expected = CatalogRoute)
        shouldEncodeTest<Route>(value = CatalogRoute, resource = CATALOG_ROUTE_RESOURCE)
    }
})
