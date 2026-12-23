package io.github.nakulov.strata.sample.dagger.catalog.product.router

import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.strata.navigation.Route
import io.kotest.core.spec.style.BehaviorSpec

class ProductRouteSpec : BehaviorSpec({
    // Маршрут лежит в сохранённом дереве: смена имени сбросила бы стек пользователя.
    withJson(json = makeProductRouteJson()) {
        shouldDecodeTest<Route>(resource = PRODUCT_ROUTE_RESOURCE, expected = ProductRoute(id = 2))
        shouldEncodeTest<Route>(value = ProductRoute(id = 2), resource = PRODUCT_ROUTE_RESOURCE)
    }
})
