package io.github.nakulov.strata.sample.sheet.counter.router

import io.github.nakulov.strata.navigation.ResultRoute
import io.github.nakulov.strata.sample.sheet.api.model.SheetResult
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Имя — с префиксом модуля: Screens приложения держит маршруты всех примеров.
@Serializable
@SerialName("sheet_counter")
internal data object SheetRoute : ResultRoute<SheetResult>
