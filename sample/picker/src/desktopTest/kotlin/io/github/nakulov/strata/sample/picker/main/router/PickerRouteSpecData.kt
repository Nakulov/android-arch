package io.github.nakulov.strata.sample.picker.main.router

import io.github.nakulov.kotestkit.serialization.DefaultTestJson
import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

const val PICKER_ROUTE_RESOURCE = "picker/route.json"
const val PICKER_EMPTY_ROUTE_RESOURCE = "picker/route_without_selected.json"

// Как в сохранённом дереве: маршрут — полиморфный Route, его имя — в поле type.
fun makePickerRouteJson(): Json {
    return Json(DefaultTestJson) {
        serializersModule = SerializersModule {
            polymorphic(Route::class) {
                subclass(PickerRoute::class)
            }
        }
    }
}

internal fun makeRedPickerRoute(): PickerRoute {
    return PickerRoute(selected = "красный")
}

internal fun makeEmptyPickerRoute(): PickerRoute {
    return PickerRoute(selected = null)
}
