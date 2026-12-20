package io.github.nakulov.strata.sample.list.detail.filter.router

import io.github.nakulov.strata.navigation.ResultRoute
import io.github.nakulov.strata.sample.list.detail.api.model.FilterResult
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Имя — с префиксом модуля: Screens приложения держит маршруты всех примеров.
@Serializable
@SerialName("list_detail_filter")
internal data object ItemFilterRoute : ResultRoute<FilterResult>
