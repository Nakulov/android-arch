package io.github.nakulov.strata.sample.dagger.checkout.main.router

import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.strata.navigation.Route
import io.kotest.core.spec.style.BehaviorSpec

class DeliveryRouteSpec : BehaviorSpec({
    // Маршрут лежит в сохранённом дереве: смена имени сбросила бы начатое оформление.
    withJson(json = makeCheckoutRoutesJson()) {
        shouldDecodeTest<Route>(resource = DELIVERY_ROUTE_RESOURCE, expected = DeliveryRoute)
        shouldEncodeTest<Route>(value = DeliveryRoute, resource = DELIVERY_ROUTE_RESOURCE)
    }
})
