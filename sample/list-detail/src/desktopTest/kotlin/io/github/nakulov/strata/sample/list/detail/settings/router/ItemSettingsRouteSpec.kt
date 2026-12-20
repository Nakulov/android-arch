package io.github.nakulov.strata.sample.list.detail.settings.router

import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.strata.navigation.Route
import io.kotest.core.spec.style.BehaviorSpec

class ItemSettingsRouteSpec : BehaviorSpec({
    // Маршрут попадает в сохранённое дерево: образец ловит смену имени и формата.
    withJson(json = makeItemSettingsRouteJson()) {
        shouldDecodeTest<Route>(resource = ITEM_SETTINGS_ROUTE_RESOURCE, expected = ItemSettingsRoute)
        shouldEncodeTest<Route>(value = ItemSettingsRoute, resource = ITEM_SETTINGS_ROUTE_RESOURCE)
    }
})
