package io.github.nakulov.strata.sample.session.main.router

import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.strata.navigation.Route
import io.kotest.core.spec.style.BehaviorSpec

class PaymentRouteSpec : BehaviorSpec({
    // Маршрут лежит в сохранённом дереве, пока открыта оплата: смена имени сбросила бы стек пользователя.
    withJson(json = makePaymentRouteJson()) {
        shouldDecodeTest<Route>(resource = PAYMENT_ROUTE_RESOURCE, expected = makePaymentRoute())
        shouldEncodeTest<Route>(value = makePaymentRoute(), resource = PAYMENT_ROUTE_RESOURCE)
    }
})
