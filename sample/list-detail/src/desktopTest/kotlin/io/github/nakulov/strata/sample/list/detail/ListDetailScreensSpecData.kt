package io.github.nakulov.strata.sample.list.detail

import androidx.compose.ui.geometry.Size
import io.github.nakulov.kotestkit.serialization.DefaultTestJson
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.sample.list.detail.detail.router.ItemDetailRoute
import io.github.nakulov.strata.sample.list.detail.filter.router.ItemFilterRoute
import io.github.nakulov.strata.sample.list.detail.list.router.ItemListRoute
import io.github.nakulov.strata.sample.list.detail.settings.router.ItemSettingsRoute
import io.github.nakulov.strata.sample.list.detail.shell.router.ListDetailRoute
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

const val SECOND_TAB_TEXT = "Вкладка: Второй список"
const val SECOND_LIST_TEXT = "Второй список"
const val EMPTY_TEXT = "Выберите элемент"
const val OPEN_FIRST_TEXT = "Открыть элемент 1"
const val OPEN_SECOND_TEXT = "Открыть элемент 2"
const val FIRST_ITEM_TEXT = "Элемент 1"
const val SECOND_ITEM_TEXT = "Элемент 2"
const val INCREMENT_TEXT = "Плюс один"
const val COUNT_ONE_TEXT = "Счёт: 1"
const val OPEN_SETTINGS_TEXT = "Настройки элемента"
const val SETTINGS_TEXT = "Настройки поверх элемента"
const val CLOSE_SETTINGS_TEXT = "Назад к элементу"
const val OPEN_FILTER_TEXT = "Выбрать фильтр"
const val EVEN_FILTER_TEXT = "Чётные"
const val EVEN_FILTER_SELECTED_TEXT = "Фильтр: Чётные"

const val LIST_DETAIL_ROUTE_RESOURCE = "list_detail/list_detail_route.json"
const val ITEM_LIST_ROUTE_RESOURCE = "list_detail/item_list_route.json"
const val ITEM_DETAIL_ROUTE_RESOURCE = "list_detail/item_detail_route.json"
const val ITEM_SETTINGS_ROUTE_RESOURCE = "list_detail/item_settings_route.json"
const val ITEM_FILTER_ROUTE_RESOURCE = "list_detail/item_filter_route.json"

// Как в сохранённом дереве: маршрут — полиморфный Route, его имя — в поле type.
fun makeRoutesJson(): Json {
    return Json(DefaultTestJson) {
        serializersModule = SerializersModule {
            polymorphic(Route::class) {
                subclass(ListDetailRoute::class)
                subclass(ItemListRoute::class)
                subclass(ItemDetailRoute::class)
                subclass(ItemSettingsRoute::class)
                subclass(ItemFilterRoute::class)
            }
        }
    }
}

fun makeWideWindow(): Size {
    return Size(width = 1000f, height = 700f)
}

fun makeNarrowWindow(): Size {
    return Size(width = 400f, height = 700f)
}
