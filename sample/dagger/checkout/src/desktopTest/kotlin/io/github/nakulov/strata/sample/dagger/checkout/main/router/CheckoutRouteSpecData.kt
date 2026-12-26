package io.github.nakulov.strata.sample.dagger.checkout.main.router

import io.github.nakulov.kotestkit.serialization.DefaultTestJson
import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

const val CHECKOUT_ROUTE_RESOURCE = "checkout/checkout_route.json"

// Как в сохранённом дереве: маршрут — полиморфный Route, его имя — в поле type. Один Json на спеки всех маршрутов
// оформления: формат дерева у них общий.
fun makeCheckoutRoutesJson(): Json {
    return Json(DefaultTestJson) {
        serializersModule = SerializersModule {
            polymorphic(Route::class) {
                subclass(CheckoutRoute::class)
                subclass(DeliveryRoute::class)
                subclass(ReviewRoute::class)
            }
        }
    }
}
