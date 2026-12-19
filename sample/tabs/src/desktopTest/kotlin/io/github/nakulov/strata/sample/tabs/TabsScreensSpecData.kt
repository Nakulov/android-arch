package io.github.nakulov.strata.sample.tabs

import io.github.nakulov.kotestkit.serialization.DefaultTestJson
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.sample.tabs.note.router.NoteRoute
import io.github.nakulov.strata.sample.tabs.page.router.PageRoute
import io.github.nakulov.strata.sample.tabs.shell.router.TabsRoute
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

const val FIRST_TAB_TEXT = "Первая"
const val SECOND_TAB_TEXT = "Вторая"
const val FIRST_ROOT_TEXT = "Первая · глубина 0"
const val FIRST_DEEPER_TEXT = "Первая · глубина 1"
const val SECOND_ROOT_TEXT = "Вторая · глубина 0"
const val SECOND_DEEPER_TEXT = "Вторая · глубина 1"
const val INCREMENT_TEXT = "Плюс один"
const val COUNT_ONE_TEXT = "Счёт: 1"
const val DEEPER_TEXT = "Глубже"
const val OPEN_NOTE_TEXT = "Заметка"
const val NOTE_TEXT = "Заметка поверх вкладок"
const val CLOSE_NOTE_TEXT = "Закрыть"

const val TABS_ROUTE_RESOURCE = "tabs/tabs_route.json"
const val PAGE_ROUTE_RESOURCE = "tabs/page_route.json"
const val NOTE_ROUTE_RESOURCE = "tabs/note_route.json"

// Как в сохранённом дереве: маршрут — полиморфный Route, его имя — в поле type.
fun makeRoutesJson(): Json {
    return Json(DefaultTestJson) {
        serializersModule = SerializersModule {
            polymorphic(Route::class) {
                subclass(TabsRoute::class)
                subclass(PageRoute::class)
                subclass(NoteRoute::class)
            }
        }
    }
}

internal fun makeDeeperPageRoute(): PageRoute {
    return PageRoute(title = FIRST_TAB_TEXT, depth = 1)
}
