package io.github.nakulov.strata.sample.wizard.step.router

import io.github.nakulov.kotestkit.serialization.DefaultTestJson
import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

const val FIRST_STEP_ROUTE_RESOURCE = "wizard/first_step_route.json"
const val SECOND_STEP_ROUTE_RESOURCE = "wizard/second_step_route.json"
const val THIRD_STEP_ROUTE_RESOURCE = "wizard/third_step_route.json"

// Как в сохранённом дереве: шаг — полиморфный Route, его имя — в поле type.
fun makeWizardStepRouteJson(): Json {
    return Json(DefaultTestJson) {
        serializersModule = SerializersModule {
            polymorphic(Route::class) {
                subclass(WizardStepRoute.First::class)
                subclass(WizardStepRoute.Second::class)
                subclass(WizardStepRoute.Third::class)
            }
        }
    }
}
