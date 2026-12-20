package io.github.nakulov.strata.sample.list.detail.detail.router

import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.sample.list.detail.ITEM_DETAIL_ROUTE_RESOURCE
import io.github.nakulov.strata.sample.list.detail.makeRoutesJson
import io.kotest.core.spec.style.BehaviorSpec

class ItemDetailRouteSpec : BehaviorSpec({
    // Маршрут попадает в сохранённое дерево: образец ловит смену имени и формата.
    withJson(json = makeRoutesJson()) {
        shouldDecodeTest<Route>(resource = ITEM_DETAIL_ROUTE_RESOURCE, expected = ItemDetailRoute(id = 2))
        shouldEncodeTest<Route>(value = ItemDetailRoute(id = 2), resource = ITEM_DETAIL_ROUTE_RESOURCE)
    }
})
