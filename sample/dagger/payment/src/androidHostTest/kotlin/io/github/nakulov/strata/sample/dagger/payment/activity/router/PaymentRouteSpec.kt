package io.github.nakulov.strata.sample.dagger.payment.activity.router

import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.strata.navigation.Route
import io.kotest.core.spec.style.BehaviorSpec

class PaymentRouteSpec : BehaviorSpec({
    val route = PaymentRoute(orderId = 5)

    // Маршрут лежит в сохранённом дереве: смена имени сбросила бы стек пользователя.
    withJson(json = makePaymentRouteJson()) {
        shouldDecodeTest<Route>(resource = PAYMENT_ROUTE_RESOURCE, expected = route)
        shouldEncodeTest<Route>(value = route, resource = PAYMENT_ROUTE_RESOURCE)
    }
})
