package io.github.nakulov.strata.sample.dagger.checkout.main.router

import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.strata.navigation.Route
import io.kotest.core.spec.style.BehaviorSpec

class CheckoutRouteSpec : BehaviorSpec({
    val route = CheckoutRoute(productId = 1, quantity = 3)

    // Маршрут лежит в сохранённом дереве: смена имени сбросила бы начатое оформление.
    withJson(json = makeCheckoutRoutesJson()) {
        shouldDecodeTest<Route>(resource = CHECKOUT_ROUTE_RESOURCE, expected = route)
        shouldEncodeTest<Route>(value = route, resource = CHECKOUT_ROUTE_RESOURCE)
    }
})
