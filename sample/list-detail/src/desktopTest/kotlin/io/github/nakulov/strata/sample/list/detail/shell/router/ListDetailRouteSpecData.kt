package io.github.nakulov.strata.sample.list.detail.shell.router

import io.github.nakulov.kotestkit.serialization.DefaultTestJson
import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

const val LIST_DETAIL_ROUTE_RESOURCE = "list_detail/list_detail_route.json"

// Как в сохранённом дереве: маршрут — полиморфный Route, его имя — в поле type.
fun makeListDetailRouteJson(): Json {
    return Json(DefaultTestJson) {
        serializersModule = SerializersModule {
            polymorphic(Route::class) {
                subclass(ListDetailRoute::class)
            }
        }
    }
}
