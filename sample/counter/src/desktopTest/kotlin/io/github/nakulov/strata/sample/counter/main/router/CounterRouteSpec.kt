package io.github.nakulov.strata.sample.counter.main.router

import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.strata.navigation.Route
import io.kotest.core.spec.style.BehaviorSpec

class CounterRouteSpec : BehaviorSpec({
    // Маршрут лежит в сохранённом дереве: смена имени сбросила бы стек пользователя.
    withJson(json = makeCounterRouteJson()) {
        shouldDecodeTest<Route>(resource = COUNTER_ROUTE_RESOURCE, expected = CounterRoute)
        shouldEncodeTest<Route>(value = CounterRoute, resource = COUNTER_ROUTE_RESOURCE)
    }
})
