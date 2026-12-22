package io.github.nakulov.strata.sample.windows.main.router

import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.strata.navigation.Route
import io.kotest.core.spec.style.BehaviorSpec

class WindowsRouteSpec : BehaviorSpec({
    // Маршрут лежит в сохранённом дереве: смена имени сбросила бы стек пользователя.
    withJson(json = makeWindowsRouteJson()) {
        shouldDecodeTest<Route>(resource = WINDOWS_ROUTE_RESOURCE, expected = WindowsRoute)
        shouldEncodeTest<Route>(value = WindowsRoute, resource = WINDOWS_ROUTE_RESOURCE)
    }
})
