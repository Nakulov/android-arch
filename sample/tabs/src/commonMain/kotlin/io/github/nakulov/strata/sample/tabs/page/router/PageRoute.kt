package io.github.nakulov.strata.sample.tabs.page.router

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Имя — с префиксом модуля: Screens приложения держит маршруты всех примеров.
@Serializable
@SerialName("tabs_page")
internal data class PageRoute(
    @SerialName("title")
    val title: String,
    @SerialName("depth")
    val depth: Int,
) : Route
