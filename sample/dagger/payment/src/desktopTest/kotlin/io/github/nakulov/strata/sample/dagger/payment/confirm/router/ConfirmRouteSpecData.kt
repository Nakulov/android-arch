package io.github.nakulov.strata.sample.dagger.payment.confirm.router

import io.github.nakulov.kotestkit.serialization.DefaultTestJson
import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

const val CONFIRM_ROUTE_RESOURCE = "payment/confirm_route.json"

// Как в сохранённом дереве: маршрут — полиморфный Route, его имя — в поле type.
fun makeConfirmRouteJson(): Json {
    return Json(DefaultTestJson) {
        serializersModule = SerializersModule {
            polymorphic(Route::class) {
                subclass(ConfirmRoute::class)
            }
        }
    }
}
