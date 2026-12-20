package io.github.nakulov.strata.sample.list.detail.detail.router

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Имя — с префиксом модуля: Screens приложения держит маршруты всех примеров.
@Serializable
@SerialName("list_detail_item")
internal data class ItemDetailRoute(
    @SerialName("id")
    val id: Int,
) : Route
