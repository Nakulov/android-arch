package io.github.nakulov.strata.sample.sheet.home.router

import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.strata.navigation.Route
import io.kotest.core.spec.style.BehaviorSpec

class SheetHomeRouteSpec : BehaviorSpec({
    // Маршрут лежит в сохранённом дереве: смена имени сбросила бы стек пользователя.
    withJson(json = makeSheetHomeRouteJson()) {
        shouldDecodeTest<Route>(resource = SHEET_HOME_ROUTE_RESOURCE, expected = SheetHomeRoute)
        shouldEncodeTest<Route>(value = SheetHomeRoute, resource = SHEET_HOME_ROUTE_RESOURCE)
    }
})
