package io.github.nakulov.strata.sample.list.detail.filter.router

import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.strata.navigation.Route
import io.kotest.core.spec.style.BehaviorSpec

class ItemFilterRouteSpec : BehaviorSpec({
    // Маршрут попадает в сохранённое дерево: образец ловит смену имени и формата.
    withJson(json = makeItemFilterRouteJson()) {
        shouldDecodeTest<Route>(resource = ITEM_FILTER_ROUTE_RESOURCE, expected = ItemFilterRoute)
        shouldEncodeTest<Route>(value = ItemFilterRoute, resource = ITEM_FILTER_ROUTE_RESOURCE)
    }
})
