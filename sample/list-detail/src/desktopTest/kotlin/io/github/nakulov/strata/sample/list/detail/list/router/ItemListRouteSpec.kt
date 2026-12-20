package io.github.nakulov.strata.sample.list.detail.list.router

import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.sample.list.detail.ITEM_LIST_ROUTE_RESOURCE
import io.github.nakulov.strata.sample.list.detail.SECOND_LIST_TEXT
import io.github.nakulov.strata.sample.list.detail.makeRoutesJson
import io.kotest.core.spec.style.BehaviorSpec

class ItemListRouteSpec : BehaviorSpec({
    // Маршрут попадает в сохранённое дерево: образец ловит смену имени и формата.
    withJson(json = makeRoutesJson()) {
        shouldDecodeTest<Route>(resource = ITEM_LIST_ROUTE_RESOURCE, expected = ItemListRoute(title = SECOND_LIST_TEXT))
        shouldEncodeTest<Route>(value = ItemListRoute(title = SECOND_LIST_TEXT), resource = ITEM_LIST_ROUTE_RESOURCE)
    }
})
