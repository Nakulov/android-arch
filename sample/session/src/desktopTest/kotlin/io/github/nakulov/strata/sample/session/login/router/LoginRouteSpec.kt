package io.github.nakulov.strata.sample.session.login.router

import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.strata.navigation.Route
import io.kotest.core.spec.style.BehaviorSpec

class LoginRouteSpec : BehaviorSpec({
    // Маршрут лежит в сохранённом дереве: смена имени сбросила бы стек пользователя.
    withJson(json = makeLoginRouteJson()) {
        shouldDecodeTest<Route>(resource = LOGIN_ROUTE_RESOURCE, expected = LoginRoute)
        shouldEncodeTest<Route>(value = LoginRoute, resource = LOGIN_ROUTE_RESOURCE)
    }
})
