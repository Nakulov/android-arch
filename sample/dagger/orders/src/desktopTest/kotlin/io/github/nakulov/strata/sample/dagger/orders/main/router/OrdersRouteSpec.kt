package io.github.nakulov.strata.sample.dagger.orders.main.router

import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.strata.navigation.Route
import io.kotest.core.spec.style.BehaviorSpec

class OrdersRouteSpec : BehaviorSpec({
    // Маршрут лежит в сохранённом дереве: смена имени сбросила бы стек пользователя.
    withJson(json = makeOrdersRouteJson()) {
        shouldDecodeTest<Route>(resource = ORDERS_ROUTE_RESOURCE, expected = OrdersRoute)
        shouldEncodeTest<Route>(value = OrdersRoute, resource = ORDERS_ROUTE_RESOURCE)
    }
})
