package io.github.nakulov.strata.sample.list.detail.navigation

import io.github.nakulov.strata.navigation.ResultRoute
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.sample.list.detail.api.model.FilterResult
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Без @Serializable у родителя: Screens сохраняет маршруты полиморфно по классам экранов. Имена — с префиксом
// модуля: Screens приложения держит маршруты всех примеров.
sealed interface ListDetailRoute : Route {

    @Serializable
    @SerialName("list_detail")
    data object Container : ListDetailRoute

    @Serializable
    @SerialName("list_detail_items")
    data class Items(
        @SerialName("title")
        val title: String,
    ) : ListDetailRoute

    @Serializable
    @SerialName("list_detail_item")
    data class Item(
        @SerialName("id")
        val id: Int,
    ) : ListDetailRoute

    @Serializable
    @SerialName("list_detail_settings")
    data object Settings : ListDetailRoute

    @Serializable
    @SerialName("list_detail_filter")
    data object Filter : ListDetailRoute, ResultRoute<FilterResult>
}
