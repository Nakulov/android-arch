package io.github.nakulov.strata.sample.tabs.page.router

import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.strata.navigation.Route
import io.kotest.core.spec.style.BehaviorSpec

class PageRouteSpec : BehaviorSpec({
    // Маршрут попадает в сохранённое дерево: образец ловит смену имени и формата.
    withJson(json = makePageRouteJson()) {
        shouldDecodeTest<Route>(resource = PAGE_ROUTE_RESOURCE, expected = makeDeeperPageRoute())
        shouldEncodeTest<Route>(value = makeDeeperPageRoute(), resource = PAGE_ROUTE_RESOURCE)
    }
})
