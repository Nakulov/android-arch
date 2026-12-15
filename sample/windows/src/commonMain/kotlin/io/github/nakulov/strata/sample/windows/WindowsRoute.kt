package io.github.nakulov.strata.sample.windows

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Без @Serializable: родитель не корень сериализации — Screens сохраняет маршруты полиморфно по классам экранов.
/**
 * Маршруты примера «окна»: [Home] — главный экран примера, [Page] — страница стека окна; второе окно открывается
 * с [Page].
 */
sealed interface WindowsRoute : Route {

    @Serializable
    @SerialName("windows_home")
    data object Home : WindowsRoute

    @Serializable
    @SerialName("windows_page")
    data class Page(
        @SerialName("number")
        val number: Int,
    ) : WindowsRoute
}
