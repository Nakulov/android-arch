package io.github.nakulov.strata.sample.session.main.router

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.navigation.Route
import io.kotest.core.spec.style.BehaviorSpec

class PaymentRouteSpec : BehaviorSpec({
    // Маршрут лежит в сохранённом дереве, пока открыта оплата: смена имени сбросила бы стек пользователя.
    withJson(json = makePaymentRouteJson()) {
        shouldDecodeTest<Route>(resource = PAYMENT_ROUTE_RESOURCE, expected = makePaymentRoute())
        shouldEncodeTest<Route>(value = makePaymentRoute(), resource = PAYMENT_ROUTE_RESOURCE)
    }
    // Номер заказа читает переходник приложения, чтобы открыть оплату именно этого заказа.
    shouldReturnTest(expected = 7L, options = TestOptions(name = "номер заказа маршрута оплаты")) {
        makePaymentRoute().orderId
    }
})
