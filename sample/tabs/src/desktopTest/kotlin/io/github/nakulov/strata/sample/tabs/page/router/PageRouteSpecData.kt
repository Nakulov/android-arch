package io.github.nakulov.strata.sample.tabs.page.router

import io.github.nakulov.kotestkit.serialization.DefaultTestJson
import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

const val PAGE_ROUTE_RESOURCE = "tabs/page_route.json"
const val PAGE_ROUTE_TITLE = "Первая"

// Как в сохранённом дереве: маршрут — полиморфный Route, его имя — в поле type.
fun makePageRouteJson(): Json {
    return Json(DefaultTestJson) {
        serializersModule = SerializersModule {
            polymorphic(Route::class) {
                subclass(PageRoute::class)
            }
        }
    }
}

internal fun makeDeeperPageRoute(): PageRoute {
    return PageRoute(title = PAGE_ROUTE_TITLE, depth = 1)
}
