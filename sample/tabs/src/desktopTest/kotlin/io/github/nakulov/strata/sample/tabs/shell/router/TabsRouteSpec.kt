package io.github.nakulov.strata.sample.tabs.shell.router

import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.strata.navigation.Route
import io.kotest.core.spec.style.BehaviorSpec

class TabsRouteSpec : BehaviorSpec({
    // Маршрут попадает в сохранённое дерево: образец ловит смену имени и формата.
    withJson(json = makeTabsRouteJson()) {
        shouldDecodeTest<Route>(resource = TABS_ROUTE_RESOURCE, expected = TabsRoute)
        shouldEncodeTest<Route>(value = TabsRoute, resource = TABS_ROUTE_RESOURCE)
    }
})
