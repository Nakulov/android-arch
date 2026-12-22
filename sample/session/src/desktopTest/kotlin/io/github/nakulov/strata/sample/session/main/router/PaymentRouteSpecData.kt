package io.github.nakulov.strata.sample.session.main.router

import io.github.nakulov.kotestkit.serialization.DefaultTestJson
import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

const val PAYMENT_ROUTE_RESOURCE = "session/payment_route.json"

// Как в сохранённом дереве: маршрут — полиморфный Route, его имя — в поле type.
fun makePaymentRouteJson(): Json {
    return Json(DefaultTestJson) {
        serializersModule = SerializersModule {
            polymorphic(Route::class) {
                subclass(PaymentRoute::class)
            }
        }
    }
}

fun makePaymentRoute(): PaymentRoute {
    return PaymentRoute(orderId = 7L)
}
