package io.github.nakulov.strata.sample.dagger.payment.confirm.router

import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.strata.navigation.Route
import io.kotest.core.spec.style.BehaviorSpec

class ConfirmRouteSpec : BehaviorSpec({
    val route = ConfirmRoute(orderId = 2, isOpenedFromList = true)

    // Маршрут лежит в сохранённом дереве: смена имени сбросила бы начатую оплату.
    withJson(json = makeConfirmRouteJson()) {
        shouldDecodeTest<Route>(resource = CONFIRM_ROUTE_RESOURCE, expected = route)
        shouldEncodeTest<Route>(value = route, resource = CONFIRM_ROUTE_RESOURCE)
    }
})
