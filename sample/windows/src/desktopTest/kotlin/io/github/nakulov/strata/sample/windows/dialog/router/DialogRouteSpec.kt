package io.github.nakulov.strata.sample.windows.dialog.router

import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.strata.navigation.Route
import io.kotest.core.spec.style.BehaviorSpec

class DialogRouteSpec : BehaviorSpec({
    // Маршрут лежит в сохранённом дереве: смена имени сбросила бы стек пользователя.
    withJson(json = makeDialogRouteJson()) {
        shouldDecodeTest<Route>(resource = DIALOG_ROUTE_RESOURCE, expected = DialogRoute)
        shouldEncodeTest<Route>(value = DialogRoute, resource = DIALOG_ROUTE_RESOURCE)
    }
})
