package io.github.nakulov.strata.sample.list.detail.settings.router

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Имя — с префиксом модуля: Screens приложения держит маршруты всех примеров.
@Serializable
@SerialName("list_detail_settings")
internal data object ItemSettingsRoute : Route
