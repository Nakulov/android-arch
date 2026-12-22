package io.github.nakulov.strata.sample.windows.page.router

import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.strata.navigation.Route
import io.kotest.core.spec.style.BehaviorSpec

class PageRouteSpec : BehaviorSpec({
    // Маршрут лежит в сохранённом дереве: смена имени или поля сбросила бы стек пользователя.
    withJson(json = makePageRouteJson()) {
        shouldDecodeTest<Route>(resource = PAGE_ROUTE_RESOURCE, expected = PageRoute(number = 2))
        shouldEncodeTest<Route>(value = PageRoute(number = 2), resource = PAGE_ROUTE_RESOURCE)
    }
})
