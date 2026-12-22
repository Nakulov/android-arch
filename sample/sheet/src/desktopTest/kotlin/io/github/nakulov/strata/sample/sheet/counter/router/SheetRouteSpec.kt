package io.github.nakulov.strata.sample.sheet.counter.router

import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.strata.navigation.Route
import io.kotest.core.spec.style.BehaviorSpec

class SheetRouteSpec : BehaviorSpec({
    // Маршрут лежит в сохранённом дереве: смена имени сбросила бы стек пользователя.
    withJson(json = makeSheetRouteJson()) {
        shouldDecodeTest<Route>(resource = SHEET_ROUTE_RESOURCE, expected = SheetRoute)
        shouldEncodeTest<Route>(value = SheetRoute, resource = SHEET_ROUTE_RESOURCE)
    }
})
