package io.github.nakulov.strata.sample.list.detail.settings.router

import io.github.nakulov.kotestkit.serialization.DefaultTestJson
import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

const val ITEM_SETTINGS_ROUTE_RESOURCE = "list_detail/item_settings_route.json"

// Как в сохранённом дереве: маршрут — полиморфный Route, его имя — в поле type.
fun makeItemSettingsRouteJson(): Json {
    return Json(DefaultTestJson) {
        serializersModule = SerializersModule {
            polymorphic(Route::class) {
                subclass(ItemSettingsRoute::class)
            }
        }
    }
}
