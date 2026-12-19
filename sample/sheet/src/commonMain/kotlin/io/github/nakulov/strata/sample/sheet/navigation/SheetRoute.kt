package io.github.nakulov.strata.sample.sheet.navigation

import io.github.nakulov.strata.navigation.ResultRoute
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.sample.sheet.api.model.SheetResult
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Без @Serializable у родителя: Screens сохраняет маршруты полиморфно по классам экранов. Имена — с префиксом
// модуля: Screens приложения держит маршруты всех примеров.
sealed interface SheetRoute : Route {

    @Serializable
    @SerialName("sheet_home")
    data object Home : SheetRoute

    @Serializable
    @SerialName("sheet_counter")
    data object Counter : SheetRoute, ResultRoute<SheetResult>
}
