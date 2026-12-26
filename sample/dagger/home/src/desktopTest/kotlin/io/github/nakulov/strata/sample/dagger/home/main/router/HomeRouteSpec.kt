package io.github.nakulov.strata.sample.dagger.home.main.router

import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.strata.navigation.Route
import io.kotest.core.spec.style.BehaviorSpec

class HomeRouteSpec : BehaviorSpec({
    // Маршрут лежит в сохранённом дереве: смена имени сбросила бы стеки пользователя.
    withJson(json = makeHomeRouteJson()) {
        shouldDecodeTest<Route>(resource = HOME_ROUTE_RESOURCE, expected = HomeRoute)
        shouldEncodeTest<Route>(value = HomeRoute, resource = HOME_ROUTE_RESOURCE)
    }
})
