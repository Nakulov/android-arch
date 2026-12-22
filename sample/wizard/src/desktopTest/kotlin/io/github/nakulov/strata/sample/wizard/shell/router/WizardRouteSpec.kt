package io.github.nakulov.strata.sample.wizard.shell.router

import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.strata.navigation.Route
import io.kotest.core.spec.style.BehaviorSpec

class WizardRouteSpec : BehaviorSpec({
    // Маршрут лежит в сохранённом дереве: смена имени сбросила бы стек пользователя.
    withJson(json = makeWizardRouteJson()) {
        shouldDecodeTest<Route>(resource = WIZARD_ROUTE_RESOURCE, expected = WizardRoute)
        shouldEncodeTest<Route>(value = WizardRoute, resource = WIZARD_ROUTE_RESOURCE)
    }
})
