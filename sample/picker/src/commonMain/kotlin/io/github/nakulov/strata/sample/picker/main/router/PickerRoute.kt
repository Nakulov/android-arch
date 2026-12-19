package io.github.nakulov.strata.sample.picker.main.router

import io.github.nakulov.strata.navigation.ResultRoute
import io.github.nakulov.strata.sample.picker.api.model.PickerResult
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// internal: вызывающий открывает экран через PickerContract и не зависит от полей маршрута. Имя — с префиксом
// модуля: Screens приложения держит маршруты всех примеров.
@Serializable
@SerialName("color_picker")
internal data class PickerRoute(
    @SerialName("selected")
    val selected: String? = null,
) : ResultRoute<PickerResult>
