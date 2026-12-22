package io.github.nakulov.strata.sample.wizard.step.router

import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.strata.navigation.Route
import io.kotest.core.spec.style.BehaviorSpec

class WizardStepRouteSpec : BehaviorSpec({
    // Шаги лежат в сохранённом дереве мастера: смена имени сбросила бы пройденные шаги.
    withJson(json = makeWizardStepRouteJson()) {
        shouldDecodeTest<Route>(resource = FIRST_STEP_ROUTE_RESOURCE, expected = WizardStepRoute.First)
        shouldEncodeTest<Route>(value = WizardStepRoute.First, resource = FIRST_STEP_ROUTE_RESOURCE)
        shouldDecodeTest<Route>(resource = SECOND_STEP_ROUTE_RESOURCE, expected = WizardStepRoute.Second)
        shouldEncodeTest<Route>(value = WizardStepRoute.Second, resource = SECOND_STEP_ROUTE_RESOURCE)
        shouldDecodeTest<Route>(resource = THIRD_STEP_ROUTE_RESOURCE, expected = WizardStepRoute.Third)
        shouldEncodeTest<Route>(value = WizardStepRoute.Third, resource = THIRD_STEP_ROUTE_RESOURCE)
    }
})
