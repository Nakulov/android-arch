package io.github.nakulov.strata.sample.dagger.payment.main.router

import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.strata.navigation.Route
import io.kotest.core.spec.style.BehaviorSpec

class UnpaidRouteSpec : BehaviorSpec({
    // Маршрут лежит в сохранённом дереве: смена имени сбросила бы стек пользователя.
    withJson(json = makeUnpaidRouteJson()) {
        shouldDecodeTest<Route>(resource = UNPAID_ROUTE_RESOURCE, expected = UnpaidRoute)
        shouldEncodeTest<Route>(value = UnpaidRoute, resource = UNPAID_ROUTE_RESOURCE)
    }
})
