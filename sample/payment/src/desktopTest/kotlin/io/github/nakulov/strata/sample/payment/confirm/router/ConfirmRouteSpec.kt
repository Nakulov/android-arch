package io.github.nakulov.strata.sample.payment.confirm.router

import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.strata.navigation.Route
import io.kotest.core.spec.style.BehaviorSpec

class ConfirmRouteSpec : BehaviorSpec({
    // Маршрут лежит в сохранённом дереве: смена имени сбросила бы стек пользователя.
    withJson(json = makeConfirmRouteJson()) {
        shouldDecodeTest<Route>(resource = CONFIRM_ROUTE_RESOURCE, expected = ConfirmRoute)
        shouldEncodeTest<Route>(value = ConfirmRoute, resource = CONFIRM_ROUTE_RESOURCE)
    }
})
