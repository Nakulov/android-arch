package io.github.nakulov.strata.sample.palette.main.router

import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.strata.navigation.Route
import io.kotest.core.spec.style.BehaviorSpec

class PaletteRouteSpec : BehaviorSpec({
    // Маршрут лежит в сохранённом дереве: смена имени сбросила бы стек пользователя.
    withJson(json = makePaletteRouteJson()) {
        shouldDecodeTest<Route>(resource = PALETTE_ROUTE_RESOURCE, expected = PaletteRoute)
        shouldEncodeTest<Route>(value = PaletteRoute, resource = PALETTE_ROUTE_RESOURCE)
    }
})
