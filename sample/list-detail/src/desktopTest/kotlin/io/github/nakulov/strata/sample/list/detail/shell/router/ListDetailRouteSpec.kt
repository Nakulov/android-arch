package io.github.nakulov.strata.sample.list.detail.shell.router

import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.sample.list.detail.LIST_DETAIL_ROUTE_RESOURCE
import io.github.nakulov.strata.sample.list.detail.makeRoutesJson
import io.kotest.core.spec.style.BehaviorSpec

class ListDetailRouteSpec : BehaviorSpec({
    // Маршрут попадает в сохранённое дерево: образец ловит смену имени и формата.
    withJson(json = makeRoutesJson()) {
        shouldDecodeTest<Route>(resource = LIST_DETAIL_ROUTE_RESOURCE, expected = ListDetailRoute)
        shouldEncodeTest<Route>(value = ListDetailRoute, resource = LIST_DETAIL_ROUTE_RESOURCE)
    }
})
