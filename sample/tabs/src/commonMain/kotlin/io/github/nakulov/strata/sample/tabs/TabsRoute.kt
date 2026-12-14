package io.github.nakulov.strata.sample.tabs

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Без @Serializable у родителя: Screens сохраняет маршруты полиморфно по классам экранов. Имена — с префиксом
// модуля: Screens приложения держит маршруты всех примеров.
sealed interface TabsRoute : Route {

    @Serializable
    @SerialName("tabs")
    data object Container : TabsRoute

    @Serializable
    @SerialName("tabs_page")
    data class Page(
        @SerialName("title")
        val title: String,
        @SerialName("depth")
        val depth: Int,
    ) : TabsRoute

    @Serializable
    @SerialName("tabs_note")
    data object Note : TabsRoute
}
