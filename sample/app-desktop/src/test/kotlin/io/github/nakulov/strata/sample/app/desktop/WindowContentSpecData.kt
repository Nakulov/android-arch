package io.github.nakulov.strata.sample.app.desktop

import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.screen.screen

const val PAGE_TITLE_PREFIX = "Страница "
const val PAGE_NEXT = "Дальше"
const val FIRST_PAGE_TITLE = "Страница 1"
const val SECOND_PAGE_TITLE = "Страница 2"

fun makeWindowTestScreens(): Screens {
    return Screens(setOf(screen<WindowTestRoute> { route -> WindowTestScreen(route) }))
}
